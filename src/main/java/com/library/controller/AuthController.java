package com.library.controller;

import com.library.common.SessionUtil;
import com.library.entity.Admin;
import com.library.entity.User;
import com.library.service.AdminService;
import com.library.service.UserService;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.Optional;

/**
 * 登录 / 注册 / 退出。
 * 访客可访问注册；登录后按角色跳转读者或管理员页面。
 */
@Controller
public class AuthController {

    private final UserService userService;
    private final AdminService adminService;

    public AuthController(UserService userService, AdminService adminService) {
        this.userService = userService;
        this.adminService = adminService;
    }

    // 登录页
    @GetMapping("/login")
    public String loginPage(HttpSession session) {
        if (SessionUtil.isLogin(session)) {
            return SessionUtil.isAdmin(session) ? "redirect:/admin/books" : "redirect:/reader/records";
        }
        return "login";
    }

    // 登录提交
    @PostMapping("/login")
    public String login(@RequestParam String username,
                        @RequestParam String password,
                        HttpSession session,
                        Model model) {
        // 先查读者
        Optional<User> userOpt = userService.getByUsername(username);
        if (userOpt.isPresent() && userService.matches(password, userOpt.get().getPassword())) {
            User user = userOpt.get();
            SessionUtil.setLogin(session, user.getId(), user.getRealName(), SessionUtil.ROLE_READER);
            return "redirect:/reader/records";
        }
        // 再查管理员
        Optional<Admin> adminOpt = adminService.getByUsername(username);
        if (adminOpt.isPresent() && adminService.matches(password, adminOpt.get().getPassword())) {
            Admin admin = adminOpt.get();
            SessionUtil.setLogin(session, admin.getId(), admin.getName(), SessionUtil.ROLE_ADMIN);
            return "redirect:/admin/books";
        }

        model.addAttribute("error", "账号或密码错误");
        return "login";
    }

    // 注册页
    @GetMapping("/register")
    public String registerPage() {
        return "register";
    }

    // 注册提交
    @PostMapping("/register")
    public String register(@RequestParam String username,
                           @RequestParam String password,
                           @RequestParam String realName,
                           @RequestParam(required = false) String phone,
                           @RequestParam(required = false) String gender,
                           Model model) {
        try {
            userService.register(username, password, realName, phone, gender);
            return "redirect:/login?registered=1";
        } catch (IllegalArgumentException e) {
            model.addAttribute("error", e.getMessage());
            return "register";
        }
    }

    // 退出
    @GetMapping("/logout")
    public String logout(HttpSession session) {
        SessionUtil.logout(session);
        return "redirect:/book/list";
    }
}
