package edu.pe.vallegrande.AuthenticationService.dto;

import java.util.Map;
import java.util.UUID;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * DTO para las solicitudes de creación de usuarios
 * Requiere password obligatorio
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UserCreateRequestDto {

    @NotBlank(message = "El username es obligatorio")
    @Size(min = 3, max = 50, message = "El username debe tener entre 3 y 50 caracteres")
    private String username;

    @NotBlank(message = "La contraseña es obligatoria")
    @Size(min = 8, max = 100, message = "La contraseña debe tener entre 8 y 100 caracteres")
    private String password;

    @NotNull(message = "El personId es obligatorio")
    private UUID personId;

    // Campos opcionales hasta que los microservicios de areas y positions estén
    // disponibles
    private UUID areaId;

    private UUID positionId;

    private UUID directManagerId;

    @Pattern(regexp = "^(ACTIVE|INACTIVE|SUSPENDED)?$", message = "El status debe ser ACTIVE, INACTIVE o SUSPENDED")
    private String status; // ACTIVE, INACTIVE, SUSPENDED

    private Map<String, Object> preferences;
}