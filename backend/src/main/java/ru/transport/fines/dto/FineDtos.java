package ru.transport.fines.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import ru.transport.fines.entity.FineStatus;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

public final class FineDtos {
    private FineDtos() {}

    public record FineRequest(
            @NotNull(message = "Укажите автомобиль") Long vehicleId,
            Long ownerId,
            @NotNull(message = "Укажите дату нарушения") LocalDate violationDate,
            @NotBlank(message = "Укажите место нарушения") String location,
            @NotBlank(message = "Укажите описание нарушения") String description,
            @NotNull(message = "Укажите сумму") @DecimalMin(value = "1.00", message = "Сумма должна быть больше 0") BigDecimal amount,
            @NotNull(message = "Укажите статус") FineStatus status,
            @NotNull(message = "Укажите срок оплаты") LocalDate dueDate
    ) {}

    public record FineResponse(
            Long id,
            Long vehicleId,
            String vehiclePlate,
            String vehicleTitle,
            Long ownerId,
            String ownerName,
            LocalDate violationDate,
            String location,
            String description,
            BigDecimal amount,
            FineStatus status,
            LocalDate dueDate,
            LocalDateTime paidAt
    ) {}

    public record PaymentResponse(
            Long fineId,
            FineStatus status,
            LocalDateTime paidAt,
            BigDecimal amount,
            String message
    ) {}
}
