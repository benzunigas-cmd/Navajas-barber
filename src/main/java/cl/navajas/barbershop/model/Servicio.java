package cl.navajas.barbershop.model;

import java.time.LocalDateTime;

/**
 * Clase base con lo que comparten todos los servicios.
 * Es abstracta: no existe un "servicio genérico", siempre es de un tipo.
 */
public abstract class Servicio implements CobroCalculable {

    private final String codigo;            // final: no se puede editar
    private Cliente cliente;
    rivate final LocalDateTime fechaHora;
    private String estado;
    private byte[] imagen;                  // foto de referencia del servicio

    private static final int TAMANO_MAXIMO_IMAGEN = 2 * 1024 * 1024;   // 2 MB

    // Para un servicio NUEVO: fecha actual y estado Registrado
    public Servicio(String codigo, Cliente cliente) {
        this(codigo, cliente, LocalDateTime.now(), EstadoServicio.REGISTRADO);
    }

    // Para reconstruir un servicio leído desde la base de datos
   public Servicio(String codigo, Cliente cliente, LocalDateTime fechaHora, String estado) {
        if (codigo == null || !codigo.matches("^SRV-\\d{3}$")) {
            throw new IllegalArgumentException("El código debe tener el formato SRV-### (ej: SRV-001).");
        }
        if (fechaHora == null || estado == null) {
            throw new IllegalArgumentException("La fecha y el estado son obligatorios.");
        }
        if (!EstadoServicio.esValido(estado)) {
            throw new IllegalArgumentException("El estado indicado no es válido.");
        }
        
        this.codigo = codigo;
        this.fechaHora = fechaHora;
        this.estado = estado;
        setCliente(cliente);
    }

    // Única forma de cambiar el estado: avanzar al siguiente
   public void avanzarEstado() {
        estado = EstadoServicio.siguiente(estado);
    }

    // Permite que la tabla de JavaFX lea el monto (columna "monto")
    public int getMonto() {
        return calcularMonto();
    }

    public byte[] getImagen() {
        return imagen;
    }

    public void setImagen(byte[] imagen) {
        if (imagen == null || imagen.length == 0) {
            throw new IllegalArgumentException("Debe seleccionar una imagen para el servicio.");
        }
        if (imagen.length > TAMANO_MAXIMO_IMAGEN) {
            throw new IllegalArgumentException("La imagen no puede pesar más de 2 MB.");
        }
        this.imagen = imagen;
    }

    // Cada subclase las completa (se usan al mostrar el listado)
    public abstract String getTipoServicio();

    public abstract String getDescripcion();

    public String getCodigo() {
        return codigo;
    }

    public Cliente getCliente() {
        return cliente;
    }

    public void setCliente(Cliente cliente) {
        if (cliente == null) {
            throw new IllegalArgumentException("Debe indicar un cliente.");
        }
        this.cliente = cliente;
    }

    public LocalDateTime getFechaHora() {
        return fechaHora;
    }

    public EstadoServicio getEstado() {
        return estado;
    }
}
