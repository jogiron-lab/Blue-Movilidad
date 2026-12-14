package cl.duoc.bluemovilidad.model;

/**
 * Excepción específica de dominio lanzada cuando los datos de un bus
 * o un viaje no cumplen con las reglas de validación del terminal.
 */
public class ValidacionException extends Exception {

    public ValidacionException(String message) {
        super(message);
    }
}

