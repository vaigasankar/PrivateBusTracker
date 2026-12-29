
package com.privatebustracker.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.privatebustracker.entity.Bus;

@Repository
public interface BusRepository extends JpaRepository<Bus, Long> {

    boolean existsByRegistrationNumber(String registrationNumber);

}
