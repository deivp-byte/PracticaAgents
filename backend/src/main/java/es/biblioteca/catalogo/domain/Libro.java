package es.biblioteca.catalogo.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.PrePersist;
import jakarta.persistence.PreUpdate;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;

@Entity
@Table(name = "libro", uniqueConstraints = @UniqueConstraint(name = "uq_libro_isbn", columnNames = "isbn"))
public class Libro {
    private static final String ISBN_PATTERN = "^([0-9]{9}[0-9X]|[0-9]{13})$";

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank
    @Pattern(regexp = ISBN_PATTERN)
    @Column(nullable = false, length = 13)
    private String isbn;

    @NotBlank
    @Column(nullable = false, columnDefinition = "text")
    private String titulo;

    @NotBlank
    @Column(nullable = false, columnDefinition = "text")
    private String autor;

    @NotNull
    @Column(name = "anio_publicacion", nullable = false)
    private Integer anioPublicacion;

    @Column(columnDefinition = "text")
    private String editorial;

    protected Libro() {
    }

    public Libro(String isbn, String titulo, String autor, Integer anioPublicacion, String editorial) {
        this.isbn = normalizarIsbn(isbn);
        this.titulo = titulo;
        this.autor = autor;
        this.anioPublicacion = anioPublicacion;
        this.editorial = editorial;
    }

    @PrePersist
    @PreUpdate
    void normalizarAntesDeGuardar() {
        isbn = normalizarIsbn(isbn);
    }

    public static String normalizarIsbn(String isbn) {
        return isbn == null ? null : isbn.replaceAll("[\\s-]", "");
    }

    public Long getId() {
        return id;
    }

    public String getIsbn() {
        return isbn;
    }

    public void setIsbn(String isbn) {
        this.isbn = normalizarIsbn(isbn);
    }

    public String getTitulo() {
        return titulo;
    }

    public void setTitulo(String titulo) {
        this.titulo = titulo;
    }

    public String getAutor() {
        return autor;
    }

    public void setAutor(String autor) {
        this.autor = autor;
    }

    public Integer getAnioPublicacion() {
        return anioPublicacion;
    }

    public void setAnioPublicacion(Integer anioPublicacion) {
        this.anioPublicacion = anioPublicacion;
    }

    public String getEditorial() {
        return editorial;
    }

    public void setEditorial(String editorial) {
        this.editorial = editorial;
    }
}
