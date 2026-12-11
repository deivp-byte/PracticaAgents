package es.biblioteca.prestamos.api;

import jakarta.validation.constraints.NotNull;

public record PrestamoRequest(
        @NotNull(message = "El id del libro es obligatorio") Long libroId,
        @NotNull(message = "El id del prestatario es obligatorio") Long prestatarioId) {
}
