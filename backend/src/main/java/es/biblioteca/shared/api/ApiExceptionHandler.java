package es.biblioteca.shared.api;

import es.biblioteca.shared.application.ConflictoAplicacionException;
import es.biblioteca.shared.application.RecursoNoEncontradoException;
import es.biblioteca.shared.application.ValidacionException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.http.converter.HttpMessageNotReadableException;

import java.util.Map;

@RestControllerAdvice
public class ApiExceptionHandler {
    @ExceptionHandler(ValidacionException.class)
    public ResponseEntity<Map<String, String>> manejarValidacion(ValidacionException excepcion) {
        return respuesta(HttpStatus.BAD_REQUEST, excepcion.getMessage(), excepcion.getCampo());
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<Map<String, String>> manejarArgumentoInvalido(
            MethodArgumentNotValidException excepcion) {
        FieldError error = excepcion.getBindingResult().getFieldErrors().stream()
                .min((primero, segundo) -> primero.getField().compareTo(segundo.getField()))
                .orElse(null);
        return respuesta(HttpStatus.BAD_REQUEST,
                error == null ? "La solicitud no es válida" : error.getDefaultMessage(),
                error == null ? null : error.getField());
    }

    @ExceptionHandler({HttpMessageNotReadableException.class, MethodArgumentTypeMismatchException.class})
    public ResponseEntity<Map<String, String>> manejarSolicitudMalformada(Exception excepcion) {
        String campo = excepcion instanceof MethodArgumentTypeMismatchException mismatch
                ? mismatch.getName() : null;
        return respuesta(HttpStatus.BAD_REQUEST, "La solicitud no es válida", campo);
    }

    @ExceptionHandler(RecursoNoEncontradoException.class)
    public ResponseEntity<Map<String, String>> manejarNoEncontrado(
            RecursoNoEncontradoException excepcion) {
        return respuesta(HttpStatus.NOT_FOUND, excepcion.getMessage(), null);
    }

    @ExceptionHandler(ConflictoAplicacionException.class)
    public ResponseEntity<Map<String, String>> manejarConflicto(
            ConflictoAplicacionException excepcion) {
        return respuesta(HttpStatus.CONFLICT, excepcion.getMessage(), null);
    }

    private ResponseEntity<Map<String, String>> respuesta(
            HttpStatus estado, String mensaje, String campo) {
        Map<String, String> cuerpo = campo == null
                ? Map.of("message", mensaje)
                : Map.of("message", mensaje, "field", campo);
        return ResponseEntity.status(estado).body(cuerpo);
    }
}
