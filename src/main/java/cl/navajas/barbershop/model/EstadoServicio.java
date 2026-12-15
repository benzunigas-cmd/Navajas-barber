package cl.navajas.barbershop.model;

import java.util.Arrays;
import java.util.List;

/**
 * Estados de un servicio. El orden de la lista TODOS es el orden del flujo.
 */
public class EstadoServicio {

    public static final String REGISTRADO = "Registrado";
    public static final String EN_ATENCION = "En_Atencion";
    public static final String LISTO_COBRO = "Listo_Cobro";
    public static final String COBRADO = "Cobrado";

    // Lista cerrada de estados válidos, en el orden del flujo
    public static final List<String> TODOS = Arrays.asList(REGISTRADO, EN_ATENCION, LISTO_COBRO, COBRADO);

    // Revisa que el texto sea uno de los estados permitidos
    public static boolean esValido(String estado) {
        return estado != null && TODOS.contains(estado);
    }

    // Devuelve el estado que sigue. No se pueden saltar ni devolver estados.
    public static String siguiente(String estado) {
        switch (estado) {
            case REGISTRADO:
                return EN_ATENCION;
            case EN_ATENCION:
                return LISTO_COBRO;
            case LISTO_COBRO:
                return COBRADO;
            default:
                throw new IllegalStateException("El servicio ya está cobrado.");
        }
    }
}
