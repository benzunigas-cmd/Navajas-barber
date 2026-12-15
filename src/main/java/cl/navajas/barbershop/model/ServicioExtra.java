package cl.navajas.barbershop.model;

import java.time.LocalDateTime;

/**
 * Consumo en el local: café o bebida (de 1 a 10 unidades).
 */
public class ServicioExtra extends Servicio {

    public enum ConceptoExtra { Cafe, Bebida }

    private ConceptoExtra conceptoExtra;
    private int cantidad;

    // Servicio nuevo
    public ServicioExtra(String codigo, Cliente cliente,
                         ConceptoExtra conceptoExtra, int cantidad) {
        super(codigo, cliente);
        setConceptoExtra(conceptoExtra);
        setCantidad(cantidad);
    }

    // Servicio leído desde la base de datos
    public ServicioExtra(String codigo, Cliente cliente, LocalDateTime fechaHora, EstadoServicio estado,
                         ConceptoExtra conceptoExtra, int cantidad) {
        super(codigo, cliente, fechaHora, estado);
        setConceptoExtra(conceptoExtra);
        setCantidad(cantidad);
    }

    @Override
    public int calcularMonto() {
        switch (conceptoExtra) {
            case Cafe:
                return 1500 * cantidad;
            case Bebida:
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

    public ConceptoExtra getConceptoExtra() {
        return conceptoExtra;
    }

    public void setConceptoExtra(ConceptoExtra conceptoExtra) {
        if (conceptoExtra == null) {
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
