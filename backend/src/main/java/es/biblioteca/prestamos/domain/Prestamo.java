package es.biblioteca.prestamos.domain;

import es.biblioteca.catalogo.domain.Libro;
import es.biblioteca.prestatarios.domain.Prestatario;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDate;

@Entity
@Table(name = "prestamo")
public class Prestamo {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotNull
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "libro_id", nullable = false)
    private Libro libro;

    @NotNull
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "prestatario_id", nullable = false)
    private Prestatario prestatario;

    @NotNull
    @Column(name = "fecha_prestamo", nullable = false, updatable = false)
    private LocalDate fechaPrestamo;

    @Column(name = "fecha_devolucion")
    private LocalDate fechaDevolucion;

    protected Prestamo() {
    }

    public Prestamo(Libro libro, Prestatario prestatario) {
        this.libro = libro;
        this.prestatario = prestatario;
    }

    @PrePersist
    void asignarFechaPrestamo() {
        if (fechaPrestamo == null) {
            fechaPrestamo = LocalDate.now();
        }
    }

    public void registrarDevolucion() {
        if (fechaDevolucion == null) {
            fechaDevolucion = LocalDate.now();
        }
    }

    public Long getId() {
        return id;
    }

    public Libro getLibro() {
        return libro;
    }

    public Prestatario getPrestatario() {
        return prestatario;
    }

    public LocalDate getFechaPrestamo() {
        return fechaPrestamo;
    }

    public LocalDate getFechaDevolucion() {
        return fechaDevolucion;
    }
}
