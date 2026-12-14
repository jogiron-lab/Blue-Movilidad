package cl.duoc.bluemovilidad.dao;

/**
 * Excepción específica de la capa de acceso a datos que encapsula errores SQL o de conexión.
 */
public class PersistenciaException extends Exception {

    public PersistenciaException(String message) {
        super(message);
    }

    public PersistenciaException(String message, Throwable cause) {
        super(message, cause);
    }
}

