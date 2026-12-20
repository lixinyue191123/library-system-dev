package com.library.controller;

import com.library.common.SessionUtil;
import com.library.entity.Book;
import com.library.repository.BookRepository;
import com.library.repository.CategoryRepository;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;

/**
 * 图书浏览/查询页（访客未登录也可访问）。
 */
@Controller
public class BookViewController {

    private final BookRepository bookRepository;
    private final CategoryRepository categoryRepository;

    public BookViewController(BookRepository bookRepository, CategoryRepository categoryRepository) {
        this.bookRepository = bookRepository;
        this.categoryRepository = categoryRepository;
    }

    @GetMapping({"/", "/book/list"})
    public String list(@RequestParam(required = false) String keyword,
                       @RequestParam(required = false) Long categoryId,
                       Model model, HttpSession session) {
        List<Book> books;
        if (categoryId != null) {
            books = bookRepository.findByCategoryId(categoryId);
        } else if (keyword != null && !keyword.trim().isEmpty()) {
            books = bookRepository.findByBookNameContainingOrAuthorContaining(keyword.trim(), keyword.trim());
        } else {
            books = bookRepository.findAll();
        }
        model.addAttribute("bookList", books);
        model.addAttribute("keyword", keyword);
        model.addAttribute("categoryId", categoryId);
        model.addAttribute("categoryList", categoryRepository.findAll());
        model.addAttribute("loginName", SessionUtil.getLoginName(session));
        model.addAttribute("role", SessionUtil.getRole(session));
        return "book-list";
    }
}
