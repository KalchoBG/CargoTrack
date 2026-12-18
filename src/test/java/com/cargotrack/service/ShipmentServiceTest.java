package com.cargotrack.service;

import com.cargotrack.exception.BusinessRuleException;
import com.cargotrack.model.Client;
import com.cargotrack.model.Shipment;
import com.cargotrack.model.enums.ShipmentStatus;
import com.cargotrack.repository.ClientRepository;
import com.cargotrack.repository.ShipmentRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ShipmentServiceTest {

    @Mock
    private ShipmentRepository shipmentRepository;

    @Mock
    private ClientRepository clientRepository;

    @InjectMocks
    private ShipmentService shipmentService;

    private Client client;

    @BeforeEach
    void setUp() {
        client = Client.builder().id(1L).name("Тест ООД").eik("123456789").build();
    }

    private Shipment validShipment() {
        return Shipment.builder()
                .waybillNumber("WB-001")
                .originCity("София")
                .destinationCity("Варна")
                .distanceKm(470.0)
                .weightKg(500.0)
                .volumeM3(10.0)
                .basePricePerKm(2.0)
                .build();
    }

    @Test
    void create_setsStatusToNew_andSaves() {
        when(clientRepository.findByIdAndDeletedFalse(1L)).thenReturn(Optional.of(client));
        when(shipmentRepository.existsByWaybillNumberAndDeletedFalse("WB-001")).thenReturn(false);
        when(shipmentRepository.save(any(Shipment.class))).thenAnswer(inv -> inv.getArgument(0));

        Shipment result = shipmentService.create(validShipment(), 1L);

        assertEquals(ShipmentStatus.NEW, result.getStatus());
        assertNull(result.getTrip());
        assertEquals(client, result.getClient());
        verify(shipmentRepository).save(any(Shipment.class));
    }

    @Test
    void create_throws_whenWeightNotPositive() {
        Shipment s = validShipment();
        s.setWeightKg(0.0);
        when(clientRepository.findByIdAndDeletedFalse(1L)).thenReturn(Optional.of(client));

        BusinessRuleException ex = assertThrows(BusinessRuleException.class,
                () -> shipmentService.create(s, 1L));
        assertTrue(ex.getMessage().contains("Теглото"));
        verify(shipmentRepository, never()).save(any());
    }

    @Test
    void create_throws_whenVolumeNegative() {
        Shipment s = validShipment();
        s.setVolumeM3(-5.0);
        when(clientRepository.findByIdAndDeletedFalse(1L)).thenReturn(Optional.of(client));

        assertThrows(BusinessRuleException.class, () -> shipmentService.create(s, 1L));
        verify(shipmentRepository, never()).save(any());
    }

    @Test
    void create_throws_whenCitiesMatch() {
        Shipment s = validShipment();
        s.setDestinationCity("София");  // същият град
        when(clientRepository.findByIdAndDeletedFalse(1L)).thenReturn(Optional.of(client));

        BusinessRuleException ex = assertThrows(BusinessRuleException.class,
                () -> shipmentService.create(s, 1L));
        assertTrue(ex.getMessage().contains("съвпадат"));
        verify(shipmentRepository, never()).save(any());
    }

    @Test
    void create_throws_whenWaybillExists() {
        when(clientRepository.findByIdAndDeletedFalse(1L)).thenReturn(Optional.of(client));
        when(shipmentRepository.existsByWaybillNumberAndDeletedFalse("WB-001")).thenReturn(true);

        assertThrows(BusinessRuleException.class,
                () -> shipmentService.create(validShipment(), 1L));
        verify(shipmentRepository, never()).save(any());
    }

    @Test
    void create_throws_whenCitiesMatch_caseInsensitive() {
        Shipment s = validShipment();
        s.setOriginCity("софия");
        s.setDestinationCity("СОФИЯ");
        when(clientRepository.findByIdAndDeletedFalse(1L)).thenReturn(Optional.of(client));

        assertThrows(BusinessRuleException.class, () -> shipmentService.create(s, 1L));
    }
}
