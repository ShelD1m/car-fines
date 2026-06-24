package ru.transport.fines.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import java.time.LocalDate;

public final class OwnerDtos {
    private OwnerDtos() {}

    public record OwnerRequest(
            @NotBlank(message = "Укажите фамилию") String lastName,
            @NotBlank(message = "Укажите имя") String firstName,
            String middleName,
            @NotBlank(message = "Укажите телефон") String phone,
            @NotBlank(message = "Укажите email") @Email(message = "Некорректный email") String email,
            LocalDate birthDate
    ) {}

    public record OwnerResponse(
            Long id,
            String lastName,
            String firstName,
            String middleName,
            String fullName,
            String phone,
            String email,
            LocalDate birthDate
    ) {}
}
