package ru.ngueu.autosalon.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import java.math.BigDecimal;

/** Запрос на добавление автомобиля на склад. */
public record CarRequest(
        @NotBlank(message = "VIN обязателен")
        @Pattern(regexp = "^[A-HJ-NPR-Z0-9]{17}$", message = "VIN должен состоять из 17 символов")
        String vin,

        @NotNull(message = "Модель обязательна")
        Long modelId,

        Long supplierId,

        String color,

        @NotNull(message = "Год выпуска обязателен")
        @Min(value = 1950, message = "Год выпуска не может быть меньше 1950")
        @Max(value = 2100, message = "Год выпуска не может быть больше 2100")
        Integer productionYear,

        @NotNull(message = "Пробег обязателен")
        @Min(value = 0, message = "Пробег не может быть отрицательным")
        Integer mileageKm,

        @NotNull(message = "Цена обязательна")
        @DecimalMin(value = "0.01", message = "Цена должна быть положительной")
        BigDecimal price
) {
}
