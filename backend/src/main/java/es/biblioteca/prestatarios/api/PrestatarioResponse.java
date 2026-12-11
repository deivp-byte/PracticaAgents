package es.biblioteca.prestatarios.api;

import es.biblioteca.prestatarios.domain.Prestatario;

public record PrestatarioResponse(Long id, String nombreCompleto, String correo) {
    public static PrestatarioResponse from(Prestatario prestatario) {
        return new PrestatarioResponse(
                prestatario.getId(), prestatario.getNombreCompleto(), prestatario.getCorreo());
    }
}
