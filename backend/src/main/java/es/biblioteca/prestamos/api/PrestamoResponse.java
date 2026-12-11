package es.biblioteca.prestamos.api;

import es.biblioteca.catalogo.api.LibroResponse;
import es.biblioteca.prestamos.domain.Prestamo;
import es.biblioteca.prestatarios.api.PrestatarioResponse;

import java.time.LocalDate;

public record PrestamoResponse(
        Long id,
        LibroResponse libro,
        PrestatarioResponse prestatario,
        LocalDate fechaPrestamo,
        LocalDate fechaDevolucion) {
    public static PrestamoResponse from(Prestamo prestamo) {
        return new PrestamoResponse(
                prestamo.getId(),
                LibroResponse.from(prestamo.getLibro()),
                PrestatarioResponse.from(prestamo.getPrestatario()),
                prestamo.getFechaPrestamo(),
                prestamo.getFechaDevolucion());
    }
}
