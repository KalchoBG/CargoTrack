package com.cargotrack.service;

import com.cargotrack.model.Client;
import com.cargotrack.model.Shipment;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class PriceCalculatorTest {

    private PriceCalculator calculator;

    @BeforeEach
    void setUp() {
        calculator = new PriceCalculator();
    }

    private Shipment shipment(double distance, double pricePerKm, double weight, boolean loyal) {
        Client client = Client.builder().name("Тест").loyalCustomer(loyal).build();
        return Shipment.builder()
                .distanceKm(distance)
                .basePricePerKm(pricePerKm)
                .weightKg(weight)
                .volumeM3(10.0)
                .client(client)
                .build();
    }

    @Test
    void basePrice_onlyDistanceTimesPricePerKm_whenWeightUnderThreshold() {
        // 500 км × 2 лв/км = 1000 лв, тегло 500 кг (под прага) → без надценка
        Shipment s = shipment(500, 2.0, 500, false);
        assertEquals(1000.0, calculator.calculatePrice(s), 0.01);
    }

    @Test
    void weightSurcharge_appliesAbove1000kg() {
        // 100 км × 1 лв/км = 100 лв + (1500-1000) × 0.05 = 25 лв → 125 лв
        Shipment s = shipment(100, 1.0, 1500, false);
        assertEquals(125.0, calculator.calculatePrice(s), 0.01);
    }

    @Test
    void noSurcharge_atExactly1000kg() {
        Shipment s = shipment(100, 1.0, 1000, false);
        assertEquals(100.0, calculator.calculatePrice(s), 0.01);
    }

    @Test
    void loyalCustomer_gets10PercentDiscount() {
        // 500 км × 2 лв = 1000 лв, лоялен → 900 лв
        Shipment s = shipment(500, 2.0, 500, true);
        assertEquals(900.0, calculator.calculatePrice(s), 0.01);
    }

    @Test
    void loyalCustomer_discountAppliesAfterSurcharge() {
        // 100 км × 1 лв = 100 + 25 надценка = 125, лоялен → 112.50 лв
        Shipment s = shipment(100, 1.0, 1500, true);
        assertEquals(112.50, calculator.calculatePrice(s), 0.01);
    }

    @Test
    void breakdown_showsAllComponents() {
        Shipment s = shipment(100, 1.0, 1500, true);
        var bd = calculator.getBreakdown(s);
        assertEquals(100.0, bd.basePrice(), 0.01);
        assertEquals(25.0, bd.weightSurcharge(), 0.01);
        assertEquals(12.50, bd.discount(), 0.01);
        assertEquals(112.50, bd.total(), 0.01);
    }
}
