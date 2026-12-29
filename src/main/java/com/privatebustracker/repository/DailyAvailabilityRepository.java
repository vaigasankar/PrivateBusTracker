
package com.privatebustracker.repository;

import java.time.LocalDate;
import java.util.Optional;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.privatebustracker.entity.DailyAvailability;

@Repository
public interface DailyAvailabilityRepository
        extends JpaRepository<DailyAvailability, Long> {

    Optional<DailyAvailability> findByBusScheduleIdAndAvailabilityDate(
            Long busScheduleId, LocalDate availabilityDate);

    List<DailyAvailability> findByAvailabilityDate(LocalDate availabilityDate);

}
