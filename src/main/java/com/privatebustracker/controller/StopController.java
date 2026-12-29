package com.privatebustracker.controller;

import java.util.List;

import org.springframework.web.bind.annotation.*;

import com.privatebustracker.entity.Stop;
import com.privatebustracker.service.StopService;

@RestController
@RequestMapping("/api/stops")
@CrossOrigin
public class StopController {

    private final StopService stopService;

    public StopController(StopService stopService) {
        this.stopService = stopService;
    }

    @PostMapping
    public Stop addStop(@RequestBody Stop stop) {
        return stopService.addStop(stop);
    }

    @GetMapping
    public List<Stop> getAllStops() {
        return stopService.getAllStops();
    }

    @GetMapping("/{id}")
    public Stop getStopById(@PathVariable Long id) {
        return stopService.getStopById(id);
    }

    @PutMapping("/{id}")
    public Stop updateStop(@PathVariable Long id, @RequestBody Stop stop) {
        return stopService.updateStop(id, stop);
    }

    @DeleteMapping("/{id}")
    public String deleteStop(@PathVariable Long id) {
        stopService.deleteStop(id);
        return "Stop deleted successfully";
    }
}