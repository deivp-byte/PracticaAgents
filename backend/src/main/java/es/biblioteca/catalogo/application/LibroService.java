package es.biblioteca.catalogo.application;

import es.biblioteca.catalogo.domain.Libro;
import es.biblioteca.catalogo.persistence.LibroRepository;
import es.biblioteca.prestamos.persistence.PrestamoRepository;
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
public class LibroService {
    private final LibroRepository libroRepository;
    private final PrestamoRepository prestamoRepository;
    private final Validator validator;

    public LibroService(
            LibroRepository libroRepository,
            PrestamoRepository prestamoRepository,
            Validator validator) {
        this.libroRepository = libroRepository;
        this.prestamoRepository = prestamoRepository;
        this.validator = validator;
    }

    public Libro crear(Libro libro) {
        validar(libro);
        if (libroRepository.existsByIsbn(libro.getIsbn())) {
            throw conflictoIsbn();
        }
        return guardar(libro);
    }

    @Transactional(readOnly = true)
    public Libro obtener(Long id) {
        return buscar(id);
    }

    @Transactional(readOnly = true)
    public List<Libro> listar() {
        return libroRepository.findAll();
    }

    public Libro actualizar(Long id, Libro cambios) {
        Libro existente = buscar(id);
        validar(cambios);
        if (libroRepository.existsByIsbnAndIdNot(cambios.getIsbn(), id)) {
            throw conflictoIsbn();
        }

        existente.setIsbn(cambios.getIsbn());
        existente.setTitulo(cambios.getTitulo());
        existente.setAutor(cambios.getAutor());
        existente.setAnioPublicacion(cambios.getAnioPublicacion());
        existente.setEditorial(cambios.getEditorial());
        return guardar(existente);
    }

    public void eliminar(Long id) {
        Libro libro = buscar(id);
        if (prestamoRepository.existsByLibro_Id(id)) {
            throw new ConflictoAplicacionException(
                    "No se puede eliminar un libro con historial de préstamos");
        }
        try {
            libroRepository.delete(libro);
            libroRepository.flush();
        } catch (DataIntegrityViolationException excepcion) {
            throw new ConflictoAplicacionException(
                    "No se puede eliminar un libro con historial de préstamos");
        }
    }

    private Libro buscar(Long id) {
        return libroRepository.findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException("No existe el libro solicitado"));
    }

    private void validar(Libro libro) {
        if (libro == null) {
            throw new ValidacionException("libro", "Los datos del libro son obligatorios");
        }
        libro.setIsbn(Libro.normalizarIsbn(libro.getIsbn()));
        validator.validate(libro).stream()
                .min(Comparator.comparing(violacion -> violacion.getPropertyPath().toString()))
                .ifPresent(this::lanzarValidacion);
    }

    private void lanzarValidacion(ConstraintViolation<Libro> violacion) {
        throw new ValidacionException(
                violacion.getPropertyPath().toString(),
                violacion.getMessage());
    }

    private Libro guardar(Libro libro) {
        try {
            return libroRepository.saveAndFlush(libro);
        } catch (DataIntegrityViolationException excepcion) {
            throw conflictoIsbn();
        }
    }

    private ConflictoAplicacionException conflictoIsbn() {
        return new ConflictoAplicacionException("Ya existe un libro con ese ISBN");
    }
}
