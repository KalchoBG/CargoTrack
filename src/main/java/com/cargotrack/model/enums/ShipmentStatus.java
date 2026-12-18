package com.cargotrack.model.enums;

/**
 * Статус на заявка (товарителница).
 *
 * Жизнен цикъл: NEW → ASSIGNED → IN_TRANSIT → DELIVERED
 * Алтернативно: NEW → REJECTED
 */
public enum ShipmentStatus {
    NEW("Нова"),
    ASSIGNED("Разпределена"),
    IN_TRANSIT("В транзит"),
    DELIVERED("Доставена"),
    REJECTED("Отказана");

    private final String displayName;

    ShipmentStatus(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }
}
