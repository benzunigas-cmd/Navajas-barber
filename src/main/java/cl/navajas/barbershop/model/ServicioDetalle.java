package cl.navajas.barbershop.model;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;

/**
 * Barba, cejas o visos, sin corte. Cada uno tiene un precio fijo.
 */
public class ServicioDetalle extends Servicio {

    public static final String BARBA = "Barba";
    public static final String CEJAS = "Cejas";
    public static final String VISOS = "Visos";

    // Lista cerrada de tipos de detalle
    public static final List<String> TIPOS = Arrays.asList(BARBA, CEJAS, VISOS);

    private String tipoDetalle;

    // Servicio nuevo
    public ServicioDetalle(String codigo, Cliente cliente,
                           String tipoDetalle) {
        super(codigo, cliente);
        setTipoDetalle(tipoDetalle);
    }

    // Servicio leído desde la base de datos
    public ServicioDetalle(String codigo, Cliente cliente, LocalDateTime fechaHora, String estado,
                           String tipoDetalle) {
        super(codigo, cliente, fechaHora, estado);
        setTipoDetalle(tipoDetalle);
    }

    @Override
    public int calcularMonto() {
        switch (tipoDetalle) {
            case BARBA:
                return 5000;
            case CEJAS:
                return 3000;
            case VISOS:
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
        return tipoDetalle;
    }

    public String getTipoDetalle() {
        return tipoDetalle;
    }

    public void setTipoDetalle(String tipoDetalle) {
        if (tipoDetalle == null || !TIPOS.contains(tipoDetalle)) {
            throw new IllegalArgumentException("Debe seleccionar el tipo de detalle.");
        }
        this.tipoDetalle = tipoDetalle;
    }
}
