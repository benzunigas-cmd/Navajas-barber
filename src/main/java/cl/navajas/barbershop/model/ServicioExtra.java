package cl.navajas.barbershop.model;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;

/**
 * Consumo en el local: café o bebida (de 1 a 10 unidades).
 */
public class ServicioExtra extends Servicio {

    public static final String CAFE = "Cafe";
    public static final String BEBIDA = "Bebida";

    // Lista cerrada de conceptos
    public static final List<String> CONCEPTOS = Arrays.asList(CAFE, BEBIDA);

    private String conceptoExtra;
    private int cantidad;

    // Servicio nuevo
    public ServicioExtra(String codigo, Cliente cliente,
                         String conceptoExtra, int cantidad) {
        super(codigo, cliente);
        setConceptoExtra(conceptoExtra);
        setCantidad(cantidad);
    }

    // Servicio leído desde la base de datos
    public ServicioExtra(String codigo, Cliente cliente, LocalDateTime fechaHora, String estado,
                         String conceptoExtra, int cantidad) {
        super(codigo, cliente, fechaHora, estado);
        setConceptoExtra(conceptoExtra);
        setCantidad(cantidad);
    }

    @Override
    public int calcularMonto() {
        switch (conceptoExtra) {
            case CAFE:
                return 1500 * cantidad;
            case BEBIDA:
                return 2000 * cantidad;
            default:
                throw new IllegalStateException("Concepto sin precio.");
        }
    }

    @Override
    public String getTipoServicio() {
        return "Extra";
    }

    @Override
    public String getDescripcion() {
        return conceptoExtra + " x " + cantidad;
    }

    public String getConceptoExtra() {
        return conceptoExtra;
    }

    public void setConceptoExtra(String conceptoExtra) {
        if (conceptoExtra == null || !CONCEPTOS.contains(conceptoExtra)) {
            throw new IllegalArgumentException("Debe seleccionar café o bebida.");
        }
        this.conceptoExtra = conceptoExtra;
    }

    public int getCantidad() {
        return cantidad;
    }

    public void setCantidad(int cantidad) {
        if (cantidad < 1 || cantidad > 10) {
            throw new IllegalArgumentException("La cantidad debe estar entre 1 y 10.");
        }
        this.cantidad = cantidad;
    }
}
