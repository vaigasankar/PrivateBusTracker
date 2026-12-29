
package com.privatebustracker.service;

import java.util.List;

import org.springframework.stereotype.Service;

import com.privatebustracker.entity.Route;
import com.privatebustracker.entity.RouteStop;
import com.privatebustracker.entity.Stop;
import com.privatebustracker.repository.RouteRepository;
import com.privatebustracker.repository.RouteStopRepository;
import com.privatebustracker.repository.StopRepository;

@Service
public class RouteStopService {

    private final RouteStopRepository routeStopRepository;
    private final RouteRepository routeRepository;
    private final StopRepository stopRepository;

    public RouteStopService(
            RouteStopRepository routeStopRepository,
            RouteRepository routeRepository,
            StopRepository stopRepository) {
        this.routeStopRepository = routeStopRepository;
        this.routeRepository = routeRepository;
        this.stopRepository = stopRepository;
    }

    public RouteStop addRouteStop(RouteStop routeStop) {

        Long routeId = routeStop.getRoute().getId();
        Long stopId = routeStop.getStop().getId();

        Route route = routeRepository.findById(routeId)
                .orElseThrow(() -> new RuntimeException("Route not found!"));

        Stop stop = stopRepository.findById(stopId)
                .orElseThrow(() -> new RuntimeException("Stop not found!"));

        routeStop.setRoute(route);
        routeStop.setStop(stop);

        return routeStopRepository.save(routeStop);
    }

    public List<RouteStop> getAllRouteStops() {
        return routeStopRepository.findAll();
    }

    public List<RouteStop> getStopsByRoute(Long routeId) {
        return routeStopRepository
                .findByRouteIdOrderByStopOrderAsc(routeId);
    }

    public void deleteRouteStop(Long id) {
        RouteStop routeStop = routeStopRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Route stop not found!"));

        routeStopRepository.delete(routeStop);
    }
}
