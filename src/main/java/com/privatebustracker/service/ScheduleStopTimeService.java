
package com.privatebustracker.service;

import java.time.LocalTime;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.privatebustracker.entity.BusAccount;
import com.privatebustracker.entity.BusSchedule;
import com.privatebustracker.entity.RouteStop;
import com.privatebustracker.entity.ScheduleStopTime;
import com.privatebustracker.repository.BusAccountRepository;
import com.privatebustracker.repository.BusScheduleRepository;
import com.privatebustracker.repository.RouteStopRepository;
import com.privatebustracker.repository.ScheduleStopTimeRepository;

@Service
public class ScheduleStopTimeService {

    private final ScheduleStopTimeRepository timingRepository;
    private final BusScheduleRepository scheduleRepository;
    private final RouteStopRepository routeStopRepository;
    private final BusAccountRepository accountRepository;

    public ScheduleStopTimeService(
            ScheduleStopTimeRepository timingRepository,
            BusScheduleRepository scheduleRepository,
            RouteStopRepository routeStopRepository,
            BusAccountRepository accountRepository) {

        this.timingRepository = timingRepository;
        this.scheduleRepository = scheduleRepository;
        this.routeStopRepository = routeStopRepository;
        this.accountRepository = accountRepository;
    }

    // Verify that the schedule belongs to the logged-in bus account
    private BusSchedule verifyScheduleOwnership(
            Long scheduleId, String username) {

        BusAccount account = accountRepository.findByUsername(username)
                .orElseThrow(() ->
                        new RuntimeException("Bus account not found!"));

        BusSchedule schedule = scheduleRepository.findById(scheduleId)
                .orElseThrow(() ->
                        new RuntimeException("Schedule not found!"));

        if (!schedule.getBus().getId()
                .equals(account.getBus().getId())) {

            throw new RuntimeException(
                    "You are not allowed to update this schedule!");
        }

        return schedule;
    }

    // Add or update arrival time for a stop
    @Transactional
    public ScheduleStopTime saveTiming(
            Long scheduleId,
            Long routeStopId,
            LocalTime arrivalTime,
            String username) {

        if (arrivalTime == null) {
            throw new RuntimeException("Arrival time is required!");
        }

        BusSchedule schedule =
                verifyScheduleOwnership(scheduleId, username);

        RouteStop routeStop = routeStopRepository.findById(routeStopId)
                .orElseThrow(() ->
                        new RuntimeException("Route stop not found!"));

        if (!schedule.getRoute().getId()
                .equals(routeStop.getRoute().getId())) {

            throw new RuntimeException(
                    "This stop does not belong to the schedule's route!");
        }

        ScheduleStopTime timing = timingRepository
                .findByBusScheduleIdAndRouteStopId(
                        scheduleId, routeStopId)
                .orElseGet(ScheduleStopTime::new);

        timing.setBusSchedule(schedule);
        timing.setRouteStop(routeStop);
        timing.setArrivalTime(arrivalTime);

        return timingRepository.save(timing);
    }

    // Get all stop timings for a schedule
    @Transactional(readOnly = true)
    public List<ScheduleStopTime> getTimings(Long scheduleId) {

        if (!scheduleRepository.existsById(scheduleId)) {
            throw new RuntimeException("Schedule not found!");
        }

        return timingRepository.findByBusScheduleId(scheduleId);
    }

    // Bus account can view only its own schedule timings
    @Transactional(readOnly = true)
    public List<ScheduleStopTime> getMyTimings(
            Long scheduleId, String username) {

        verifyScheduleOwnership(scheduleId, username);

        return timingRepository.findByBusScheduleId(scheduleId);
    }
}
