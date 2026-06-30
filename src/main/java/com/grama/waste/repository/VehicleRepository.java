package com.grama.waste.repository;

import com.grama.waste.entity.Vehicle;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface VehicleRepository extends JpaRepository<Vehicle, Long> {
    List<Vehicle> findByStatus(Vehicle.VehicleStatus status);
    boolean existsByVehicleNumber(String vehicleNumber);
    long countByStatus(Vehicle.VehicleStatus status);
}
