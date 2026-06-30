package com.grama.waste.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import lombok.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "vehicles")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Vehicle {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "Vehicle number is required")
    @Column(name = "vehicle_number", unique = true, nullable = false)
    private String vehicleNumber;

    @NotBlank(message = "Vehicle type is required")
    @Column(name = "vehicle_type", nullable = false)
    private String vehicleType;

    @NotBlank(message = "Driver name is required")
    @Column(name = "driver_name", nullable = false)
    private String driverName;

    @NotBlank(message = "Driver phone is required")
    @Column(name = "driver_phone", nullable = false)
    private String driverPhone;

    @NotBlank(message = "Area is required")
    @Column(nullable = false)
    private String area;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private VehicleStatus status = VehicleStatus.AVAILABLE;

    @Column(name = "created_at")
    private LocalDateTime createdAt;

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
    }

    public enum VehicleStatus {
        AVAILABLE, ASSIGNED, MAINTENANCE
    }
}
