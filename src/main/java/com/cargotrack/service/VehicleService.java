package com.cargotrack.service;

import com.cargotrack.exception.BusinessRuleException;
import com.cargotrack.exception.ResourceNotFoundException;
import com.cargotrack.model.Vehicle;
import com.cargotrack.model.enums.VehicleStatus;
import com.cargotrack.repository.VehicleRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class VehicleService {

    private final VehicleRepository vehicleRepository;

    public List<Vehicle> findAll() {
        return vehicleRepository.findByDeletedFalse();
    }

    public Vehicle findById(Long id) {
        return vehicleRepository.findByIdAndDeletedFalse(id)
                .orElseThrow(() -> new ResourceNotFoundException("Превозно средство", id));
    }

    public List<Vehicle> findAvailable() {
        return vehicleRepository.findByDeletedFalseAndStatusOrderByRegistrationNumberAsc(VehicleStatus.AVAILABLE);
    }

    @Transactional
    public Vehicle create(Vehicle vehicle) {
        if (vehicleRepository.existsByRegistrationNumberAndDeletedFalse(vehicle.getRegistrationNumber())) {
            throw new BusinessRuleException(
                    "Превозно средство с рег. № " + vehicle.getRegistrationNumber() + " вече съществува");
        }
        vehicle.setId(null);
        vehicle.setDeleted(false);
        if (vehicle.getStatus() == null) {
            vehicle.setStatus(VehicleStatus.AVAILABLE);
        }
        return vehicleRepository.save(vehicle);
    }

    @Transactional
    public Vehicle update(Long id, Vehicle updated) {
        Vehicle existing = findById(id);
        if (!existing.getRegistrationNumber().equals(updated.getRegistrationNumber())
                && vehicleRepository.existsByRegistrationNumberAndDeletedFalse(updated.getRegistrationNumber())) {
            throw new BusinessRuleException(
                    "Превозно средство с рег. № " + updated.getRegistrationNumber() + " вече съществува");
        }
        existing.setRegistrationNumber(updated.getRegistrationNumber());
        existing.setMaxWeightKg(updated.getMaxWeightKg());
        existing.setMaxVolumeM3(updated.getMaxVolumeM3());
        existing.setFuelConsumptionPer100Km(updated.getFuelConsumptionPer100Km());
        existing.setStatus(updated.getStatus());
        return vehicleRepository.save(existing);
    }

    @Transactional
    public void delete(Long id) {
        Vehicle vehicle = findById(id);
        if (vehicle.getStatus() == VehicleStatus.ON_TRIP) {
            throw new BusinessRuleException("Превозното средство е на курс и не може да бъде изтрито");
        }
        vehicle.setDeleted(true);
        vehicleRepository.save(vehicle);
    }
}
