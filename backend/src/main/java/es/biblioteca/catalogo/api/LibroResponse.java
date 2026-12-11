package es.biblioteca.catalogo.api;

import es.biblioteca.catalogo.domain.Libro;

public record LibroResponse(
        Long id,
        String isbn,
        String titulo,
        String autor,
        Integer anioPublicacion,
        String editorial) {
    public static LibroResponse from(Libro libro) {
        return new LibroResponse(
                libro.getId(),
                libro.getIsbn(),
                libro.getTitulo(),
                libro.getAutor(),
                libro.getAnioPublicacion(),
                libro.getEditorial());
    }
}
