package ru.ngueu.autosalon.dto;

import java.math.BigDecimal;

/** Строка отчёта «Продажи по моделям». */
public record ModelSalesRow(String brand, String model, long deals, BigDecimal revenue) {

    public String title() {
        return brand + " " + model;
    }
}
