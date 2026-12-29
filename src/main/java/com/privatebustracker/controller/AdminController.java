
package com.privatebustracker.controller;

import org.springframework.http.ResponseEntity;
import java.security.Principal;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import com.privatebustracker.entity.Admin;
import com.privatebustracker.service.AdminService;

@RestController
@RequestMapping("/api/admin")
public class AdminController {

    private final AdminService adminService;

    public AdminController(AdminService adminService) {
        this.adminService = adminService;
    }

    @GetMapping("/{username}")
    public ResponseEntity<Admin> getAdmin(@PathVariable String username) {

        Admin admin = adminService.getAdminByUsername(username);

        admin.setPassword(null);

        return ResponseEntity.ok(admin);
    }
    @PutMapping("/{username}/password")
    public ResponseEntity<String> changePassword(
            @PathVariable String username,
            @RequestBody ChangePasswordRequest request,
            Principal principal) {

        if (!username.equals(principal.getName())) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN)
                    .body("You can only change your own password");
        }

        adminService.changePassword(
                username,
                request.currentPassword(),
                request.newPassword()
        );

        return ResponseEntity.ok("Password changed successfully");
    }

    public record ChangePasswordRequest(
            String currentPassword,
            String newPassword
    ) {}
}
