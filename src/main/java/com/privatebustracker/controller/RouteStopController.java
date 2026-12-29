package com.privatebustracker.controller;

import java.util.List;

import org.springframework.web.bind.annotation.*;

import com.privatebustracker.entity.RouteStop;
import com.privatebustracker.service.RouteStopService;

@RestController
@RequestMapping("/api/route-stops")
@CrossOrigin
public class RouteStopController {

    private final RouteStopService routeStopService;

    public RouteStopController(RouteStopService routeStopService) {
        this.routeStopService = routeStopService;
    }

    @PostMapping
    public RouteStop addRouteStop(@RequestBody RouteStop routeStop) {
        return routeStopService.addRouteStop(routeStop);
    }

    @GetMapping
    public List<RouteStop> getAllRouteStops() {
        return routeStopService.getAllRouteStops();
    }

    @GetMapping("/route/{routeId}")
    public List<RouteStop> getStopsByRoute(@PathVariable Long routeId) {
        return routeStopService.getStopsByRoute(routeId);
    }

    @DeleteMapping("/{id}")
    public String deleteRouteStop(@PathVariable Long id) {
        routeStopService.deleteRouteStop(id);
        return "Route stop deleted successfully";
    }
}