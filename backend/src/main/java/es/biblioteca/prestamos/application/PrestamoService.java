package es.biblioteca.prestamos.application;

import es.biblioteca.catalogo.persistence.LibroRepository;
import es.biblioteca.prestamos.domain.Prestamo;
import es.biblioteca.prestamos.persistence.PrestamoRepository;
import es.biblioteca.prestatarios.persistence.PrestatarioRepository;
import es.biblioteca.shared.application.ConflictoAplicacionException;
import es.biblioteca.shared.application.RecursoNoEncontradoException;
import org.hibernate.exception.ConstraintViolationException;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
public class PrestamoService {
    private static final String INDICE_PRESTAMO_ACTIVO = "uq_prestamo_libro_activo";

    private final PrestamoRepository prestamoRepository;
    private final LibroRepository libroRepository;
    private final PrestatarioRepository prestatarioRepository;

    public PrestamoService(
            PrestamoRepository prestamoRepository,
            LibroRepository libroRepository,
            PrestatarioRepository prestatarioRepository) {
        this.prestamoRepository = prestamoRepository;
        this.libroRepository = libroRepository;
        this.prestatarioRepository = prestatarioRepository;
    }

    public Prestamo crear(Long libroId, Long prestatarioId) {
        var libro = libroRepository.findById(libroId)
                .orElseThrow(() -> new RecursoNoEncontradoException(
                        "No existe el libro solicitado"));
        var prestatario = prestatarioRepository.findById(prestatarioId)
                .orElseThrow(() -> new RecursoNoEncontradoException(
                        "No existe el prestatario solicitado"));

        if (prestamoRepository.existsByLibro_IdAndFechaDevolucionIsNull(libroId)) {
            throw conflictoPrestamoActivo();
        }

        try {
            return prestamoRepository.saveAndFlush(new Prestamo(libro, prestatario));
        } catch (DataIntegrityViolationException excepcion) {
            if (esConflictoPrestamoActivo(excepcion)) {
                throw conflictoPrestamoActivo();
            }
            throw excepcion;
        }
    }

    @Transactional(readOnly = true)
    public Prestamo obtener(Long id) {
        return buscar(id);
    }

    @Transactional(readOnly = true)
    public List<Prestamo> listar() {
        return prestamoRepository.findAll();
    }

    public Prestamo devolver(Long id) {
        Prestamo prestamo = buscar(id);
        if (prestamo.getFechaDevolucion() != null) {
            throw new ConflictoAplicacionException(
                    "El préstamo ya ha sido devuelto");
        }
        prestamo.registrarDevolucion();
        return prestamoRepository.saveAndFlush(prestamo);
    }

    private Prestamo buscar(Long id) {
        return prestamoRepository.findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException(
                        "No existe el préstamo solicitado"));
    }

    private boolean esConflictoPrestamoActivo(DataIntegrityViolationException excepcion) {
        Throwable causa = excepcion;
        while (causa != null) {
            if (causa instanceof ConstraintViolationException violacion
                    && INDICE_PRESTAMO_ACTIVO.equals(violacion.getConstraintName())) {
                return true;
            }
            causa = causa.getCause();
        }
        return false;
    }

    private ConflictoAplicacionException conflictoPrestamoActivo() {
        return new ConflictoAplicacionException(
                "El libro ya tiene un préstamo activo");
    }
}
