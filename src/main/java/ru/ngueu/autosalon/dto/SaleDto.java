package ru.ngueu.autosalon.dto;

import java.math.BigDecimal;
import java.time.LocalDate;
import ru.ngueu.autosalon.domain.Sale;

/** Представление сделки. */
public record SaleDto(
        Long id,
        LocalDate saleDate,
        String vin,
        String carTitle,
        String clientName,
        String clientPhone,
        String employeeName,
        BigDecimal price,
        String paymentType,
        String paymentLabel,
        String status,
        String statusLabel
) {

    public static SaleDto of(Sale sale) {
        return new SaleDto(
                sale.getId(),
                sale.getSaleDate(),
                sale.getCar().getVin(),
                sale.getCar().getModel().getTitle(),
                sale.getClient().getFullName(),
                sale.getClient().getPhone(),
                sale.getEmployee().getFullName(),
                sale.getPrice(),
                sale.getPaymentType().name(),
                sale.getPaymentType().getLabel(),
                sale.getStatus().name(),
                sale.getStatus().getLabel()
        );
    }
}
