package ru.ngueu.autosalon.domain;

/** Статус сделки. */
public enum SaleStatus {
    COMPLETED("завершена"),
    CANCELED("отменена");

    private final String label;

    SaleStatus(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }
}
