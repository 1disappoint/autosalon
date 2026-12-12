package ru.ngueu.autosalon.dto;

import java.math.BigDecimal;

/** Сводные показатели для главной страницы. */
public record DashboardStats(
        long carsInStock,
        long carsReserved,
        long carsSold,
        BigDecimal stockValue,
        long clients,
        long monthDeals,
        BigDecimal monthRevenue
) {
}
