package co.com.bancolombia.api;

import co.com.bancolombia.model.user.User;
import com.fasterxml.jackson.annotation.JsonProperty;
import java.math.BigDecimal;
import java.time.LocalDate;

public record UserResponse(Long id, String nombres, String apellidos,
        @JsonProperty("fecha_nacimiento") LocalDate fechaNacimiento, String direccion, String telefono,
        @JsonProperty("correo_electronico") String correoElectronico,
        @JsonProperty("salario_base") BigDecimal salarioBase) {
    static UserResponse fromDomain(User user) {
        return new UserResponse(user.getId(), user.getNombres(), user.getApellidos(), user.getFechaNacimiento(),
                user.getDireccion(), user.getTelefono(), user.getCorreoElectronico(), user.getSalarioBase());
    }
}
