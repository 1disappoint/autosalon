package ru.ngueu.autosalon.dto;

import java.math.BigDecimal;

/** Строка отчёта «Состояние склада». */
public record StockRow(String status, String statusLabel, long cars, BigDecimal totalPrice) {
}
