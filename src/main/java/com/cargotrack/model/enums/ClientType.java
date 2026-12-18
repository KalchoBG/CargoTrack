package com.cargotrack.model.enums;

/**
 * Тип на клиента – физическо или юридическо лице.
 */
public enum ClientType {
    PRIVATE("Физическо лице"),
    COMPANY("Юридическо лице");

    private final String displayName;

    ClientType(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }
}
