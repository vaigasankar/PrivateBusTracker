
package com.privatebustracker.controller;

import java.security.Principal;
import java.time.LocalTime;
import java.util.List;

import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import com.privatebustracker.entity.ScheduleStopTime;
import com.privatebustracker.service.ScheduleStopTimeService;

@RestController
@RequestMapping("/api/schedule-stop-times")
@CrossOrigin
public class ScheduleStopTimeController {

    private final ScheduleStopTimeService timingService;

    public ScheduleStopTimeController(
            ScheduleStopTimeService timingService) {
        this.timingService = timingService;
    }

    // Bus account adds or edits a stop arrival time
    @PostMapping
    @ResponseStatus(HttpStatus.OK)
    public ScheduleStopTime saveTiming(
            @RequestParam Long scheduleId,
            @RequestParam Long routeStopId,
            @RequestParam
            @DateTimeFormat(iso = DateTimeFormat.ISO.TIME)
            LocalTime arrivalTime,
            Principal principal) {

        return timingService.saveTiming(
                scheduleId,
                routeStopId,
                arrivalTime,
                principal.getName()
        );
    }

    // Public API: passengers can view schedule timings
    @GetMapping("/schedule/{id}")
    public List<ScheduleStopTime> getTimings(
            @PathVariable Long id) {

        return timingService.getTimings(id);
    }

    // Bus account views its own schedule timings
    @GetMapping("/my-schedule/{id}")
    public List<ScheduleStopTime> getMyTimings(
            @PathVariable Long id,
            Principal principal) {

        return timingService.getMyTimings(
                id, principal.getName());
    }
}
