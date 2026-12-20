package com.library.controller;

import com.library.common.SessionUtil;
import com.library.entity.BorrowRecord;
import com.library.service.BorrowService;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

import java.util.List;

/**
 * 读者端：我的借阅记录。
 */
@Controller
@RequestMapping("/reader")
public class ReaderController {

    private final BorrowService borrowService;

    public ReaderController(BorrowService borrowService) {
        this.borrowService = borrowService;
    }

    @GetMapping("/records")
    public String records(HttpSession session, Model model) {
        Long userId = SessionUtil.getLoginId(session);
        List<BorrowRecord> records = borrowService.findActiveByUser(userId);
        // 同时展示该读者全部历史记录
        model.addAttribute("recordList", borrowService.findAllRecords().stream()
                .filter(r -> r.getUser() != null && userId.equals(r.getUser().getId()))
                .toList());
        model.addAttribute("activeCount", records.size());
        model.addAttribute("loginName", SessionUtil.getLoginName(session));
        return "reader-records";
    }
}
