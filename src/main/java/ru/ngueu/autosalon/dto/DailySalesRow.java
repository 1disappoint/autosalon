package ru.ngueu.autosalon.dto;

import java.math.BigDecimal;
import java.time.LocalDate;

/** Строка отчёта «Продажи по дням». */
public record DailySalesRow(LocalDate saleDate, long deals, BigDecimal revenue) {
}
