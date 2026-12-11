package es.biblioteca.prestamos.application;

import es.biblioteca.catalogo.domain.Libro;
import es.biblioteca.catalogo.persistence.LibroRepository;
import es.biblioteca.prestamos.domain.Prestamo;
import es.biblioteca.prestamos.persistence.PrestamoRepository;
import es.biblioteca.prestatarios.domain.Prestatario;
import es.biblioteca.prestatarios.persistence.PrestatarioRepository;
import es.biblioteca.shared.application.ConflictoAplicacionException;
import es.biblioteca.shared.application.RecursoNoEncontradoException;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

@SpringBootTest
@Transactional
class PrestamoServiceTest {
    @Autowired
    private PrestamoService prestamoService;

    @Autowired
    private PrestamoRepository prestamoRepository;

    @Autowired
    private LibroRepository libroRepository;

    @Autowired
    private PrestatarioRepository prestatarioRepository;

    @Test
    void creaConReferenciasExistentesYGeneraFechaCalendario() {
        Libro libro = guardarLibro("123456789X");
        Prestatario prestatario = guardarPrestatario("uno");

        Prestamo creado = prestamoService.crear(libro.getId(), prestatario.getId());

        assertEquals(LocalDate.now(), creado.getFechaPrestamo());
        assertNull(creado.getFechaDevolucion());
        assertEquals(libro.getId(), creado.getLibro().getId());
        assertEquals(prestatario.getId(), creado.getPrestatario().getId());
        assertEquals(creado.getId(), prestamoService.obtener(creado.getId()).getId());
        assertTrue(prestamoService.listar().stream()
                .anyMatch(prestamo -> prestamo.getId().equals(creado.getId())));
    }

    @Test
    void rechazaReferenciasInexistentesSinCrearPrestamo() {
        Libro libro = guardarLibro("123456789X");
        Prestatario prestatario = guardarPrestatario("uno");
        long cantidadInicial = prestamoRepository.count();

        assertThrows(RecursoNoEncontradoException.class,
                () -> prestamoService.crear(Long.MAX_VALUE, prestatario.getId()));
        assertThrows(RecursoNoEncontradoException.class,
                () -> prestamoService.crear(libro.getId(), Long.MAX_VALUE));
        assertEquals(cantidadInicial, prestamoRepository.count());
    }

    @Test
    void rechazaSegundoPrestamoActivoParaElLibro() {
        Libro libro = guardarLibro("123456789X");
        Prestatario primero = guardarPrestatario("uno");
        Prestatario segundo = guardarPrestatario("dos");
        prestamoService.crear(libro.getId(), primero.getId());

        assertThrows(ConflictoAplicacionException.class,
                () -> prestamoService.crear(libro.getId(), segundo.getId()));
        assertEquals(1, prestamoRepository.findAll().stream()
                .filter(prestamo -> prestamo.getLibro().getId().equals(libro.getId()))
                .count());
    }

    @Test
    void devuelveConFechaYConservaReferenciasVivasEnHistorial() {
        Libro libro = guardarLibro("123456789X");
        Prestatario prestatario = guardarPrestatario("uno");
        Prestamo creado = prestamoService.crear(libro.getId(), prestatario.getId());

        Prestamo devuelto = prestamoService.devolver(creado.getId());
        assertEquals(LocalDate.now(), devuelto.getFechaDevolucion());
        assertEquals(creado.getFechaPrestamo(), devuelto.getFechaPrestamo());

        libro.setTitulo("Título actualizado");
        prestatario.setNombreCompleto("Nombre actualizado");
        libroRepository.saveAndFlush(libro);
        prestatarioRepository.saveAndFlush(prestatario);

        Prestamo historial = prestamoService.obtener(creado.getId());
        assertEquals("Título actualizado", historial.getLibro().getTitulo());
        assertEquals("Nombre actualizado", historial.getPrestatario().getNombreCompleto());
        assertTrue(prestamoService.listar().stream()
                .anyMatch(prestamo -> prestamo.getId().equals(creado.getId())
                        && prestamo.getFechaDevolucion() != null));
    }

    @Test
    void rechazaDevolucionRepetidaSinCambiarLaFechaOriginal() {
        Prestamo creado = crearPrestamo();
        Prestamo devuelto = prestamoService.devolver(creado.getId());
        LocalDate fechaOriginal = devuelto.getFechaDevolucion();

        assertThrows(ConflictoAplicacionException.class,
                () -> prestamoService.devolver(creado.getId()));

        assertEquals(fechaOriginal,
                prestamoService.obtener(creado.getId()).getFechaDevolucion());
        assertEquals(1, prestamoRepository.findAll().stream()
                .filter(prestamo -> prestamo.getId().equals(creado.getId()))
                .count());
    }

    @Test
    void rechazaConsultarYDevolverPrestamoInexistente() {
        assertThrows(RecursoNoEncontradoException.class,
                () -> prestamoService.obtener(Long.MAX_VALUE));
        assertThrows(RecursoNoEncontradoException.class,
                () -> prestamoService.devolver(Long.MAX_VALUE));
    }

    private Prestamo crearPrestamo() {
        Libro libro = guardarLibro("123456789X");
        Prestatario prestatario = guardarPrestatario("uno");
        return prestamoService.crear(libro.getId(), prestatario.getId());
    }

    private Libro guardarLibro(String isbn) {
        return libroRepository.saveAndFlush(
                new Libro(isbn, "Título", "Autora", 2024, null));
    }

    private Prestatario guardarPrestatario(String sufijo) {
        return prestatarioRepository.saveAndFlush(
                new Prestatario("Persona " + sufijo, sufijo + "@ejemplo.com"));
    }
}
