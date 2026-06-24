package ru.transport.fines.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import ru.transport.fines.entity.UserRole;

public final class AuthDtos {
    private AuthDtos() {}

    public record LoginRequest(
            @NotBlank(message = "Укажите логин") String username,
            @NotBlank(message = "Укажите пароль") String password
    ) {}

    public record RegisterRequest(
            @NotBlank(message = "Укажите логин") @Size(min = 3, max = 60) String username,
            @NotBlank(message = "Укажите email") @Email(message = "Некорректный email") String email,
            @NotBlank(message = "Укажите пароль") @Size(min = 6, message = "Пароль должен быть не короче 6 символов") String password,
            @NotBlank(message = "Укажите фамилию") String lastName,
            @NotBlank(message = "Укажите имя") String firstName,
            String middleName,
            @NotBlank(message = "Укажите телефон") String phone
    ) {}

    public record UserResponse(
            boolean authenticated,
            Long id,
            String username,
            String email,
            UserRole role,
            Long ownerId,
            String ownerName
    ) {
        public static UserResponse anonymous() {
            return new UserResponse(false, null, null, null, null, null, null);
        }
    }
}
