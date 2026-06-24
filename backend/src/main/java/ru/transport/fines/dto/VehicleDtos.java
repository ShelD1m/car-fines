package ru.transport.fines.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.time.LocalDate;

public final class VehicleDtos {
    private VehicleDtos() {}

    public record VehicleRequest(
            @NotBlank(message = "Укажите госномер") String plate,
            @NotBlank(message = "Укажите VIN") @Size(min = 17, max = 17, message = "VIN должен содержать 17 символов") String vin,
            @NotBlank(message = "Укажите марку") String brand,
            @NotBlank(message = "Укажите модель") String model,
            @NotBlank(message = "Укажите категорию") String category,
            String color,
            @NotNull(message = "Укажите год выпуска") @Min(1950) @Max(2100) Integer productionYear,
            @NotNull(message = "Укажите дату регистрации") LocalDate registeredAt,
            @NotNull(message = "Укажите владельца") Long ownerId
    ) {}

    public record VehicleResponse(
            Long id,
            String plate,
            String vin,
            String brand,
            String model,
            String category,
            String color,
            Integer productionYear,
            LocalDate registeredAt,
            Long ownerId,
            String ownerName
    ) {}
}
