package es.biblioteca.prestamos.api;

import es.biblioteca.prestamos.application.PrestamoService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/prestamos")
public class PrestamoController {
    private final PrestamoService prestamoService;

    public PrestamoController(PrestamoService prestamoService) {
        this.prestamoService = prestamoService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public PrestamoResponse crear(@Valid @RequestBody PrestamoRequest request) {
        return PrestamoResponse.from(
                prestamoService.crear(request.libroId(), request.prestatarioId()));
    }

    @GetMapping
    public List<PrestamoResponse> listar() {
        return prestamoService.listar().stream().map(PrestamoResponse::from).toList();
    }

    @GetMapping("/{id}")
    public PrestamoResponse obtener(@PathVariable Long id) {
        return PrestamoResponse.from(prestamoService.obtener(id));
    }

    @PostMapping("/{id}/devolucion")
    public PrestamoResponse devolver(@PathVariable Long id) {
        return PrestamoResponse.from(prestamoService.devolver(id));
    }
}
