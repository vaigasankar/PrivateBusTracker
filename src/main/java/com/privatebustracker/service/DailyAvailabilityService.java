
package com.privatebustracker.service;

import java.time.LocalDate;
import java.util.List;

import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;

import com.privatebustracker.entity.AvailabilityStatus;
import com.privatebustracker.entity.BusAccount;
import com.privatebustracker.entity.BusSchedule;
import com.privatebustracker.entity.DailyAvailability;
import com.privatebustracker.repository.BusAccountRepository;
import com.privatebustracker.repository.BusScheduleRepository;
import com.privatebustracker.repository.DailyAvailabilityRepository;

@Service
public class DailyAvailabilityService {

    private final DailyAvailabilityRepository availabilityRepository;
    private final BusScheduleRepository scheduleRepository;
    private final BusAccountRepository busAccountRepository;

    public DailyAvailabilityService(
            DailyAvailabilityRepository availabilityRepository,
            BusScheduleRepository scheduleRepository,
            BusAccountRepository busAccountRepository) {

        this.availabilityRepository = availabilityRepository;
        this.scheduleRepository = scheduleRepository;
        this.busAccountRepository = busAccountRepository;
    }

    public DailyAvailability updateAvailability(
            Long scheduleId,
            AvailabilityStatus status,
            String reason,
            String username) {

        BusAccount account = busAccountRepository.findByUsername(username)
                .orElseThrow(() ->
                        new RuntimeException("Bus account not found!"));

        if (!account.isActive()) {
            throw new AccessDeniedException("Bus account is inactive!");
        }

        BusSchedule schedule = scheduleRepository.findById(scheduleId)
                .orElseThrow(() ->
                        new RuntimeException("Schedule not found!"));

        if (!schedule.getBus().getId()
                .equals(account.getBus().getId())) {
            throw new AccessDeniedException(
                    "You cannot update another bus's availability!");
        }

        if (!schedule.isActive()) {
            throw new RuntimeException("This schedule is inactive!");
        }

        LocalDate today = LocalDate.now();

        DailyAvailability availability =
                availabilityRepository
                .findByBusScheduleIdAndAvailabilityDate(scheduleId, today)
                .orElseGet(DailyAvailability::new);

        availability.setBusSchedule(schedule);
        availability.setAvailabilityDate(today);
        availability.setStatus(status);

        if (status == AvailabilityStatus.NOT_RUNNING) {
            availability.setCancellationReason(reason);
        } else {
            availability.setCancellationReason(null);
        }

        return availabilityRepository.save(availability);
    }

    public List<DailyAvailability> getTodayAvailability() {
        return availabilityRepository.findByAvailabilityDate(LocalDate.now());
    }

    public DailyAvailability getAvailability(
            Long scheduleId, LocalDate date) {

        return availabilityRepository
                .findByBusScheduleIdAndAvailabilityDate(scheduleId, date)
                .orElseThrow(() ->
                        new RuntimeException("Availability not found!"));
    }
}
