package co.com.bancolombia.api;

import co.com.bancolombia.model.user.User;
import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.math.BigDecimal;
import java.time.LocalDate;

public record UserRequest(
        @NotBlank(message = "Los nombres son obligatorios") @Size(max = 150) String nombres,
        @NotBlank(message = "Los apellidos son obligatorios") @Size(max = 150) String apellidos,
        @JsonProperty("fecha_nacimiento") LocalDate fechaNacimiento,
        @Size(max = 255) String direccion,
        @Size(max = 40) String telefono,
        @JsonProperty("correo_electronico") @NotBlank(message = "El correo electrónico es obligatorio")
        @Email(message = "El correo electrónico no tiene un formato válido") @Size(max = 254) String correoElectronico,
        @JsonProperty("salario_base") @NotNull(message = "El salario base es obligatorio")
        @DecimalMin(value = "0", message = "El salario base no puede ser negativo")
        @DecimalMax(value = "15000000", message = "El salario base no puede superar 15000000")
        BigDecimal salarioBase) {
    public User toDomain() {
        return User.builder().nombres(nombres).apellidos(apellidos).fechaNacimiento(fechaNacimiento)
                .direccion(direccion).telefono(telefono).correoElectronico(correoElectronico)
                .salarioBase(salarioBase).build();
    }
}
