package cl.navajas.barbershop.model;

import java.time.LocalDateTime;

/**
 * Barba, cejas o visos, sin corte. Cada uno tiene un precio fijo.
 */
public class ServicioDetalle extends Servicio {

    public enum TipoDetalle { Barba, Cejas, Visos }

    private TipoDetalle tipoDetalle;

    // Servicio nuevo
    public ServicioDetalle(String codigo, Cliente cliente,
                           TipoDetalle tipoDetalle) {
        super(codigo, cliente);
        setTipoDetalle(tipoDetalle);
    }

    // Servicio leído desde la base de datos
    public ServicioDetalle(String codigo, Cliente cliente, LocalDateTime fechaHora, EstadoServicio estado,
                           TipoDetalle tipoDetalle) {
        super(codigo, cliente, fechaHora, estado);
        setTipoDetalle(tipoDetalle);
    }

    @Override
    public int calcularMonto() {
        switch (tipoDetalle) {
            case Barba:
                return 5000;
            case Cejas:
                return 3000;
            case Visos:
                return 28000;
            default:
                throw new IllegalStateException("Tipo de detalle sin precio.");
        }
    }

    @Override
    public String getTipoServicio() {
        return "Detalle";
    }

    @Override
    public String getDescripcion() {
        return tipoDetalle.name();
    }

    public TipoDetalle getTipoDetalle() {
        return tipoDetalle;
    }

    public void setTipoDetalle(TipoDetalle tipoDetalle) {
        if (tipoDetalle == null) {
            throw new IllegalArgumentException("Debe seleccionar el tipo de detalle.");
        }
        this.tipoDetalle = tipoDetalle;
    }
}
