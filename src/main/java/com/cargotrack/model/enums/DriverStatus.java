package com.cargotrack.model.enums;

/**
 * Статус на шофьора.
 */
public enum DriverStatus {
    FREE("Свободен"),
    ON_TRIP("На курс"),
    ON_LEAVE("В отпуск");

    private final String displayName;

    DriverStatus(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }
}
