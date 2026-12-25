package taller2pavanzada.dominio;

import java.io.Serial;

/**
 * Indica que un dato ingresado por el usuario o una operación no cumple las reglas del negocio.
 * El mensaje está pensado para mostrarse directamente en la interfaz.
 */
public class ValidacionException extends RuntimeException {

    @Serial
    private static final long serialVersionUID = 1L;

    public ValidacionException(String mensaje) {
        super(mensaje);
    }
}
