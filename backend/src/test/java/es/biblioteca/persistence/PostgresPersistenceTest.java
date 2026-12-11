package es.biblioteca.persistence;

import es.biblioteca.catalogo.domain.Libro;
import es.biblioteca.prestatarios.domain.Prestatario;
import es.biblioteca.prestamos.domain.Prestamo;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.persistence.PersistenceException;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

@SpringBootTest
@Transactional
class PostgresPersistenceTest {
    @PersistenceContext
    private EntityManager entityManager;

    @Test
    void rechazaIsbnDuplicadoTrasNormalizarlo() {
        entityManager.persist(new Libro("978-0 306-40615-7", "Título", "Autor", 2024, null));
        entityManager.flush();

        assertThrows(PersistenceException.class, () ->
                entityManager.persist(new Libro("9780306406157", "Otro título", "Otra autora", 2025, null)));
    }

    @Test
    void rechazaCorreoDuplicadoTrasNormalizarlo() {
        entityManager.persist(new Prestatario("Persona Uno", "persona@ejemplo.com"));
        entityManager.flush();

        assertThrows(PersistenceException.class, () ->
                entityManager.persist(new Prestatario("Persona Dos", "  PERSONA@Ejemplo.com ")));
    }

    @Test
    void rechazaUnSegundoPrestamoActivoParaElMismoLibro() {
        Libro libro = new Libro("123456789X", "Título", "Autor", 2024, null);
        Prestatario primero = new Prestatario("Persona Uno", "uno@ejemplo.com");
        Prestatario segundo = new Prestatario("Persona Dos", "dos@ejemplo.com");
        entityManager.persist(libro);
        entityManager.persist(primero);
        entityManager.persist(segundo);
        entityManager.flush();

        entityManager.persist(new Prestamo(libro, primero));
        entityManager.flush();
        assertThrows(PersistenceException.class, () ->
                entityManager.persist(new Prestamo(libro, segundo)));
    }

    @Test
    void permiteUnNuevoPrestamoTrasDevolverElAnterior() {
        Libro libro = new Libro("123456789X", "Título", "Autor", 2024, null);
        Prestatario primero = new Prestatario("Persona Uno", "uno@ejemplo.com");
        Prestatario segundo = new Prestatario("Persona Dos", "dos@ejemplo.com");
        entityManager.persist(libro);
        entityManager.persist(primero);
        entityManager.persist(segundo);
        entityManager.flush();

        Prestamo anterior = new Prestamo(libro, primero);
        entityManager.persist(anterior);
        entityManager.flush();
        anterior.registrarDevolucion();
        entityManager.flush();
        entityManager.persist(new Prestamo(libro, segundo));
        entityManager.flush();

        assertEquals(2L, entityManager
                .createQuery("select count(p) from Prestamo p where p.libro.id = :libroId", Long.class)
                .setParameter("libroId", libro.getId())
                .getSingleResult());
    }

    @Test
    void protegeLibroConHistorialMedianteClaveForanea() {
        Libro libro = new Libro("123456789X", "Título", "Autor", 2024, null);
        Prestatario prestatario = new Prestatario("Persona", "persona@ejemplo.com");
        entityManager.persist(libro);
        entityManager.persist(prestatario);
        entityManager.flush();
        entityManager.persist(new Prestamo(libro, prestatario));
        entityManager.flush();
        Long libroId = libro.getId();

        entityManager.clear();
        entityManager.remove(entityManager.find(Libro.class, libroId));

        assertThrows(PersistenceException.class, entityManager::flush);
    }

    @Test
    void protegePrestatarioConHistorialMedianteClaveForanea() {
        Libro libro = new Libro("123456789X", "Título", "Autor", 2024, null);
        Prestatario prestatario = new Prestatario("Persona", "persona@ejemplo.com");
        entityManager.persist(libro);
        entityManager.persist(prestatario);
        entityManager.flush();
        entityManager.persist(new Prestamo(libro, prestatario));
        entityManager.flush();
        Long prestatarioId = prestatario.getId();

        entityManager.clear();
        entityManager.remove(entityManager.find(Prestatario.class, prestatarioId));

        assertThrows(PersistenceException.class, entityManager::flush);
    }
}
