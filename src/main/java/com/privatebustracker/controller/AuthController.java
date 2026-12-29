
package com.privatebustracker.controller;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import com.privatebustracker.dto.LoginRequest;
import com.privatebustracker.dto.AuthResponse;
import com.privatebustracker.entity.BusAccount;
import com.privatebustracker.repository.BusAccountRepository;
import com.privatebustracker.service.JwtService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthenticationManager authenticationManager;
    private final BusAccountRepository busAccountRepository;
    private final JwtService jwtService;

    public AuthController(
            AuthenticationManager authenticationManager,
            BusAccountRepository busAccountRepository,
            JwtService jwtService) {

        this.authenticationManager = authenticationManager;
        this.busAccountRepository = busAccountRepository;
        this.jwtService = jwtService;
    }

    @PostMapping("/login")
    public ResponseEntity<?> login(
            @Valid @RequestBody LoginRequest request) {

        try {
            Authentication authentication =
                    authenticationManager.authenticate(
                        new UsernamePasswordAuthenticationToken(
                            request.getUsername(),
                            request.getPassword()
                        )
                    );

            String username = authentication.getName();

            boolean isAdmin = authentication.getAuthorities()
                    .stream()
                    .anyMatch(authority ->
                            authority.getAuthority().equals("ROLE_ADMIN"));

            String role;
            Long busId = null;

            if (isAdmin) {
                role = "ADMIN";
            } else {
                role = "BUS";

                BusAccount account = busAccountRepository
                        .findByUsername(username)
                        .orElseThrow(() ->
                                new RuntimeException("Bus account not found"));

                busId = account.getBus().getId();
            }

            String token = jwtService.generateToken(
                    username, role, busId);

            AuthResponse response = new AuthResponse(
                    token, username, busId, role);

            return ResponseEntity.ok(response);

        } catch (Exception e) {
            return ResponseEntity
                    .status(HttpStatus.UNAUTHORIZED)
                    .body("Invalid username or password");
        }
    }
}
