
package com.privatebustracker.service;

import java.util.List;


import org.springframework.stereotype.Service;

import com.privatebustracker.entity.Bus;
import com.privatebustracker.entity.BusSchedule;
import com.privatebustracker.entity.Route;
import com.privatebustracker.repository.BusRepository;
import com.privatebustracker.repository.BusScheduleRepository;
import com.privatebustracker.repository.RouteRepository;
import com.privatebustracker.entity.BusAccount;
import com.privatebustracker.repository.BusAccountRepository;

@Service
public class BusScheduleService {

    private final BusScheduleRepository scheduleRepository;
    private final BusRepository busRepository;
    private final RouteRepository routeRepository;
    private final BusAccountRepository accountRepository;

    public BusScheduleService(
            BusScheduleRepository scheduleRepository,
            BusRepository busRepository,
            RouteRepository routeRepository,
            BusAccountRepository accountRepository) {

        this.scheduleRepository = scheduleRepository;
        this.busRepository = busRepository;
        this.routeRepository = routeRepository;
        this.accountRepository = accountRepository;
    }

    public BusSchedule addSchedule(BusSchedule schedule) {

        Long busId = schedule.getBus().getId();
        Long routeId = schedule.getRoute().getId();

        Bus bus = busRepository.findById(busId)
                .orElseThrow(() -> new RuntimeException("Bus not found!"));

        Route route = routeRepository.findById(routeId)
                .orElseThrow(() -> new RuntimeException("Route not found!"));

        schedule.setBus(bus);
        schedule.setRoute(route);

        return scheduleRepository.save(schedule);
    }

    public List<BusSchedule> getAllSchedules() {
        return scheduleRepository.findAll();
    }

    public BusSchedule getScheduleById(Long id) {
        return scheduleRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Schedule not found!"));
    }

    public List<BusSchedule> getSchedulesByBus(Long busId) {
        return scheduleRepository.findByBusId(busId);
    }
    
    public List<BusSchedule> getMySchedules(String username) {

        BusAccount account = accountRepository.findByUsername(username)
                .orElseThrow(() ->
                        new RuntimeException("Bus account not found!"));

        if (!account.isActive()) {
            throw new RuntimeException("Bus account is inactive!");
        }

        return scheduleRepository.findByBusId(
                account.getBus().getId());
    }
    
    public List<BusSchedule> getSchedulesByRoute(Long routeId) {
        return scheduleRepository.findByRouteId(routeId);
    }

    public BusSchedule updateSchedule(Long id, BusSchedule updatedSchedule) {

        BusSchedule existing = getScheduleById(id);

        if (updatedSchedule.getBus() == null ||
                updatedSchedule.getBus().getId() == null) {
            throw new RuntimeException("Bus ID is required!");
        }

        if (updatedSchedule.getRoute() == null ||
                updatedSchedule.getRoute().getId() == null) {
            throw new RuntimeException("Route ID is required!");
        }

        Bus bus = busRepository.findById(updatedSchedule.getBus().getId())
                .orElseThrow(() -> new RuntimeException("Bus not found!"));

        Route route = routeRepository.findById(updatedSchedule.getRoute().getId())
                .orElseThrow(() -> new RuntimeException("Route not found!"));

        existing.setBus(bus);
        existing.setRoute(route);
        existing.setDepartureTime(updatedSchedule.getDepartureTime());
        existing.setActive(updatedSchedule.isActive());

        return scheduleRepository.save(existing);
    }

    public void deleteSchedule(Long id) {
        scheduleRepository.delete(getScheduleById(id));
    }
}
