package es.biblioteca.catalogo.application;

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
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

@SpringBootTest
@Transactional
class LibroServiceTest {
    @Autowired
    private LibroService libroService;

    @Autowired
    private LibroRepository libroRepository;

    @Autowired
    private PrestamoRepository prestamoRepository;

    @Autowired
    private PrestatarioRepository prestatarioRepository;

    @Test
    void creaConsultaActualizaYEliminaLibroSinHistorial() {
        Libro creado = libroService.crear(libro("978-0 306-40615-7", "Inicial"));

        assertEquals("9780306406157", creado.getIsbn());
        assertEquals(creado.getId(), libroService.obtener(creado.getId()).getId());
        assertTrue(libroService.listar().stream()
                .anyMatch(libro -> libro.getId().equals(creado.getId())));

        Libro actualizado = libroService.actualizar(
                creado.getId(), libro("123456789X", "Actualizado"));
        assertEquals(creado.getId(), actualizado.getId());
        assertEquals("Actualizado", libroService.obtener(creado.getId()).getTitulo());
        assertEquals("123456789X", libroService.obtener(creado.getId()).getIsbn());

        libroService.eliminar(creado.getId());
        assertFalse(libroRepository.existsById(creado.getId()));
    }

    @Test
    void rechazaIsbnInvalidoSinGuardar() {
        assertThrows(ValidacionException.class,
                () -> libroService.crear(libro("isbn-invalido", "Título")));

        assertFalse(libroRepository.existsByIsbn("isbn-invalido"));
    }

    @Test
    void rechazaActualizarConIsbnInvalido() {
        Libro existente = libroService.crear(libro("123456789X", "Título original"));

        ValidacionException excepcion = assertThrows(ValidacionException.class,
                () -> libroService.actualizar(
                        existente.getId(), libro("isbn-invalido", "Título cambiado")));

        assertEquals("isbn", excepcion.getCampo());
    }

    @Test
    void aceptaIsbn10NormalizadoYRechazaCamposObligatoriosAusentes() {
        Libro creado = libroService.crear(libro("1 2345-6789X", "Título"));
        assertEquals("123456789X", creado.getIsbn());

        ValidacionException excepcion = assertThrows(ValidacionException.class,
                () -> libroService.crear(
                        new Libro("123456789X", "  ", "Autora de prueba", 2024, null)));

        assertEquals("titulo", excepcion.getCampo());
        assertEquals(1, libroRepository.findAll().stream()
                .filter(libro -> libro.getIsbn().equals("123456789X"))
                .count());
    }

    @Test
    void rechazaIsbnDuplicadoTrasNormalizarlo() {
        libroService.crear(libro("978-0-306-40615-7", "Primero"));

        assertThrows(ConflictoAplicacionException.class,
                () -> libroService.crear(libro("978 0306406157", "Duplicado")));

        assertEquals(1, libroRepository.findAll().stream()
                .filter(libro -> libro.getIsbn().equals("9780306406157"))
                .count());
    }

    @Test
    void rechazaActualizarConIsbnNormalizadoDeOtroLibro() {
        Libro primero = libroService.crear(libro("9780306406157", "Primero"));
        Libro segundo = libroService.crear(libro("123456789X", "Segundo"));

        assertThrows(ConflictoAplicacionException.class,
                () -> libroService.actualizar(
                        segundo.getId(), libro("978-0 306-40615-7", "Cambio")));

        assertEquals("Segundo", libroService.obtener(segundo.getId()).getTitulo());
        assertEquals("123456789X", libroService.obtener(segundo.getId()).getIsbn());
        assertEquals(primero.getId(), libroService.obtener(primero.getId()).getId());
    }

    @Test
    void rechazaConsultaActualizacionYEliminacionDeLibroInexistente() {
        Long idInexistente = Long.MAX_VALUE;

        assertThrows(RecursoNoEncontradoException.class,
                () -> libroService.obtener(idInexistente));
        assertThrows(RecursoNoEncontradoException.class,
                () -> libroService.actualizar(idInexistente, libro("123456789X", "Título")));
        assertThrows(RecursoNoEncontradoException.class,
                () -> libroService.eliminar(idInexistente));
    }

    @Test
    void rechazaEliminarLibroConPrestamoActivo() {
        Libro libro = guardarLibroConPrestamo("123456789X", false);

        assertThrows(ConflictoAplicacionException.class,
                () -> libroService.eliminar(libro.getId()));
        assertTrue(prestamoRepository.existsByLibro_Id(libro.getId()));
        assertTrue(libroRepository.existsById(libro.getId()));
    }

    @Test
    void rechazaEliminarLibroConPrestamoDevuelto() {
        Libro libro = guardarLibroConPrestamo("123456789X", true);

        assertThrows(ConflictoAplicacionException.class,
                () -> libroService.eliminar(libro.getId()));
        assertTrue(prestamoRepository.existsByLibro_Id(libro.getId()));
        assertTrue(libroRepository.existsById(libro.getId()));
    }

    private Libro guardarLibroConPrestamo(String isbn, boolean devuelto) {
        Libro libro = libroRepository.saveAndFlush(libro(isbn, "Con historial"));
        Prestatario prestatario = prestatarioRepository.saveAndFlush(
                new Prestatario("Persona de prueba", "persona" + isbn + "@ejemplo.com"));
        Prestamo prestamo = new Prestamo(libro, prestatario);
        prestamoRepository.saveAndFlush(prestamo);
        if (devuelto) {
            prestamo.registrarDevolucion();
            prestamoRepository.saveAndFlush(prestamo);
        }
        return libro;
    }

    private Libro libro(String isbn, String titulo) {
        return new Libro(isbn, titulo, "Autora de prueba", 2024, null);
    }
}
