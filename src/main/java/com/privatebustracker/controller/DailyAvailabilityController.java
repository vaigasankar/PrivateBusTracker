
package com.privatebustracker.controller;

import java.time.LocalDate;
import java.util.List;

import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import com.privatebustracker.entity.DailyAvailability;
import com.privatebustracker.entity.AvailabilityStatus;
import com.privatebustracker.service.DailyAvailabilityService;

@RestController
@RequestMapping("/api/availability")
@CrossOrigin
public class DailyAvailabilityController {

    private final DailyAvailabilityService availabilityService;

    public DailyAvailabilityController(
            DailyAvailabilityService availabilityService) {
        this.availabilityService = availabilityService;
    }
    
    @GetMapping
    public List<DailyAvailability> getAllAvailability() {
        return availabilityService.getTodayAvailability();
    }
    
    @PutMapping("/{scheduleId}")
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

    @GetMapping("/today")
    public List<DailyAvailability> getTodayAvailability() {
        return availabilityService.getTodayAvailability();
    }

    @GetMapping("/{scheduleId}")
    public DailyAvailability getAvailability(
            @PathVariable Long scheduleId,
            @RequestParam LocalDate date) {

        return availabilityService.getAvailability(scheduleId, date);
    }
}
