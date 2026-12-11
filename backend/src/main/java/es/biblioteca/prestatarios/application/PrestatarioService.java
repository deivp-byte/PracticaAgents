package es.biblioteca.prestatarios.application;

import es.biblioteca.prestamos.persistence.PrestamoRepository;
import es.biblioteca.prestatarios.domain.Prestatario;
import es.biblioteca.prestatarios.persistence.PrestatarioRepository;
import es.biblioteca.shared.application.ConflictoAplicacionException;
import es.biblioteca.shared.application.RecursoNoEncontradoException;
import es.biblioteca.shared.application.ValidacionException;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validator;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Comparator;
import java.util.List;

@Service
@Transactional
public class PrestatarioService {
    private final PrestatarioRepository prestatarioRepository;
    private final PrestamoRepository prestamoRepository;
    private final Validator validator;

    public PrestatarioService(
            PrestatarioRepository prestatarioRepository,
            PrestamoRepository prestamoRepository,
            Validator validator) {
        this.prestatarioRepository = prestatarioRepository;
        this.prestamoRepository = prestamoRepository;
        this.validator = validator;
    }

    public Prestatario crear(Prestatario prestatario) {
        validar(prestatario);
        if (prestatarioRepository.existsByCorreo(prestatario.getCorreo())) {
            throw conflictoCorreo();
        }
        return guardar(prestatario);
    }

    @Transactional(readOnly = true)
    public Prestatario obtener(Long id) {
        return buscar(id);
    }

    @Transactional(readOnly = true)
    public List<Prestatario> listar() {
        return prestatarioRepository.findAll();
    }

    public Prestatario actualizar(Long id, Prestatario cambios) {
        Prestatario existente = buscar(id);
        validar(cambios);
        if (prestatarioRepository.existsByCorreoAndIdNot(cambios.getCorreo(), id)) {
            throw conflictoCorreo();
        }

        existente.setNombreCompleto(cambios.getNombreCompleto());
        existente.setCorreo(cambios.getCorreo());
        return guardar(existente);
    }

    public void eliminar(Long id) {
        Prestatario prestatario = buscar(id);
        if (prestamoRepository.existsByPrestatario_Id(id)) {
            throw conflictoHistorial();
        }
        try {
            prestatarioRepository.delete(prestatario);
            prestatarioRepository.flush();
        } catch (DataIntegrityViolationException excepcion) {
            throw conflictoHistorial();
        }
    }

    private Prestatario buscar(Long id) {
        return prestatarioRepository.findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException(
                        "No existe el prestatario solicitado"));
    }

    private void validar(Prestatario prestatario) {
        if (prestatario == null) {
            throw new ValidacionException("prestatario", "Los datos del prestatario son obligatorios");
        }
        prestatario.setCorreo(prestatario.getCorreo());
        validator.validate(prestatario).stream()
                .min(Comparator.comparing(violacion -> violacion.getPropertyPath().toString()))
                .ifPresent(this::lanzarValidacion);
    }

    private void lanzarValidacion(ConstraintViolation<Prestatario> violacion) {
        throw new ValidacionException(
                violacion.getPropertyPath().toString(),
                violacion.getMessage());
    }

    private Prestatario guardar(Prestatario prestatario) {
        try {
            return prestatarioRepository.saveAndFlush(prestatario);
        } catch (DataIntegrityViolationException excepcion) {
            throw conflictoCorreo();
        }
    }

    private ConflictoAplicacionException conflictoCorreo() {
        return new ConflictoAplicacionException("Ya existe un prestatario con ese correo");
    }

    private ConflictoAplicacionException conflictoHistorial() {
        return new ConflictoAplicacionException(
                "No se puede eliminar un prestatario con historial de préstamos");
    }
}
