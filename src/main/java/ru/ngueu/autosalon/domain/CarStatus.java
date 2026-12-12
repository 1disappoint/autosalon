package ru.ngueu.autosalon.domain;

/** Статус автомобиля на складе. */
public enum CarStatus {
    IN_STOCK("в наличии"),
    RESERVED("забронирован"),
    SOLD("продан"),
    WRITTEN_OFF("списан");

    private final String label;

    CarStatus(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }
}
