package es.biblioteca.prestamos.domain;

import es.biblioteca.catalogo.domain.Libro;
import es.biblioteca.prestatarios.domain.Prestatario;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

class PersistenciaModelTest {
    @Test
    void normalizaIsbnEliminandoEspaciosYGuiones() {
        Libro libro = new Libro("978-0 306-40615-7", "Título", "Autor", 2024, null);

        assertEquals("9780306406157", libro.getIsbn());
    }

    @Test
    void normalizaCorreoRecortandoYSinDistinguirMayusculas() {
        Prestatario prestatario = new Prestatario("Nombre completo", "  Persona@Ejemplo.COM ");

        assertEquals("persona@ejemplo.com", prestatario.getCorreo());
    }

    @Test
    void asignaFechasDeCalendarioAlPrestarYDevolver() {
        Prestamo prestamo = new Prestamo(
                new Libro("123456789X", "Título", "Autor", 2024, null),
                new Prestatario("Nombre completo", "persona@ejemplo.com"));
        LocalDate hoy = LocalDate.now();

        assertNull(prestamo.getFechaDevolucion());
        prestamo.asignarFechaPrestamo();
        assertEquals(hoy, prestamo.getFechaPrestamo());

        prestamo.registrarDevolucion();
        assertEquals(hoy, prestamo.getFechaDevolucion());
    }
}
