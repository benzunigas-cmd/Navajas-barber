package cl.navajas.barbershop.model;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;


public class ServicioCorte extends Servicio {

    public static final String CLASICO = "Clasico";
    public static final String FADE = "Fade";
    public static final String ESCOLAR = "Escolar";

    // Lista cerrada de estilos de corte
    public static final List<String> ESTILOS = Arrays.asList(CLASICO, FADE, ESCOLAR);

    // El valor (NINGUNO, BARBA, CEJAS) es lo que se guarda en la base de datos;
    // el texto que ve el usuario sale de textoAdicional()
    public static final String NINGUNO = "Ninguno";
    public static final String BARBA = "Barba";
    public static final String CEJAS = "Cejas";

    // Lista cerrada de adicionales
    public static final List<String> ADICIONALES = Arrays.asList(NINGUNO, BARBA, CEJAS);

    // Texto que se muestra al usuario para cada adicional
    public static String textoAdicional(String adicional) {
        if (adicional == null) {
            return "";
        }
        switch (adicional) {
            case NINGUNO:
                return "Solo corte";
            case BARBA:
                return "Corte + barba";
            case CEJAS:
                return "Corte + cejas";
            default:
                return adicional;
        }
    }

    // Precio que se suma al corte en un combo (más barato que pedirlo aparte)
    private static final int PRECIO_COMBO_BARBA = 4000;
    private static final int PRECIO_COMBO_CEJAS = 2000;

    private String estiloCorte;
    private String adicional;
    private boolean incluyeLavado;

    // Servicio nuevo
    public ServicioCorte(String codigo, Cliente cliente,
                         String estiloCorte, boolean incluyeLavado, String adicional) {
        super(codigo, cliente);
        setEstiloCorte(estiloCorte);
        setAdicional(adicional);
        this.incluyeLavado = incluyeLavado;
    }

    // Servicio leído desde la base de datos
    public ServicioCorte(String codigo, Cliente cliente, LocalDateTime fechaHora, String estado,
                         String estiloCorte, boolean incluyeLavado, String adicional) {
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
            case CLASICO:
                return 10000;
            case FADE:
                return 12000;
            case ESCOLAR:
                return 8000;
            default:
                throw new IllegalStateException("Estilo de corte sin precio.");
        }
    }

    private int precioDelAdicional() {
        switch (adicional) {
            case BARBA:
                return PRECIO_COMBO_BARBA;
            case CEJAS:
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
        String combo = adicional.equals(NINGUNO) ? "" : " + " + adicional;
        return estiloCorte + combo + ", " + lavado;
    }

    public String getEstiloCorte() {
        return estiloCorte;
    }

    public void setEstiloCorte(String estiloCorte) {
        if (estiloCorte == null || !ESTILOS.contains(estiloCorte)) {
            throw new IllegalArgumentException("Debe seleccionar un estilo de corte.");
        }
        this.estiloCorte = estiloCorte;
    }

    public String getAdicional() {
        return adicional;
    }

    public void setAdicional(String adicional) {
        if (adicional == null || !ADICIONALES.contains(adicional)) {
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
