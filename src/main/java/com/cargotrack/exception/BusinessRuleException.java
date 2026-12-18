package com.cargotrack.exception;

/**
 * Хвърля се при нарушение на бизнес правило
 * (надвишен капацитет, застъпващ се курс, невалиден статус преход и др.).
 */
public class BusinessRuleException extends RuntimeException {

    public BusinessRuleException(String message) {
        super(message);
    }
}
