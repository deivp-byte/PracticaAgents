package es.biblioteca.prestatarios.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.PrePersist;
import jakarta.persistence.PreUpdate;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;

import java.util.Locale;

@Entity
@Table(name = "prestatario",
        uniqueConstraints = @UniqueConstraint(name = "uq_prestatario_correo", columnNames = "correo"))
public class Prestatario {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank
    @Column(name = "nombre_completo", nullable = false, columnDefinition = "text")
    private String nombreCompleto;

    @NotBlank
    @Email
    @Pattern(regexp = "^[^\\s@]++@[^\\s@.]++\\.[^\\s@]++$")
    @Column(nullable = false, columnDefinition = "text")
    private String correo;

    protected Prestatario() {
    }

    public Prestatario(String nombreCompleto, String correo) {
        this.nombreCompleto = nombreCompleto;
        this.correo = normalizarCorreo(correo);
    }

    @PrePersist
    @PreUpdate
    void normalizarAntesDeGuardar() {
        correo = normalizarCorreo(correo);
    }

    public static String normalizarCorreo(String correo) {
        return correo == null ? null : correo.trim().toLowerCase(Locale.ROOT);
    }

    public Long getId() {
        return id;
    }

    public String getNombreCompleto() {
        return nombreCompleto;
    }

    public void setNombreCompleto(String nombreCompleto) {
        this.nombreCompleto = nombreCompleto;
    }

    public String getCorreo() {
        return correo;
    }

    public void setCorreo(String correo) {
        this.correo = normalizarCorreo(correo);
    }
}
