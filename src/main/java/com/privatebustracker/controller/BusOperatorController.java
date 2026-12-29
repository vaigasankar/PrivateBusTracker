
package com.privatebustracker.controller;

import java.util.List;
import java.util.Map;

import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import com.privatebustracker.entity.BusAccount;
import com.privatebustracker.entity.BusSchedule;
import com.privatebustracker.entity.AvailabilityStatus;
import com.privatebustracker.entity.DailyAvailability;

import com.privatebustracker.service.BusAccountService;
import com.privatebustracker.service.BusScheduleService;
import com.privatebustracker.service.DailyAvailabilityService;

@RestController
@RequestMapping("/api/bus")
@CrossOrigin
public class BusOperatorController {

    private final BusAccountService busAccountService;
    private final BusScheduleService busScheduleService;
    private final DailyAvailabilityService availabilityService;

    public BusOperatorController(
            BusAccountService busAccountService,
            BusScheduleService busScheduleService,
            DailyAvailabilityService availabilityService) {

        this.busAccountService = busAccountService;
        this.busScheduleService = busScheduleService;
        this.availabilityService = availabilityService;
    }

    // View logged-in bus details
    @GetMapping("/me")
    public ResponseEntity<Map<String, Object>> getMyBus(
            Authentication authentication) {

        BusAccount account =
                busAccountService.getAccountByUsername(
                        authentication.getName());

        Map<String, Object> details = Map.of(
                "busId", account.getBus().getId(),
                "busName", account.getBus().getBusName(),
                "registrationNumber",
                account.getBus().getRegistrationNumber(),
                "busType", account.getBus().getBusType()
        );

        return ResponseEntity.ok(details);
    }

    // View only logged-in bus schedules
    @GetMapping("/schedules")
    public List<BusSchedule> getMySchedules(
            Authentication authentication) {

        BusAccount account =
                busAccountService.getAccountByUsername(
                        authentication.getName());

        Long busId = account.getBus().getId();

        return busScheduleService.getSchedulesByBus(busId);
    }

    // Update today's bus availability
    @PutMapping("/availability/{scheduleId}")
    public DailyAvailability updateAvailability(
            @PathVariable Long scheduleId,
            @RequestParam AvailabilityStatus status,
            @RequestParam(required = false) String reason,
            Authentication authentication) {

        return availabilityService.updateAvailability(
                scheduleId,
                status,
                reason,
                authentication.getName()
        );
    }
}
