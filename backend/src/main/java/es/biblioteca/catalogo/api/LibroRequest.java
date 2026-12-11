package es.biblioteca.catalogo.api;

import es.biblioteca.catalogo.domain.Libro;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record LibroRequest(
        @NotBlank(message = "El ISBN es obligatorio") String isbn,
        @NotBlank(message = "El título es obligatorio") String titulo,
        @NotBlank(message = "El autor es obligatorio") String autor,
        @NotNull(message = "El año de publicación es obligatorio") Integer anioPublicacion,
        String editorial) {
    public Libro toDomain() {
        return new Libro(isbn, titulo, autor, anioPublicacion, editorial);
    }
}
