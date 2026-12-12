package ru.ngueu.autosalon.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;
import ru.ngueu.autosalon.domain.PaymentType;

/** Запрос на оформление сделки. */
public record SaleRequest(
        @NotNull(message = "Автомобиль обязателен")
        Long carId,

        @NotNull(message = "Клиент обязателен")
        Long clientId,

        @NotNull(message = "Сотрудник обязателен")
        Long employeeId,

        @NotNull(message = "Цена обязательна")
        @DecimalMin(value = "0.01", message = "Цена должна быть положительной")
        BigDecimal price,

        @NotNull(message = "Форма оплаты обязательна")
        PaymentType paymentType
) {
}
