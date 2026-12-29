
package com.privatebustracker.config;

import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import com.privatebustracker.entity.Admin;
import com.privatebustracker.service.AdminService;

@Component
public class AdminSetupRunner implements CommandLineRunner {

    private final AdminService adminService;

    public AdminSetupRunner(AdminService adminService) {
        this.adminService = adminService;
    }

    @Override
    public void run(String... args) {

        String username = "admintracker";
        String password = System.getenv("INITIAL_ADMIN_PASSWORD");

        if (!adminService.adminExists(username)) {

            if (password == null || password.isBlank()) {
                System.out.println(
                    "Initial admin not created. Set INITIAL_ADMIN_PASSWORD first.");
                return;
            }

            Admin admin = new Admin();
            admin.setUsername(username);
            admin.setPassword(password);
            admin.setActive(true);

            adminService.createAdmin(admin);

            System.out.println("Initial admin account created successfully!");
        }
    }
}
