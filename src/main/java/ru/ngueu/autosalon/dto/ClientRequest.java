package ru.ngueu.autosalon.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import java.time.LocalDate;

/** Запрос на регистрацию клиента. */
public record ClientRequest(
        @NotBlank(message = "Фамилия обязательна")
        String lastName,

        @NotBlank(message = "Имя обязательно")
        String firstName,

        String middleName,

        @NotBlank(message = "Телефон обязателен")
        @Pattern(regexp = "^\\+?[0-9]{10,15}$", message = "Телефон должен содержать 10–15 цифр")
        String phone,

        @Email(message = "Некорректный адрес электронной почты")
        String email,

        @Pattern(regexp = "^$|^[0-9]{4}$", message = "Серия паспорта — 4 цифры")
        String passportSeries,

        @Pattern(regexp = "^$|^[0-9]{6}$", message = "Номер паспорта — 6 цифр")
        String passportNumber,

        LocalDate birthDate
) {
}
