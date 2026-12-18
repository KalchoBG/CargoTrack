package com.cargotrack.service;

import com.cargotrack.exception.BusinessRuleException;
import com.cargotrack.exception.ResourceNotFoundException;
import com.cargotrack.model.Driver;
import com.cargotrack.model.enums.DriverStatus;
import com.cargotrack.repository.DriverRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class DriverService {

    private final DriverRepository driverRepository;

    public List<Driver> findAll() {
        return driverRepository.findByDeletedFalse();
    }

    public Driver findById(Long id) {
        return driverRepository.findByIdAndDeletedFalse(id)
                .orElseThrow(() -> new ResourceNotFoundException("Шофьор", id));
    }

    public List<Driver> findAvailable() {
        return driverRepository.findByDeletedFalseAndStatusOrderByFullNameAsc(DriverStatus.FREE);
    }

    public List<Driver> search(String query) {
        if (query == null || query.isBlank()) {
            return findAll();
        }
        return driverRepository.findByDeletedFalseAndFullNameContainingIgnoreCase(query);
    }

    @Transactional
    public Driver create(Driver driver) {
        if (driverRepository.existsByLicenseNumberAndDeletedFalse(driver.getLicenseNumber())) {
            throw new BusinessRuleException(
                    "Шофьор с книжка " + driver.getLicenseNumber() + " вече съществува");
        }
        driver.setId(null);
        driver.setDeleted(false);
        if (driver.getStatus() == null) {
            driver.setStatus(DriverStatus.FREE);
        }
        return driverRepository.save(driver);
    }

    @Transactional
    public Driver update(Long id, Driver updated) {
        Driver existing = findById(id);
        if (!existing.getLicenseNumber().equals(updated.getLicenseNumber())
                && driverRepository.existsByLicenseNumberAndDeletedFalse(updated.getLicenseNumber())) {
            throw new BusinessRuleException(
                    "Шофьор с книжка " + updated.getLicenseNumber() + " вече съществува");
        }
        existing.setFullName(updated.getFullName());
        existing.setLicenseNumber(updated.getLicenseNumber());
        existing.setCategories(updated.getCategories());
        existing.setStatus(updated.getStatus());
        return driverRepository.save(existing);
    }

    @Transactional
    public void delete(Long id) {
        Driver driver = findById(id);
        if (driver.getStatus() == DriverStatus.ON_TRIP) {
            throw new BusinessRuleException("Шофьорът е на курс и не може да бъде изтрит");
        }
        driver.setDeleted(true);
        driverRepository.save(driver);
    }
}
