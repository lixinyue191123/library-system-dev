package com.library.repository;
import com.library.entity.BorrowRecord;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface BorrowRecordRepository extends JpaRepository<BorrowRecord, Long> {
    List<BorrowRecord> findAllByOrderByBorrowTimeDesc();

    // 某读者当前未归还的记录（状态为"借出"）
    List<BorrowRecord> findByUserIdAndStatus(Long userId, String status);

    // 某读者借阅过某本书且未归还
    List<BorrowRecord> findByUserIdAndBookIdAndStatus(Long userId, Long bookId, String status);
}
