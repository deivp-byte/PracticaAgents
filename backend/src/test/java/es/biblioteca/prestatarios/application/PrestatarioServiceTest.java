package es.biblioteca.prestatarios.application;

import es.biblioteca.catalogo.domain.Libro;
import es.biblioteca.catalogo.persistence.LibroRepository;
import es.biblioteca.prestamos.domain.Prestamo;
import es.biblioteca.prestamos.persistence.PrestamoRepository;
import es.biblioteca.prestatarios.domain.Prestatario;
import es.biblioteca.prestatarios.persistence.PrestatarioRepository;
import es.biblioteca.shared.application.ConflictoAplicacionException;
import es.biblioteca.shared.application.RecursoNoEncontradoException;
import es.biblioteca.shared.application.ValidacionException;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

@SpringBootTest
@Transactional
class PrestatarioServiceTest {
    @Autowired
    private PrestatarioService prestatarioService;

    @Autowired
    private PrestatarioRepository prestatarioRepository;

    @Autowired
    private PrestamoRepository prestamoRepository;

    @Autowired
    private LibroRepository libroRepository;

    @Test
    void creaConsultaActualizaListaYEliminaPrestatarioSinHistorial() {
        Prestatario creado = prestatarioService.crear(
                new Prestatario("Persona inicial", "  PERSONA@Ejemplo.com "));

        assertNotNull(creado.getId());
        assertEquals("persona@ejemplo.com", creado.getCorreo());
        assertEquals(creado.getId(), prestatarioService.obtener(creado.getId()).getId());
        assertTrue(prestatarioService.listar().stream()
                .anyMatch(prestatario -> prestatario.getId().equals(creado.getId())));

        Prestatario actualizado = prestatarioService.actualizar(
                creado.getId(), new Prestatario(
                        "Persona actualizada", "actualizada@ejemplo.com"));
        assertEquals(creado.getId(), actualizado.getId());
        assertEquals("Persona actualizada",
                prestatarioService.obtener(creado.getId()).getNombreCompleto());
        assertEquals("actualizada@ejemplo.com",
                prestatarioService.obtener(creado.getId()).getCorreo());

        prestatarioService.eliminar(creado.getId());
        assertFalse(prestatarioRepository.existsById(creado.getId()));
    }

    @Test
    void rechazaCamposObligatoriosAusentesEnCreacionYActualizacion() {
        ValidacionException nombreAusente = assertThrows(ValidacionException.class,
                () -> prestatarioService.crear(
                        new Prestatario(null, "persona@ejemplo.com")));
        assertEquals("nombreCompleto", nombreAusente.getCampo());

        ValidacionException correoAusente = assertThrows(ValidacionException.class,
                () -> prestatarioService.crear(new Prestatario("Persona", null)));
        assertEquals("correo", correoAusente.getCampo());
        assertThrows(ValidacionException.class,
                () -> prestatarioService.crear(new Prestatario(" ", "persona@ejemplo.com")));

        Prestatario existente = prestatarioService.crear(
                new Prestatario("Persona original", "original@ejemplo.com"));
        assertThrows(ValidacionException.class,
                () -> prestatarioService.actualizar(
                        existente.getId(), new Prestatario(" ", "nuevo@ejemplo.com")));
        assertEquals("Persona original",
                prestatarioService.obtener(existente.getId()).getNombreCompleto());
    }

    @Test
    void rechazaCorreoConFormatoInvalidoSinGuardar() {
        ValidacionException excepcion = assertThrows(ValidacionException.class,
                () -> prestatarioService.crear(new Prestatario("Persona", "correo-invalido")));

        assertEquals("correo", excepcion.getCampo());
        assertFalse(prestatarioRepository.existsByCorreo("correo-invalido"));

        Prestatario existente = prestatarioService.crear(
                new Prestatario("Persona original", "original@ejemplo.com"));
        assertThrows(ValidacionException.class,
                () -> prestatarioService.actualizar(
                        existente.getId(), new Prestatario("Cambio no guardado", "correo-invalido")));
        assertEquals("Persona original",
                prestatarioService.obtener(existente.getId()).getNombreCompleto());
        assertEquals("original@ejemplo.com",
                prestatarioService.obtener(existente.getId()).getCorreo());
    }

    @Test
    void rechazaCorreoDuplicadoTrasNormalizarEnCreacionYActualizacion() {
        Prestatario primero = prestatarioService.crear(
                new Prestatario("Primera persona", "persona@ejemplo.com"));
        Prestatario segundo = prestatarioService.crear(
                new Prestatario("Segunda persona", "segunda@ejemplo.com"));

        assertThrows(ConflictoAplicacionException.class,
                () -> prestatarioService.crear(
                        new Prestatario("Duplicada", "  PERSONA@Ejemplo.com ")));
        assertThrows(ConflictoAplicacionException.class,
                () -> prestatarioService.actualizar(
                        segundo.getId(),
                        new Prestatario("Cambio no guardado", " PERSONA@EJEMPLO.COM ")));

        assertEquals("Primera persona",
                prestatarioService.obtener(primero.getId()).getNombreCompleto());
        assertEquals("Segunda persona",
                prestatarioService.obtener(segundo.getId()).getNombreCompleto());
        assertEquals("segunda@ejemplo.com",
                prestatarioService.obtener(segundo.getId()).getCorreo());
    }

    @Test
    void rechazaConsultarActualizarYEliminarIdentificadorInexistente() {
        Long idInexistente = Long.MAX_VALUE;

        assertThrows(RecursoNoEncontradoException.class,
                () -> prestatarioService.obtener(idInexistente));
        assertThrows(RecursoNoEncontradoException.class,
                () -> prestatarioService.actualizar(
                        idInexistente, new Prestatario("Persona", "persona@ejemplo.com")));
        assertThrows(RecursoNoEncontradoException.class,
                () -> prestatarioService.eliminar(idInexistente));
    }

    @Test
    void protegeEliminacionConHistorialActivoYDevuelto() {
        rechazaEliminacionConHistorial(false, "activo@ejemplo.com", "123456789X");
        rechazaEliminacionConHistorial(true, "devuelto@ejemplo.com", "1234567890");
    }

    private void rechazaEliminacionConHistorial(boolean devuelto, String correo, String isbn) {
        Libro libro = libroRepository.saveAndFlush(
                new Libro(isbn, "Título de prueba", "Autora de prueba", 2024, null));
        Prestatario prestatario = prestatarioService.crear(
                new Prestatario("Persona con historial", correo));
        Prestamo prestamo = new Prestamo(libro, prestatario);
        if (devuelto) {
            prestamo.registrarDevolucion();
        }
        prestamoRepository.saveAndFlush(prestamo);

        assertThrows(ConflictoAplicacionException.class,
                () -> prestatarioService.eliminar(prestatario.getId()));
        assertTrue(prestatarioRepository.existsById(prestatario.getId()));
        assertTrue(prestamoRepository.existsByPrestatario_Id(prestatario.getId()));
    }
}
