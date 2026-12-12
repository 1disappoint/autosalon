package ru.ngueu.autosalon.dto;

import java.time.LocalDate;
import ru.ngueu.autosalon.domain.Client;

/** Представление клиента. */
public record ClientDto(
        Long id,
        String lastName,
        String firstName,
        String middleName,
        String fullName,
        String phone,
        String email,
        String passportSeries,
        String passportNumber,
        LocalDate birthDate
) {

    public static ClientDto of(Client client) {
        return new ClientDto(
                client.getId(),
                client.getLastName(),
                client.getFirstName(),
                client.getMiddleName(),
                client.getFullName(),
                client.getPhone(),
                client.getEmail(),
                client.getPassportSeries(),
                client.getPassportNumber(),
                client.getBirthDate()
        );
    }
}
