package com.library.service;

import com.library.entity.Book;
import com.library.entity.BorrowRecord;
import com.library.entity.Fine;
import com.library.entity.User;
import com.library.repository.BookRepository;
import com.library.repository.BorrowRecordRepository;
import com.library.repository.FineRepository;
import com.library.repository.UserRepository;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.Optional;

@Service
public class BorrowService {

    /** 每人最多同时在借数量 */
    public static final int MAX_BORROW_COUNT = 3;

    private final BorrowRecordRepository borrowRecordRepository;
    private final BookRepository bookRepository;
    private final UserRepository userRepository;
    private final FineRepository fineRepository;

    public BorrowService(BorrowRecordRepository borrowRecordRepository,
                         BookRepository bookRepository,
                         UserRepository userRepository,
                         FineRepository fineRepository) {
        this.borrowRecordRepository = borrowRecordRepository;
        this.bookRepository = bookRepository;
        this.userRepository = userRepository;
        this.fineRepository = fineRepository;
    }

    public List<BorrowRecord> findAllRecords() {
        return borrowRecordRepository.findAllByOrderByBorrowTimeDesc();
    }

    /** 某读者当前未归还记录 */
    public List<BorrowRecord> findActiveByUser(Long userId) {
        return borrowRecordRepository.findByUserIdAndStatus(userId, "借出");
    }

    /** 借阅图书（含资格校验） */
    public BorrowRecord borrowBook(Long userId, Long bookId) {
        Optional<User> userOpt = userRepository.findById(userId);
        Optional<Book> bookOpt = bookRepository.findById(bookId);
        if (userOpt.isEmpty() || bookOpt.isEmpty()) {
            throw new RuntimeException("用户或图书不存在");
        }
        User user = userOpt.get();
        Book book = bookOpt.get();

        // 校验借阅资格：在借数量上限
        List<BorrowRecord> active = borrowRecordRepository.findByUserIdAndStatus(userId, "借出");
        if (active.size() >= MAX_BORROW_COUNT) {
            throw new RuntimeException("最多同时借阅 " + MAX_BORROW_COUNT + " 本，请先归还部分图书");
        }
        // 校验同书未还
        List<BorrowRecord> sameBook = borrowRecordRepository.findByUserIdAndBookIdAndStatus(userId, bookId, "借出");
        if (!sameBook.isEmpty()) {
            throw new RuntimeException("《" + book.getBookName() + "》尚未归还，不能重复借阅");
        }
        if (book.getAvailableCount() == null || book.getAvailableCount() <= 0) {
            throw new RuntimeException("图书已被借出，无可借库存");
        }

        book.setAvailableCount(book.getAvailableCount() - 1);
        if (book.getAvailableCount() <= 0) {
            book.setStatus(0);
        }
        bookRepository.save(book);

        LocalDateTime now = LocalDateTime.now();
        LocalDateTime due = now.plusDays(15);

        BorrowRecord record = new BorrowRecord();
        record.setUser(user);
        record.setBook(book);
        record.setBorrowTime(now);
        record.setDueTime(due);
        record.setStatus("借出");

        user.setBorrowCount((user.getBorrowCount() == null ? 0 : user.getBorrowCount()) + 1);
        user.setTotalCount((user.getTotalCount() == null ? 0 : user.getTotalCount()) + 1);
        userRepository.save(user);

        return borrowRecordRepository.save(record);
    }

    /** 归还图书 + 逾期罚款 */
    public void returnBook(Long borrowRecordId) {
        Optional<BorrowRecord> recordOpt = borrowRecordRepository.findById(borrowRecordId);
        if (recordOpt.isEmpty()) {
            throw new RuntimeException("借阅记录不存在");
        }
        BorrowRecord record = recordOpt.get();
        LocalDateTime now = LocalDateTime.now();
        record.setReturnTime(now);

        Book book = record.getBook();
        book.setAvailableCount((book.getAvailableCount() == null ? 0 : book.getAvailableCount()) + 1);
        book.setStatus(1);
        bookRepository.save(book);

        long overdueDays = 0;
        if (now.isAfter(record.getDueTime())) {
            overdueDays = ChronoUnit.DAYS.between(record.getDueTime(), now);
            if (overdueDays < 0) overdueDays = 0;
        }
        record.setOverdueDays((int) overdueDays);

        if (overdueDays > 0) {
            BigDecimal fineAmount = new BigDecimal(overdueDays);
            record.setFineAmount(fineAmount);

            Fine fine = new Fine();
            fine.setBorrowRecord(record);
            fine.setUserId(record.getUser() == null ? null : record.getUser().getId());
            fine.setReason("逾期 " + overdueDays + " 天未还书");
            fine.setAmount(fineAmount);
            fine.setStatus("未缴纳");
            fineRepository.save(fine);
        }

        record.setStatus("已归还");
        borrowRecordRepository.save(record);
    }

    /** 管理员标记罚款已缴 */
    public void payFine(Long fineId) {
        Fine fine = fineRepository.findById(fineId)
                .orElseThrow(() -> new RuntimeException("罚款记录不存在"));
        fine.setStatus("已缴纳");
        fine.setPayTime(LocalDateTime.now());
        fineRepository.save(fine);
    }

    public List<Fine> findAllFines() {
        return fineRepository.findAll();
    }
}
