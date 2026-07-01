package com.example.ss12_ss03.config;

import com.example.ss12_ss03.entity.AdminUser;
import com.example.ss12_ss03.repository.AdminUserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

@Component
public class DataInitializer implements CommandLineRunner {

    @Autowired
    private AdminUserRepository adminUserRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Override
    public void run(String... args) throws Exception {
        if (adminUserRepository.findByUsername("admin").isEmpty()) {
            AdminUser admin = AdminUser.builder()
                    .username("admin")
                    .password(passwordEncoder.encode("Admin@123"))
                    .fullName("Nguyễn Vận Hành")
                    .role("ADMIN")
                    .build();
            adminUserRepository.save(admin);
            System.out.println(">>> Đã khởi tạo tài khoản Admin mẫu: admin / Admin@123");
        }

        if (adminUserRepository.findByUsername("auditor").isEmpty()) {
            AdminUser auditor = AdminUser.builder()
                    .username("auditor")
                    .password(passwordEncoder.encode("Auditor@123"))
                    .fullName("Trần Kiểm Toán")
                    .role("AUDITOR")
                    .build();
            adminUserRepository.save(auditor);
            System.out.println(">>> Đã khởi tạo tài khoản Auditor mẫu: auditor / Auditor@123");
        }
    }
}
