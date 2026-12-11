package es.biblioteca.shared.application;

public class ConflictoAplicacionException extends RuntimeException {
    public ConflictoAplicacionException(String mensaje) {
        super(mensaje);
    }
}
