package com.library.controller;

import com.library.common.SessionUtil;
import com.library.entity.Admin;
import com.library.entity.Book;
import com.library.entity.Category;
import com.library.entity.Fine;
import com.library.entity.User;
import com.library.repository.CategoryRepository;
import com.library.service.AdminService;
import com.library.service.BookService;
import com.library.service.BorrowService;
import com.library.service.UserService;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

/**
 * 管理员端：图书信息管理、用户信息管理、逾期罚款处理。
 */
@Controller
@RequestMapping("/admin")
public class AdminController {

    private final BookService bookService;
    private final UserService userService;
    private final BorrowService borrowService;
    private final AdminService adminService;
    private final CategoryRepository categoryRepository;

    public AdminController(BookService bookService, UserService userService,
                           BorrowService borrowService, AdminService adminService,
                           CategoryRepository categoryRepository) {
        this.bookService = bookService;
        this.userService = userService;
        this.borrowService = borrowService;
        this.adminService = adminService;
        this.categoryRepository = categoryRepository;
    }

    // ===== 图书管理 =====
    @GetMapping("/books")
    public String books(Model model, HttpSession session) {
        model.addAttribute("bookList", bookService.findAllBook());
        model.addAttribute("categoryList", categoryRepository.findAll());
        model.addAttribute("loginName", SessionUtil.getLoginName(session));
        return "admin-books";
    }

    @PostMapping("/books/add")
    public String addBook(@RequestParam String bookName,
                          @RequestParam String author,
                          @RequestParam(required = false) String isbn,
                          @RequestParam(required = false) String publisher,
                          @RequestParam(required = false) LocalDate publishDate,
                          @RequestParam(required = false) Long categoryId,
                          @RequestParam(required = false) BigDecimal price,
                          @RequestParam(required = false, defaultValue = "1") Integer totalCount,
                          @RequestParam(required = false) String location,
                          @RequestParam(required = false) String description) {
        Book book = new Book();
        book.setBookName(bookName);
        book.setAuthor(author);
        book.setIsbn(isbn);
        book.setPublisher(publisher);
        book.setPublishDate(publishDate);
        book.setPrice(price);
        book.setTotalCount(totalCount == null ? 1 : totalCount);
        book.setAvailableCount(book.getTotalCount());
        book.setLocation(location);
        book.setDescription(description);
        book.setStatus(1);

        if (categoryId != null) {
            Category category = categoryRepository.findById(categoryId).orElse(null);
            book.setCategory(category);
        }

        bookService.saveBook(book);
        return "redirect:/admin/books";
    }

    @PostMapping("/books/delete")
    public String deleteBook(@RequestParam Long id) {
        bookService.deleteBook(id);
        return "redirect:/admin/books";
    }

    // ===== 用户管理 =====
    @GetMapping("/users")
    public String users(Model model, HttpSession session) {
        model.addAttribute("userList", userService.findAllUser());
        model.addAttribute("adminList", adminService.findAllAdmin());
        model.addAttribute("loginName", SessionUtil.getLoginName(session));
        return "admin-users";
    }

    @PostMapping("/users/delete")
    public String deleteUser(@RequestParam Long id) {
        userService.deleteUser(id);
        return "redirect:/admin/users";
    }

    // ===== 分类管理 =====
    @GetMapping("/categories")
    public String categories(Model model, HttpSession session) {
        fillCategoryModel(model);
        model.addAttribute("loginName", SessionUtil.getLoginName(session));
        return "admin-categories";
    }

    private void fillCategoryModel(Model model) {
        List<Category> categories = categoryRepository.findAll();
        model.addAttribute("categoryList", categories);
        model.addAttribute("bookCountMap", categories.stream()
                .collect(java.util.stream.Collectors.toMap(
                        Category::getId,
                        c -> bookService.findAllBook().stream().filter(b -> b.getCategory() != null && c.getId().equals(b.getCategory().getId())).count()
                )));
    }

    @PostMapping("/categories/add")
    public String addCategory(@RequestParam String categoryName,
                              @RequestParam(required = false) String description,
                              @RequestParam(required = false) Integer sortOrder,
                              Model model) {
        String name = categoryName == null ? "" : categoryName.trim();
        if (name.isEmpty()) {
            model.addAttribute("categoryError", "分类名称不能为空");
            fillCategoryModel(model);
            return "admin-categories";
        }
        if (categoryRepository.findByCategoryName(name).isPresent()) {
            model.addAttribute("categoryError", "分类已存在：" + name);
            fillCategoryModel(model);
            return "admin-categories";
        }
        Category category = new Category();
        category.setCategoryName(name);
        category.setDescription(description);
        category.setSortOrder(sortOrder == null ? 0 : sortOrder);
        categoryRepository.save(category);
        return "redirect:/admin/categories";
    }

    @PostMapping("/categories/delete")
    public String deleteCategory(@RequestParam Long id, Model model) {
        long bookCount = bookService.findAllBook().stream()
                .filter(b -> b.getCategory() != null && id.equals(b.getCategory().getId()))
                .count();
        if (bookCount > 0) {
            model.addAttribute("categoryError", "该分类下还有 " + bookCount + " 本图书，不能删除，请先移走或删除这些图书");
            fillCategoryModel(model);
            return "admin-categories";
        }
        categoryRepository.deleteById(id);
        return "redirect:/admin/categories";
    }

    // ===== 逾期罚款处理 =====
    @GetMapping("/fines")
    public String fines(Model model, HttpSession session) {
        List<Fine> fines = borrowService.findAllFines();
        model.addAttribute("fineList", fines);
        model.addAttribute("loginName", SessionUtil.getLoginName(session));
        return "admin-fines";
    }

    @PostMapping("/fines/pay")
    public String payFine(@RequestParam Long fineId) {
        borrowService.payFine(fineId);
        return "redirect:/admin/fines";
    }
}
