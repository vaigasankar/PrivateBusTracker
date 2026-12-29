
package com.privatebustracker.service;

import java.util.List;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import com.privatebustracker.entity.BusAccount;
import com.privatebustracker.entity.Bus;
import com.privatebustracker.repository.BusAccountRepository;
import com.privatebustracker.repository.BusRepository;

@Service
public class BusAccountService {

    private final BusAccountRepository accountRepository;
    private final BusRepository busRepository;
    private final PasswordEncoder passwordEncoder;

    public BusAccountService(
            BusAccountRepository accountRepository,
            BusRepository busRepository,
            PasswordEncoder passwordEncoder) {
        this.accountRepository = accountRepository;
        this.busRepository = busRepository;
        this.passwordEncoder = passwordEncoder;
    }

    public BusAccount createAccount(BusAccount account) {

        if (accountRepository.existsByUsername(account.getUsername())) {
            throw new RuntimeException("Username already exists!");
        }

        Long busId = account.getBus().getId();

        Bus bus = busRepository.findById(busId)
                .orElseThrow(() -> new RuntimeException("Bus not found!"));

        if (accountRepository.existsByBusId(busId)) {
            throw new RuntimeException("This bus already has an account!");
        }

        account.setBus(bus);
        account.setPassword(passwordEncoder.encode(account.getPassword()));

        return accountRepository.save(account);
    }

    public List<BusAccount> getAllAccounts() {
        return accountRepository.findAll();
    }

    public BusAccount getAccountByUsername(String username) {
        return accountRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("Account not found!"));
    }

    public void changePassword(Long id, String newPassword) {
    	if (newPassword == null || newPassword.length() < 8
    	        || newPassword.length() > 72) {
    	    throw new IllegalArgumentException(
    	            "Password must be between 8 and 72 characters!");
    	}
        BusAccount account = accountRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Account not found!"));

        account.setPassword(passwordEncoder.encode(newPassword));
        accountRepository.save(account);
    }

    public void deactivateAccount(Long id) {
        BusAccount account = accountRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Account not found!"));

        account.setActive(false);
        accountRepository.save(account);
    }
    public void activateAccount(Long id) {
        BusAccount account = accountRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Account not found!"));

        account.setActive(true);
        accountRepository.save(account);
    }
}
