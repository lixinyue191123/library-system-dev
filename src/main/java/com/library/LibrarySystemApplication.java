package com.library;

import com.library.entity.Admin;
import com.library.entity.Category;
import com.library.entity.User;
import com.library.repository.AdminRepository;
import com.library.repository.CategoryRepository;
import com.library.repository.UserRepository;
import com.library.service.AdminService;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;

@SpringBootApplication
public class LibrarySystemApplication {

    public static void main(String[] args) {
        SpringApplication.run(LibrarySystemApplication.class, args);
    }

    /**
     * 首次启动初始化：默认读者、默认分类、默认管理员。
     * 默认管理员账号 admin / 密码 123456（BCrypt 加密入库）。
     */
    @Bean
    public CommandLineRunner initData(UserRepository userRepository,
                                      AdminRepository adminRepository,
                                      CategoryRepository categoryRepository,
                                      AdminService adminService) {
        return args -> {
            if (categoryRepository.count() == 0) {
                Category defaultCategory = new Category();
                defaultCategory.setCategoryName("文学");
                defaultCategory.setSortOrder(1);
                defaultCategory.setDescription("默认图书分类");
                categoryRepository.save(defaultCategory);
            }

            if (userRepository.count() == 0) {
                User reader = new User();
                reader.setUsername("reader1");
                reader.setPassword(adminService.encode("123456"));
                reader.setRealName("张三");
                reader.setGender("男");
                reader.setPhone("13800000000");
                reader.setRole("reader");
                reader.setStatus("正常");
                userRepository.save(reader);
            }

            if (adminRepository.count() == 0) {
                Admin admin = new Admin();
                admin.setUsername("admin");
                admin.setPassword(adminService.encode("123456"));
                admin.setName("系统管理员");
                admin.setDepartment("图书管理部");
                adminRepository.save(admin);
            }
        };
    }
}
