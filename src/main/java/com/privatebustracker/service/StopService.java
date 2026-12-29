
package com.privatebustracker.service;

import java.util.List;

import org.springframework.stereotype.Service;

import com.privatebustracker.entity.Stop;
import com.privatebustracker.repository.StopRepository;

@Service
public class StopService {

    private final StopRepository stopRepository;

    public StopService(StopRepository stopRepository) {
        this.stopRepository = stopRepository;
    }

    public Stop addStop(Stop stop) {
        return stopRepository.save(stop);
    }

    public List<Stop> getAllStops() {
        return stopRepository.findAll();
    }

    public Stop getStopById(Long id) {
        return stopRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Stop not found!"));
    }

    public Stop updateStop(Long id, Stop updatedStop) {
        Stop existingStop = getStopById(id);

        existingStop.setStopName(updatedStop.getStopName());
        existingStop.setDistrict(updatedStop.getDistrict());

        return stopRepository.save(existingStop);
    }

    public void deleteStop(Long id) {
        stopRepository.delete(getStopById(id));
    }
}
