package com.privatebustracker.service;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import com.privatebustracker.entity.Admin;
import com.privatebustracker.repository.AdminRepository;

@Service
public class AdminService {

    private final AdminRepository adminRepository;
    private final PasswordEncoder passwordEncoder;

    public AdminService(AdminRepository adminRepository,
                        PasswordEncoder passwordEncoder) {
        this.adminRepository = adminRepository;
        this.passwordEncoder = passwordEncoder;
    }

    public Admin createAdmin(Admin admin) {

        if (adminRepository.existsByUsername(admin.getUsername())) {
            throw new RuntimeException("Admin username already exists");
        }

        admin.setPassword(passwordEncoder.encode(admin.getPassword()));

        return adminRepository.save(admin);
    }

    public Admin getAdminByUsername(String username) {
        return adminRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("Admin not found"));
    }

    public boolean adminExists(String username) {
        return adminRepository.existsByUsername(username);
    }
    public void changePassword(String username,
            String currentPassword,
            String newPassword) {

   Admin admin = getAdminByUsername(username);

  if (!passwordEncoder.matches(currentPassword, admin.getPassword())) {
  throw new RuntimeException("Current password is incorrect");
  }

  if (newPassword == null || newPassword.length() < 12) {
  throw new RuntimeException("New password must contain at least 12 characters");
  }

  admin.setPassword(passwordEncoder.encode(newPassword));

  adminRepository.save(admin);
  }
}