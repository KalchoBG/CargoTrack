package com.cargotrack.model.enums;

/**
 * Статус на превозното средство.
 */
public enum VehicleStatus {
    AVAILABLE("Налично"),
    ON_TRIP("На курс"),
    IN_REPAIR("В ремонт"),
    RETIRED("Извадено от експлоатация");

    private final String displayName;

    VehicleStatus(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }
}
