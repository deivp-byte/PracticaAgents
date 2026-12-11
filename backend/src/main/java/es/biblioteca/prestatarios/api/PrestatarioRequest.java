package es.biblioteca.prestatarios.api;

import es.biblioteca.prestatarios.domain.Prestatario;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;

public record PrestatarioRequest(
        @NotBlank(message = "El nombre completo es obligatorio") String nombreCompleto,
        @NotBlank(message = "El correo es obligatorio")
        @Email(message = "El correo no tiene un formato válido")
        @Pattern(regexp = "^[^\\s@]++@[^\\s@.]++\\.[^\\s@]++$",
                message = "El correo no tiene un formato válido")
        String correo) {
    public PrestatarioRequest {
        correo = Prestatario.normalizarCorreo(correo);
    }

    public Prestatario toDomain() {
        return new Prestatario(nombreCompleto, correo);
    }
}
