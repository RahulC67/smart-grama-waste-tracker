package com.grama.waste.service;

import com.grama.waste.entity.Vehicle;
import com.grama.waste.repository.VehicleRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
@Transactional
public class VehicleService {

    private final VehicleRepository vehicleRepository;

    public Vehicle save(Vehicle vehicle) {
        return vehicleRepository.save(vehicle);
    }

    public List<Vehicle> findAll() {
        return vehicleRepository.findAll();
    }

    public Optional<Vehicle> findById(Long id) {
        return vehicleRepository.findById(id);
    }

    public List<Vehicle> findAvailable() {
        return vehicleRepository.findByStatus(Vehicle.VehicleStatus.AVAILABLE);
    }

    public Vehicle update(Long id, Vehicle updated) {
        Vehicle existing = vehicleRepository.findById(id)
            .orElseThrow(() -> new RuntimeException("Vehicle not found: " + id));
        existing.setVehicleNumber(updated.getVehicleNumber());
        existing.setVehicleType(updated.getVehicleType());
        existing.setDriverName(updated.getDriverName());
        existing.setDriverPhone(updated.getDriverPhone());
        existing.setArea(updated.getArea());
        existing.setStatus(updated.getStatus());
        return vehicleRepository.save(existing);
    }

    public void delete(Long id) {
        vehicleRepository.deleteById(id);
    }

    public long countAll() {
        return vehicleRepository.count();
    }

    public long countAvailable() {
        return vehicleRepository.countByStatus(Vehicle.VehicleStatus.AVAILABLE);
    }
}
