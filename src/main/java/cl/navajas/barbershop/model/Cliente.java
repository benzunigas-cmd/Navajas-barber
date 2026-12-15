package cl.navajas.barbershop.model;

/**
 * Persona que recibe la atención en la barbería.
 */
public class Cliente {

    private int idCliente;      // lo asigna la base de datos (0 = aún sin guardar)
    private String rut;
    private String nombre;
    private String telefono;

    public Cliente(int idCliente, String rut, String nombre, String telefono) {
        this.idCliente = idCliente;
        setRut(rut);
        setNombre(nombre);
        setTelefono(telefono);
    }

    // Revisa que un campo obligatorio no venga vacío
    private String validarTexto(String valor, String campo) {
        if (valor == null || valor.trim().isEmpty()) {
            throw new IllegalArgumentException("El campo " + campo + " es obligatorio.");
        }
        return valor.trim();
    }

    public int getIdCliente() {
        return idCliente;
    }

    public void setIdCliente(int idCliente) {
        this.idCliente = idCliente;
    }

    public String getRut() {
        return rut;
    }

    public void setRut(String rut) {
        String valor = validarTexto(rut, "RUT");
        if (!valor.matches("^\\d{7,8}-[\\dkK]$")) {
            throw new IllegalArgumentException("El RUT debe ir sin puntos y con guion (ej: 12345678-9).");
        }
        this.rut = valor.toUpperCase();
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        String valor = validarTexto(nombre, "nombre");
        if (valor.length() > 80) {
            throw new IllegalArgumentException("El nombre no puede superar los 80 caracteres.");
        }
        this.nombre = valor;
    }

    public String getTelefono() {
        return telefono;
    }

    public void setTelefono(String telefono) {
        String valor = validarTexto(telefono, "teléfono");
        if (!valor.matches("^\\d{9}$")) {
            throw new IllegalArgumentException("El teléfono debe tener 9 dígitos (ej: 912345678).");
        }
        this.telefono = valor;
    }

    @Override
    public String toString() {
        return nombre + " (" + rut + ")";
    }
}
