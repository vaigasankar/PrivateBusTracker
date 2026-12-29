
package com.privatebustracker.service;

import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import com.privatebustracker.entity.Admin;
import com.privatebustracker.entity.BusAccount;
import com.privatebustracker.repository.AdminRepository;
import com.privatebustracker.repository.BusAccountRepository;

@Service
public class CustomUserDetailsService implements UserDetailsService {

    private final BusAccountRepository busAccountRepository;
    private final AdminRepository adminRepository;

    public CustomUserDetailsService(
            BusAccountRepository busAccountRepository,
            AdminRepository adminRepository) {

        this.busAccountRepository = busAccountRepository;
        this.adminRepository = adminRepository;
    }

    @Override
    public UserDetails loadUserByUsername(String username)
            throws UsernameNotFoundException {

        // Check Admin account first
        Admin admin = adminRepository.findByUsername(username)
                .orElse(null);

        if (admin != null) {

            if (!admin.isActive()) {
                throw new UsernameNotFoundException(
                        "Admin account is inactive");
            }

            return User.builder()
                    .username(admin.getUsername())
                    .password(admin.getPassword())
                    .roles("ADMIN")
                    .build();
        }

        // Otherwise check Bus account
        BusAccount account = busAccountRepository.findByUsername(username)
                .orElseThrow(() ->
                        new UsernameNotFoundException(
                                "Account not found: " + username));

        if (!account.isActive()) {
            throw new UsernameNotFoundException(
                    "Bus account is inactive");
        }

        return User.builder()
                .username(account.getUsername())
                .password(account.getPassword())
                .roles("BUS")
                .build();
    }
}
