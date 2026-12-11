package es.biblioteca.api;

import es.biblioteca.catalogo.domain.Libro;
import es.biblioteca.catalogo.persistence.LibroRepository;
import es.biblioteca.prestamos.application.PrestamoService;
import es.biblioteca.prestamos.persistence.PrestamoRepository;
import es.biblioteca.prestatarios.domain.Prestatario;
import es.biblioteca.prestatarios.persistence.PrestatarioRepository;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.MOCK)
class PrestamoApiPersistenceTest {
    @Autowired
    private WebApplicationContext applicationContext;

    @Autowired
    private LibroRepository libroRepository;

    @Autowired
    private PrestatarioRepository prestatarioRepository;

    @Autowired
    private PrestamoRepository prestamoRepository;

    @Autowired
    private PrestamoService prestamoService;

    private MockMvc mockMvc;
    private Long libroId;
    private Long prestatarioId;
    private Long prestamoId;

    @BeforeEach
    void preparar() {
        mockMvc = MockMvcBuilders.webAppContextSetup(applicationContext).build();
        Libro libro = libroRepository.saveAndFlush(
                new Libro("987654321X", "Título inicial", "Autora", 2024, null));
        Prestatario prestatario = prestatarioRepository.saveAndFlush(
                new Prestatario("Nombre inicial", "api@ejemplo.test"));
        libroId = libro.getId();
        prestatarioId = prestatario.getId();
        prestamoId = prestamoService.crear(libroId, prestatarioId).getId();

        libro.setTitulo("Título actual");
        prestatario.setNombreCompleto("Nombre actual");
        libroRepository.saveAndFlush(libro);
        prestatarioRepository.saveAndFlush(prestatario);
    }

    @AfterEach
    void limpiar() {
        if (prestamoId != null) {
            prestamoRepository.deleteById(prestamoId);
        }
        if (libroId != null) {
            libroRepository.deleteById(libroId);
        }
        if (prestatarioId != null) {
            prestatarioRepository.deleteById(prestatarioId);
        }
    }

    @Test
    void devuelveReferenciasActualesConOpenSessionInViewDesactivado() throws Exception {
        mockMvc.perform(get("/api/prestamos/{id}", prestamoId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.libro.titulo").value("Título actual"))
                .andExpect(jsonPath("$.prestatario.nombreCompleto").value("Nombre actual"));
    }

    @Test
    void persisteLaDevolucionYConservaElPrestamoEnConsultasPosteriores() throws Exception {
        mockMvc.perform(post("/api/prestamos/{id}/devolucion", prestamoId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.fechaDevolucion").exists());

        mockMvc.perform(get("/api/prestamos/{id}", prestamoId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.fechaDevolucion").exists())
                .andExpect(jsonPath("$.libro.id").value(libroId))
                .andExpect(jsonPath("$.prestatario.id").value(prestatarioId));
    }
}
