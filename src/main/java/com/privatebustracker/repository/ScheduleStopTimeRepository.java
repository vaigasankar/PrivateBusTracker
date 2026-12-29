
package com.privatebustracker.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.privatebustracker.entity.ScheduleStopTime;

@Repository
public interface ScheduleStopTimeRepository
        extends JpaRepository<ScheduleStopTime, Long> {

    List<ScheduleStopTime> findByBusScheduleId(Long busScheduleId);

    Optional<ScheduleStopTime> findByBusScheduleIdAndRouteStopId(
            Long busScheduleId,
            Long routeStopId
    );
}
