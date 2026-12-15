package cl.navajas.barbershop.model;

/**
 * Estados de un servicio. El orden en que están escritos es el orden del flujo.
 */
public enum EstadoServicio {
    Registrado,
    En_Atencion,
    Listo_Cobro,
    Cobrado;

    // Devuelve el estado que sigue. No se pueden saltar ni devolver estados.
    public EstadoServicio siguiente()  {
        switch (this) {
            case Registrado:
                return En_Atencion;
            case En_Atencion:
                return Listo_Cobro;
            case Listo_Cobro:
                return Cobrado;
            default:
                throw new IllegalStateException("El servicio ya está cobrado.");
        }
    }
}
