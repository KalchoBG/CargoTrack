package com.cargotrack.service;

import com.cargotrack.exception.BusinessRuleException;
import com.cargotrack.exception.ResourceNotFoundException;
import com.cargotrack.model.Client;
import com.cargotrack.model.Shipment;
import com.cargotrack.model.enums.ShipmentStatus;
import com.cargotrack.repository.ClientRepository;
import com.cargotrack.repository.ShipmentRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class ShipmentService {

    private final ShipmentRepository shipmentRepository;
    private final ClientRepository clientRepository;

    public List<Shipment> findAll() {
        return shipmentRepository.findByDeletedFalse();
    }

    public Shipment findById(Long id) {
        return shipmentRepository.findByIdAndDeletedFalse(id)
                .orElseThrow(() -> new ResourceNotFoundException("Заявка", id));
    }

    /** Търсене по номер на товарителница или клиент. */
    public List<Shipment> search(String query) {
        if (query == null || query.isBlank()) {
            return findAll();
        }
        return shipmentRepository.searchByWaybillOrClient(query);
    }

    /** Филтриране по статус и/или период. */
    public List<Shipment> filter(ShipmentStatus status, LocalDateTime from, LocalDateTime to) {
        if (status != null && from != null && to != null) {
            return shipmentRepository.findByDeletedFalseAndStatusAndCreatedAtBetween(status, from, to);
        }
        if (status != null) {
            return shipmentRepository.findByDeletedFalseAndStatus(status);
        }
        if (from != null && to != null) {
            return shipmentRepository.findByDeletedFalseAndCreatedAtBetween(from, to);
        }
        return findAll();
    }

    /** Неразпределени (нови) заявки – достъпни за прикачане към курс. */
    public List<Shipment> findUnassigned() {
        return shipmentRepository.findByDeletedFalseAndTripIsNullAndStatus(ShipmentStatus.NEW);
    }

    @Transactional
    public Shipment create(Shipment shipment, Long clientId) {
        Client client = clientRepository.findByIdAndDeletedFalse(clientId)
                .orElseThrow(() -> new ResourceNotFoundException("Клиент", clientId));

        validateShipment(shipment);

        if (shipmentRepository.existsByWaybillNumberAndDeletedFalse(shipment.getWaybillNumber())) {
            throw new BusinessRuleException(
                    "Заявка с товарителница " + shipment.getWaybillNumber() + " вече съществува");
        }

        shipment.setId(null);
        shipment.setClient(client);
        shipment.setStatus(ShipmentStatus.NEW);   // винаги Нова при създаване
        shipment.setTrip(null);
        shipment.setDeleted(false);
        shipment.setCreatedAt(LocalDateTime.now());
        return shipmentRepository.save(shipment);
    }

    @Transactional
    public Shipment update(Long id, Shipment updated) {
        Shipment existing = findById(id);

        if (existing.getStatus() != ShipmentStatus.NEW) {
            throw new BusinessRuleException(
                    "Редакция е възможна само за заявки със статус „Нова“");
        }

        validateShipment(updated);

        existing.setOriginCity(updated.getOriginCity());
        existing.setDestinationCity(updated.getDestinationCity());
        existing.setDistanceKm(updated.getDistanceKm());
        existing.setWeightKg(updated.getWeightKg());
        existing.setVolumeM3(updated.getVolumeM3());
        existing.setBasePricePerKm(updated.getBasePricePerKm());
        return shipmentRepository.save(existing);
    }

    /** Отказване на заявка. */
    @Transactional
    public void reject(Long id) {
        Shipment shipment = findById(id);
        if (shipment.getStatus() == ShipmentStatus.DELIVERED) {
            throw new BusinessRuleException("Доставена заявка не може да бъде отказана");
        }
        if (shipment.getStatus() == ShipmentStatus.IN_TRANSIT) {
            throw new BusinessRuleException("Заявка в транзит не може да бъде отказана");
        }
        shipment.setStatus(ShipmentStatus.REJECTED);
        shipment.setTrip(null);
        shipmentRepository.save(shipment);
    }

    @Transactional
    public void delete(Long id) {
        Shipment shipment = findById(id);
        if (shipment.getStatus() == ShipmentStatus.IN_TRANSIT) {
            throw new BusinessRuleException("Заявка в транзит не може да бъде изтрита");
        }
        shipment.setDeleted(true);
        shipmentRepository.save(shipment);
    }

    /** Бизнес валидации при създаване/редакция на заявка. */
    private void validateShipment(Shipment s) {
        if (s.getWeightKg() == null || s.getWeightKg() <= 0) {
            throw new BusinessRuleException("Теглото трябва да е положително число");
        }
        if (s.getVolumeM3() == null || s.getVolumeM3() <= 0) {
            throw new BusinessRuleException("Обемът трябва да е положително число");
        }
        if (s.getDistanceKm() == null || s.getDistanceKm() <= 0) {
            throw new BusinessRuleException("Разстоянието трябва да е положително число");
        }
        if (s.getBasePricePerKm() == null || s.getBasePricePerKm() <= 0) {
            throw new BusinessRuleException("Базовата цена на км трябва да е положително число");
        }
        if (s.getOriginCity() != null && s.getDestinationCity() != null
                && s.getOriginCity().trim().equalsIgnoreCase(s.getDestinationCity().trim())) {
            throw new BusinessRuleException("Градовете на тръгване и пристигане не могат да съвпадат");
        }
    }
}
