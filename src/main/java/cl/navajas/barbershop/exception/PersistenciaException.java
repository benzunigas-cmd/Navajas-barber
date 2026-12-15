package cl.navajas.barbershop.exception;

/**
 * Error al leer o escribir en la base de datos.
 * Envuelve la SQLException para que el controlador no dependa de JDBC.
 */
public class PersistenciaException extends RuntimeException {

    public PersistenciaException(String mensaje) {
        super(mensaje);
    }

    public PersistenciaException(String mensaje, Throwable causa) {
        super(mensaje, causa);
    }
}
