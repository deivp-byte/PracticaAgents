package es.biblioteca.prestatarios.api;

import es.biblioteca.prestatarios.application.PrestatarioService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/prestatarios")
public class PrestatarioController {
    private final PrestatarioService prestatarioService;

    public PrestatarioController(PrestatarioService prestatarioService) {
        this.prestatarioService = prestatarioService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public PrestatarioResponse crear(@Valid @RequestBody PrestatarioRequest request) {
        return PrestatarioResponse.from(prestatarioService.crear(request.toDomain()));
    }

    @GetMapping
    public List<PrestatarioResponse> listar() {
        return prestatarioService.listar().stream().map(PrestatarioResponse::from).toList();
    }

    @GetMapping("/{id}")
    public PrestatarioResponse obtener(@PathVariable Long id) {
        return PrestatarioResponse.from(prestatarioService.obtener(id));
    }

    @PutMapping("/{id}")
    public PrestatarioResponse actualizar(
            @PathVariable Long id, @Valid @RequestBody PrestatarioRequest request) {
        return PrestatarioResponse.from(prestatarioService.actualizar(id, request.toDomain()));
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void eliminar(@PathVariable Long id) {
        prestatarioService.eliminar(id);
    }
}
