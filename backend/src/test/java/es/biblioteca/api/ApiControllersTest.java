package es.biblioteca.api;

import es.biblioteca.catalogo.api.LibroController;
import es.biblioteca.catalogo.application.LibroService;
import es.biblioteca.catalogo.domain.Libro;
import es.biblioteca.prestamos.api.PrestamoController;
import es.biblioteca.prestamos.application.PrestamoService;
import es.biblioteca.prestamos.domain.Prestamo;
import es.biblioteca.prestatarios.api.PrestatarioController;
import es.biblioteca.prestatarios.application.PrestatarioService;
import es.biblioteca.prestatarios.domain.Prestatario;
import es.biblioteca.shared.api.ApiExceptionHandler;
import es.biblioteca.shared.application.ConflictoAplicacionException;
import es.biblioteca.shared.application.RecursoNoEncontradoException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class ApiControllersTest {
    private final LibroService libroService = mock(LibroService.class);
    private final PrestatarioService prestatarioService = mock(PrestatarioService.class);
    private final PrestamoService prestamoService = mock(PrestamoService.class);
    private MockMvc mvc;

    @BeforeEach
    void configurarControladores() {
        mvc = MockMvcBuilders.standaloneSetup(
                        new LibroController(libroService),
                        new PrestatarioController(prestatarioService),
                        new PrestamoController(prestamoService))
                .setControllerAdvice(new ApiExceptionHandler())
                .build();
    }

    @Test
    void mapeaValidacionA400ConCampo() throws Exception {
        mvc.perform(post("/api/libros")
                        .contentType("application/json")
                        .content("""
                                {"isbn":"","titulo":"Título","autor":"Autora",
                                 "anioPublicacion":2024}
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("El ISBN es obligatorio"))
                .andExpect(jsonPath("$.field").value("isbn"));
    }

    @Test
    void recortaCorreoAntesDeValidarYProcesarLaSolicitud() throws Exception {
        when(prestatarioService.crear(any(Prestatario.class)))
                .thenAnswer(invocacion -> invocacion.getArgument(0));

        mvc.perform(post("/api/prestatarios")
                        .contentType("application/json")
                        .content("""
                                {"nombreCompleto":"Persona de prueba",
                                 "correo":"  PERSONA@EJEMPLO.COM  "}
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.correo").value("persona@ejemplo.com"));
    }

    @Test
    void mapeaRecursoInexistenteA404ConJsonHomogeneo() throws Exception {
        when(prestatarioService.obtener(42L))
                .thenThrow(new RecursoNoEncontradoException("No existe el prestatario solicitado"));

        mvc.perform(get("/api/prestatarios/42"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message").value("No existe el prestatario solicitado"))
                .andExpect(jsonPath("$.field").doesNotExist());
    }

    @Test
    void mapeaConflictoA409YExponeValoresRelacionadosEnPrestamo() throws Exception {
        when(prestamoService.obtener(7L)).thenReturn(prestamoConReferencias());
        when(prestamoService.devolver(7L))
                .thenThrow(new ConflictoAplicacionException("El préstamo ya ha sido devuelto"));

        mvc.perform(get("/api/prestamos/7"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.libro.titulo").value("Título vigente"))
                .andExpect(jsonPath("$.prestatario.nombreCompleto").value("Nombre vigente"));
        mvc.perform(post("/api/prestamos/7/devolucion"))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.message").value("El préstamo ya ha sido devuelto"))
                .andExpect(jsonPath("$.field").doesNotExist());
    }

    private Prestamo prestamoConReferencias() {
        return new Prestamo(
                new Libro("123456789X", "Título vigente", "Autora", 2024, null),
                new Prestatario("Nombre vigente", "actual@ejemplo.com"));
    }
}
