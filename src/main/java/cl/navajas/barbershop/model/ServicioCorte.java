package cl.navajas.barbershop.model;

import java.time.LocalDateTime;

/**
 * Corte de pelo, solo o en combo con barba o cejas.
 * El lavado es solo informativo: no cambia el precio.
 */
public class ServicioCorte extends Servicio {

    public enum EstiloCorte { Clasico, Fade, Escolar }

    // toString() es lo que ve el usuario; name() es lo que se guarda en la base de datos
    public enum  Adicional {
        Ninguno("Solo corte"),
        Barba("Corte + barba"),
        Cejas("Corte + cejas");

        private final String texto;

        Adicional(String texto) {
            this.texto = texto;
        }

        @Override
        public String toString() {
            return texto;
        }
    }

    // Precio que se suma al corte en un combo (más barato que pedirlo aparte)
    private static final int PRECIO_COMBO_BARBA = 4000;
    private static final int PRECIO_COMBO_CEJAS = 2000;

    private EstiloCorte estiloCorte;
    private Adicional adicional;
    private boolean incluyeLavado;

    // Servicio nuevo
    public ServicioCorte(String codigo, Cliente cliente,
                         EstiloCorte estiloCorte, boolean incluyeLavado, Adicional adicional) {
        super(codigo, cliente);
        setEstiloCorte(estiloCorte);
        setAdicional(adicional);
        this.incluyeLavado = incluyeLavado;
    }

    // Servicio leído desde la base de datos
    public ServicioCorte(String codigo, Cliente cliente, LocalDateTime fechaHora, EstadoServicio estado,
                         EstiloCorte estiloCorte, boolean incluyeLavado, Adicional adicional) {
        super(codigo, cliente, fechaHora, estado);
        setEstiloCorte(estiloCorte);
        setAdicional(adicional);
        this.incluyeLavado = incluyeLavado;
    }

    @Override
    public int calcularMonto() {
        return precioDelCorte() + precioDelAdicional();
    }

    private int precioDelCorte() {
        switch (estiloCorte) {
            case Clasico:
                return 10000;
            case Fade:
                return 12000;
            case Escolar:
                return 8000;
            default:
                throw new IllegalStateException("Estilo de corte sin precio.");
        }
    }

    private int precioDelAdicional() {
        switch (adicional) {
            case Barba:
                return PRECIO_COMBO_BARBA;
            case Cejas:
                return PRECIO_COMBO_CEJAS;
            default:
                return 0;
        }
    }

    @Override
    public String getTipoServicio() {
        return "Corte";
    }

    @Override
    public String getDescripcion() {
        String lavado = incluyeLavado ? "con lavado" : "sin lavado";
        String combo = adicional == Adicional.Ninguno ? "" : " + " + adicional.name();
        return estiloCorte + combo + ", " + lavado;
    }

    public EstiloCorte getEstiloCorte() {
        return estiloCorte;
    }

    public void setEstiloCorte(EstiloCorte estiloCorte) {
        if (estiloCorte == null) {
            throw new IllegalArgumentException("Debe seleccionar un estilo de corte.");
        }
        this.estiloCorte = estiloCorte;
    }

    public Adicional getAdicional() {
        return adicional;
    }

    public void setAdicional(Adicional adicional) {
        if (adicional == null) {
            throw new IllegalArgumentException("Indique si es solo corte o un combo.");
        }
        this.adicional = adicional;
    }

    public boolean isIncluyeLavado() {
        return incluyeLavado;
    }

    public void setIncluyeLavado(boolean incluyeLavado) {
        this.incluyeLavado = incluyeLavado;
    }
}
