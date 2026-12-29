package com.privatebustracker.controller;

import java.util.List;


import org.springframework.web.bind.annotation.*;

import com.privatebustracker.entity.BusSchedule;
import com.privatebustracker.service.BusScheduleService;
import org.springframework.security.core.Authentication;

@RestController
@RequestMapping("/api/schedules")
@CrossOrigin
public class BusScheduleController {

    private final BusScheduleService busScheduleService;

    public BusScheduleController(BusScheduleService busScheduleService) {
        this.busScheduleService = busScheduleService;
    }

    @PostMapping
    public BusSchedule addSchedule(@RequestBody BusSchedule schedule) {
        return busScheduleService.addSchedule(schedule);
    }

    @GetMapping
    public List<BusSchedule> getAllSchedules() {
        return busScheduleService.getAllSchedules();
    }

    @GetMapping("/{id}")
    public BusSchedule getScheduleById(@PathVariable Long id) {
        return busScheduleService.getScheduleById(id);
    }
    
    @GetMapping("/my-schedules")
    public List<BusSchedule> getMySchedules(
            Authentication authentication) {

        String username = authentication.getName();

        return busScheduleService.getMySchedules(username);
    }
    
    @GetMapping("/bus/{busId}")
    public List<BusSchedule> getSchedulesByBus(@PathVariable Long busId) {
        return busScheduleService.getSchedulesByBus(busId);
    }

    @GetMapping("/route/{routeId}")
    public List<BusSchedule> getSchedulesByRoute(@PathVariable Long routeId) {
        return busScheduleService.getSchedulesByRoute(routeId);
    }

    @PutMapping("/{id}")
    public BusSchedule updateSchedule(
            @PathVariable Long id,
            @RequestBody BusSchedule schedule) {
        return busScheduleService.updateSchedule(id, schedule);
    }

    @DeleteMapping("/{id}")
    public String deleteSchedule(@PathVariable Long id) {
        busScheduleService.deleteSchedule(id);
        return "Bus schedule deleted successfully";
    }
    
}