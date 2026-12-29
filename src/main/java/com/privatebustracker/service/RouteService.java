
package com.privatebustracker.service;

import java.util.List;

import org.springframework.stereotype.Service;

import com.privatebustracker.entity.Route;
import com.privatebustracker.repository.RouteRepository;

@Service
public class RouteService {

    private final RouteRepository routeRepository;

    public RouteService(RouteRepository routeRepository) {
        this.routeRepository = routeRepository;
    }

    public Route addRoute(Route route) {
        return routeRepository.save(route);
    }

    public List<Route> getAllRoutes() {
        return routeRepository.findAll();
    }

    public Route getRouteById(Long id) {
        return routeRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Route not found!"));
    }

    public Route updateRoute(Long id, Route updatedRoute) {
        Route existingRoute = getRouteById(id);

        existingRoute.setRouteName(updatedRoute.getRouteName());
        existingRoute.setStartingPoint(updatedRoute.getStartingPoint());
        existingRoute.setDestination(updatedRoute.getDestination());
        existingRoute.setActive(updatedRoute.isActive());

        return routeRepository.save(existingRoute);
    }

    public void deleteRoute(Long id) {
        routeRepository.delete(getRouteById(id));
    }
}
