package com.privatebustracker.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import com.privatebustracker.entity.Admin;
import java.util.Optional;

public interface AdminRepository extends JpaRepository<Admin, Long> {

    Optional<Admin> findByUsername(String username);

    boolean existsByUsername(String username);
}