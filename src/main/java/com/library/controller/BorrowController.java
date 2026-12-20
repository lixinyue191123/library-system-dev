package com.library.controller;

import com.library.common.SessionUtil;
import com.library.entity.BorrowRecord;
import com.library.service.BorrowService;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;

@Controller
@RequestMapping("/borrow")
public class BorrowController {

    private final BorrowService borrowService;

    public BorrowController(BorrowService borrowService) {
        this.borrowService = borrowService;
    }

    // 借阅：使用当前登录读者 ID
    @GetMapping("/borrow")
    public String borrowFromForm(@RequestParam Long bookId, HttpSession session) {
        Long userId = SessionUtil.getLoginId(session);
        if (userId == null) {
            return "redirect:/login";
        }
        borrowService.borrowBook(userId, bookId);
        return "redirect:/reader/records";
    }

    // 归还：按借阅记录 ID
    @PostMapping("/return")
    public String returnFromForm(@RequestParam Long recordId) {
        borrowService.returnBook(recordId);
        return "redirect:/reader/records";
    }

    // JSON 风格接口（保留，供测试）
    @PostMapping("/borrowBook")
    @ResponseBody
    public BorrowRecord borrowBook(@RequestParam Long userId, @RequestParam Long bookId) {
        return borrowService.borrowBook(userId, bookId);
    }

    @PostMapping("/returnBook")
    @ResponseBody
    public String returnBook(@RequestParam Long borrowRecordId) {
        borrowService.returnBook(borrowRecordId);
        return "归还成功";
    }
}
