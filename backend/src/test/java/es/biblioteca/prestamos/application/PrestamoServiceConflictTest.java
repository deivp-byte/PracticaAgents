package es.biblioteca.prestamos.application;

import es.biblioteca.catalogo.domain.Libro;
import es.biblioteca.catalogo.persistence.LibroRepository;
import es.biblioteca.prestamos.domain.Prestamo;
import es.biblioteca.prestamos.persistence.PrestamoRepository;
import es.biblioteca.prestatarios.domain.Prestatario;
import es.biblioteca.prestatarios.persistence.PrestatarioRepository;
import es.biblioteca.shared.application.ConflictoAplicacionException;
import org.hibernate.exception.ConstraintViolationException;
import org.junit.jupiter.api.Test;
import org.springframework.dao.DataIntegrityViolationException;

import java.sql.SQLException;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class PrestamoServiceConflictTest {
    @Test
    void traduceLaViolacionConcurrenteDelIndiceUnicoAConflictoDeAplicacion() {
        PrestamoRepository prestamoRepository = mock(PrestamoRepository.class);
        LibroRepository libroRepository = mock(LibroRepository.class);
        PrestatarioRepository prestatarioRepository = mock(PrestatarioRepository.class);
        when(libroRepository.findById(1L))
                .thenReturn(Optional.of(new Libro("123456789X", "Título", "Autora", 2024, null)));
        when(prestatarioRepository.findById(2L))
                .thenReturn(Optional.of(new Prestatario("Persona", "persona@ejemplo.com")));
        when(prestamoRepository.existsByLibro_IdAndFechaDevolucionIsNull(1L))
                .thenReturn(false);
        ConstraintViolationException constraintViolation = new ConstraintViolationException(
                "índice de préstamos activos",
                new SQLException("duplicate key"),
                "uq_prestamo_libro_activo");
        when(prestamoRepository.saveAndFlush(any(Prestamo.class)))
                .thenThrow(new DataIntegrityViolationException(
                        "Conflicto de persistencia", constraintViolation));
        PrestamoService service = new PrestamoService(
                prestamoRepository, libroRepository, prestatarioRepository);

        assertThrows(ConflictoAplicacionException.class, () -> service.crear(1L, 2L));
    }
}
