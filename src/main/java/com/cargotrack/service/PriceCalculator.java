package com.cargotrack.service;

import com.cargotrack.model.Shipment;
import org.springframework.stereotype.Component;

/**
 * Калкулатор на цена за транспортна заявка.
 *
 * Формула: разстояние × базова_цена_км + надценка_за_тегло
 * Надценка: 0.05 лв/кг за всеки кг над 1000 кг
 * Отстъпка за лоялни клиенти: 10%
 */
@Component
public class PriceCalculator {

    public static final double WEIGHT_SURCHARGE_THRESHOLD_KG = 1000.0;
    public static final double WEIGHT_SURCHARGE_PER_KG = 0.05;
    public static final double LOYAL_CUSTOMER_DISCOUNT = 0.10;

    public double calculatePrice(Shipment shipment) {
        double basePrice = shipment.getDistanceKm() * shipment.getBasePricePerKm();
        double weightSurcharge = calculateWeightSurcharge(shipment.getWeightKg());
        double subtotal = basePrice + weightSurcharge;

        if (shipment.getClient() != null && shipment.getClient().isLoyalCustomer()) {
            subtotal *= (1.0 - LOYAL_CUSTOMER_DISCOUNT);
        }
        return round2(subtotal);
    }

    public double calculateWeightSurcharge(double weightKg) {
        if (weightKg <= WEIGHT_SURCHARGE_THRESHOLD_KG) {
            return 0.0;
        }
        return (weightKg - WEIGHT_SURCHARGE_THRESHOLD_KG) * WEIGHT_SURCHARGE_PER_KG;
    }

    public PriceBreakdown getBreakdown(Shipment shipment) {
        double basePrice = round2(shipment.getDistanceKm() * shipment.getBasePricePerKm());
        double surcharge = round2(calculateWeightSurcharge(shipment.getWeightKg()));
        double discount = 0.0;
        if (shipment.getClient() != null && shipment.getClient().isLoyalCustomer()) {
            discount = round2((basePrice + surcharge) * LOYAL_CUSTOMER_DISCOUNT);
        }
        double total = round2(basePrice + surcharge - discount);
        return new PriceBreakdown(basePrice, surcharge, discount, total);
    }

    private double round2(double value) {
        return Math.round(value * 100.0) / 100.0;
    }

    public record PriceBreakdown(double basePrice, double weightSurcharge,
                                 double discount, double total) {}
}
