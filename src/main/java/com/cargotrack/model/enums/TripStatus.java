package com.cargotrack.model.enums;

/**
 * Статус на курс (маршрут).
 */
public enum TripStatus {
    PLANNED("Планиран"),
    ACTIVE("Активен"),
    COMPLETED("Завършен"),
    CANCELLED("Отказан");

    private final String displayName;

    TripStatus(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }
}
