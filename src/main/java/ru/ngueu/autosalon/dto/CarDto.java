package ru.ngueu.autosalon.dto;

import java.math.BigDecimal;
import java.time.LocalDate;
import ru.ngueu.autosalon.domain.Car;
import ru.ngueu.autosalon.domain.CarStatus;

/** Представление автомобиля для интерфейса и REST API. */
public record CarDto(
        Long id,
        String vin,
        String brand,
        String model,
        String bodyType,
        String color,
        int productionYear,
        int mileageKm,
        BigDecimal price,
        CarStatus status,
        String statusLabel,
        LocalDate arrivalDate,
        Long daysInStock
) {

    public static CarDto of(Car car) {
        Long days = car.getArrivalDate() == null
                ? null
                : (long) java.time.temporal.ChronoUnit.DAYS.between(car.getArrivalDate(), LocalDate.now());
        return new CarDto(
                car.getId(),
                car.getVin(),
                car.getModel().getBrand().getName(),
                car.getModel().getName(),
                car.getModel().getBodyType(),
                car.getColor(),
                car.getProductionYear(),
                car.getMileageKm(),
                car.getPrice(),
                car.getStatus(),
                car.getStatus().getLabel(),
                car.getArrivalDate(),
                days
        );
    }

    /** Полное наименование автомобиля, например «Toyota Camry». */
    public String title() {
        return brand + " " + model;
    }
}
