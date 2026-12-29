
package com.privatebustracker.service;

import java.util.List;

import org.springframework.stereotype.Service;

import com.privatebustracker.entity.Bus;
import com.privatebustracker.repository.BusRepository;

@Service
public class BusService {

    private final BusRepository busRepository;

    public BusService(BusRepository busRepository) {
        this.busRepository = busRepository;
    }

    public Bus addBus(Bus bus) {
        if (busRepository.existsByRegistrationNumber(
                bus.getRegistrationNumber())) {
            throw new RuntimeException("Registration number already exists!");
        }
        return busRepository.save(bus);
    }

    public List<Bus> getAllBuses() {
        return busRepository.findAll();
    }

    public Bus getBusById(Long id) {
        return busRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Bus not found!"));
    }

    public Bus updateBus(Long id, Bus updatedBus) {
        Bus existingBus = getBusById(id);

        existingBus.setBusName(updatedBus.getBusName());
        existingBus.setBusType(updatedBus.getBusType());
        existingBus.setActive(updatedBus.isActive());

        return busRepository.save(existingBus);
    }

    public void deleteBus(Long id) {
        busRepository.delete(getBusById(id));
    }
}
