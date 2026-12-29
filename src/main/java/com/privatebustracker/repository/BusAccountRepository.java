
package com.privatebustracker.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.privatebustracker.entity.BusAccount;

@Repository
public interface BusAccountRepository extends JpaRepository<BusAccount, Long> {

    Optional<BusAccount> findByUsername(String username);

    boolean existsByUsername(String username);
    
    boolean existsByBusId(Long busId);
}
