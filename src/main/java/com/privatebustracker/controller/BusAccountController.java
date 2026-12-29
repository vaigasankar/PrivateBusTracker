
package com.privatebustracker.controller;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.privatebustracker.entity.BusAccount;
import com.privatebustracker.service.BusAccountService;

@RestController
@RequestMapping("/api/bus-accounts")
@CrossOrigin
public class BusAccountController {

    private final BusAccountService busAccountService;

    public BusAccountController(BusAccountService busAccountService) {
        this.busAccountService = busAccountService;
    }

    // Create bus account
    @PostMapping
    public ResponseEntity<String> createAccount(
            @RequestBody BusAccount account) {

        busAccountService.createAccount(account);

        return ResponseEntity.ok(
                "Bus account created successfully");
    }

    // View all bus accounts without exposing passwords
    @GetMapping
    public List<Map<String, Object>> getAllAccounts() {

        return busAccountService.getAllAccounts()
                .stream()
                .map(account -> Map.<String, Object>of(
                        "id", account.getId(),
                        "username", account.getUsername(),
                        "busId", account.getBus().getId(),
                        "active", account.isActive()
                ))
                .collect(Collectors.toList());
    }

    // Change password using account ID
    @PutMapping("/change-password/{id}")
    public ResponseEntity<String> changePassword(
            @PathVariable Long id,
            @RequestParam String newPassword) {

        busAccountService.changePassword(id, newPassword);

        return ResponseEntity.ok(
                "Password changed successfully");
    }

    // Deactivate bus account
    @PutMapping("/deactivate/{id}")
    public ResponseEntity<String> deactivateAccount(
            @PathVariable Long id) {

        busAccountService.deactivateAccount(id);

        return ResponseEntity.ok(
                "Bus account deactivated successfully");
    }
    @PutMapping("/activate/{id}")
    public ResponseEntity<String> activateAccount(@PathVariable Long id) {

        busAccountService.activateAccount(id);

        return ResponseEntity.ok("Bus account activated successfully");
    }
}
