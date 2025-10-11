package edu.pe.vallegrande.AuthenticationService.dto;

import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

/**
 * DTO para las solicitudes de creación y actualización de personas
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PersonRequestDto {
    
    @NotNull(message = "El tipo de documento es obligatorio")
    private Integer documentTypeId;
    
    @NotBlank(message = "El número de documento es obligatorio")
    @Size(min = 8, max = 20, message = "El número de documento debe tener entre 8 y 20 caracteres")
    private String documentNumber;
    
    @NotBlank(message = "El nombre es obligatorio")
    @Size(min = 2, max = 100, message = "El nombre debe tener entre 2 y 100 caracteres")
    private String firstName;
    
    @NotBlank(message = "El apellido es obligatorio")
    @Size(min = 2, max = 100, message = "El apellido debe tener entre 2 y 100 caracteres")
    private String lastName;
    
    @Size(max = 100, message = "El segundo nombre no puede exceder 100 caracteres")
    private String middleName;
    
    @Past(message = "La fecha de nacimiento debe ser en el pasado")
    private LocalDate birthDate;
    
    @Pattern(regexp = "^[MF]?$", message = "El género debe ser M o F")
    private String gender; // M, F
    
    @Size(max = 20, message = "El teléfono personal no puede exceder 20 caracteres")
    private String personalPhone;
    
    @Size(max = 20, message = "El teléfono de trabajo no puede exceder 20 caracteres")
    private String workPhone;
    
    @Email(message = "El email debe ser válido")
    @Size(max = 200, message = "El email no puede exceder 200 caracteres")
    private String personalEmail;
    
    @Size(max = 500, message = "La dirección no puede exceder 500 caracteres")
    private String address;
}