package cl.navajas.barbershop.repository;

import cl.navajas.barbershop.dao.ClienteDAO;
import cl.navajas.barbershop.dao.ServicioDAO;
import cl.navajas.barbershop.model.Cliente;
import cl.navajas.barbershop.model.EstadoServicio;
import cl.navajas.barbershop.model.Servicio;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

/**
 * Centraliza las operaciones y las reglas de la caja.
 * Es lo único que usan los controladores. Solo conoce las INTERFACES DAO.
 */
public class ServicioRepository {

    private final ServicioDAO servicioDAO;
    private final ClienteDAO clienteDAO;
    private final List<Servicio> servicios = new ArrayList<>();

    public ServicioRepository(ServicioDAO servicioDAO, ClienteDAO clienteDAO) {
        this.servicioDAO = servicioDAO;
        this.clienteDAO = clienteDAO;
    }

    public void cargar() {
        List<Servicio> leidos = servicioDAO.listarTodos();
        servicios.clear();
        servicios.addAll(leidos);
    }

    public List<Cliente> listarClientes() {
        return clienteDAO.listarTodos();
    }

    public void registrar(Servicio servicio) {
        if (buscarPorCodigo(servicio.getCodigo()) != null) {
            throw new IllegalArgumentException("El código " + servicio.getCodigo() + " ya existe. Usa otro.");
        }
        validarImagen(servicio);
        validarRutRepetido(servicio.getCliente());
        servicioDAO.insertar(servicio);
        servicios.add(servicio);
    }

    public void actualizar(Servicio servicio) {
        Servicio actual = obtenerModificable(servicio.getCodigo());
        validarImagen(servicio);
        validarRutRepetido(servicio.getCliente());
        servicioDAO.actualizar(servicio);
        servicios.set(servicios.indexOf(actual), servicio);
    }

    public void eliminar(String codigo) {
        obtenerModificable(codigo);
        servicioDAO.eliminar(codigo);

        Iterator<Servicio> iterador = servicios.iterator();
        while (iterador.hasNext()) {
            if (iterador.next().getCodigo().equals(codigo)) {
                iterador.remove();
            }
        }
    }

    public void avanzarEstado(String codigo) {
        Servicio servicio = obtenerModificable(codigo);
        String nuevo = EstadoServicio.siguiente(servicio.getEstado());
        servicioDAO.actualizarEstado(codigo, nuevo);   // primero la base de datos
        servicio.avanzarEstado();                      // y luego el objeto en memoria
    }

    public Servicio buscarPorCodigo(String codigo) {
        for (Servicio servicio : servicios) {
            if (servicio.getCodigo().equals(codigo)) {
                return servicio;
            }
        }
        return null;
    }

    // Filtra por texto (código, nombre o RUT), por tipo y opcionalmente solo hoy
    public List<Servicio> filtrar(String texto, String tipo, boolean soloHoy) {
        String buscado = texto.trim().toLowerCase();
        List<Servicio> resultado = new ArrayList<>();

        for (Servicio s : servicios) {
            boolean coincideTexto = s.getCodigo().toLowerCase().contains(buscado)
                    || s.getCliente().getNombre().toLowerCase().contains(buscado)
                    || s.getCliente().getRut().toLowerCase().contains(buscado);
            boolean coincideTipo = tipo.equals("Todos") || s.getTipoServicio().equals(tipo);
            boolean coincideFecha = !soloHoy || s.getFechaHora().toLocalDate().equals(LocalDate.now());

            if (coincideTexto && coincideTipo && coincideFecha) {
                resultado.add(s);
            }
        }
        return resultado;
    }

    public int contar() {
        return servicios.size();
    }

    // SOBRECARGA 1: suma de todos los servicios registrados.
    // Cada objeto calcula su monto a su manera (polimorfismo).
    public int calcularTotal() {
        int total = 0;
        for (Servicio servicio : servicios) {
            total += servicio.calcularMonto();
        }
        return total;
    }

    // SOBRECARGA 2: suma de un día; cobrados (caja) o pendientes de cobro
    public int calcularTotal(LocalDate fecha, boolean cobrados) {
        int total = 0;
        for (Servicio servicio : servicios) {
            boolean estaCobrado = EstadoServicio.COBRADO.equals(servicio.getEstado());
            if (servicio.getFechaHora().toLocalDate().equals(fecha) && estaCobrado == cobrados) {
                total += servicio.calcularMonto();
            }
        }
        return total;
    }

    // Propone el código que sigue al más alto
    public String sugerirCodigo() {
        int mayor = 0;
        for (Servicio servicio : servicios) {
            int numero = Integer.parseInt(servicio.getCodigo().substring(4));
            if (numero > mayor) {
                mayor = numero;
            }
        }
        if (mayor >= 999) {
            return "";
        }
        return String.format("SRV-%03d", mayor + 1);
    }

    // Regla: un servicio Cobrado ya no se edita, elimina ni avanza
    private Servicio obtenerModificable(String codigo) {
        Servicio servicio = buscarPorCodigo(codigo);
        if (servicio == null) {
            throw new IllegalArgumentException("No existe el servicio " + codigo + ".");
        }
        if (EstadoServicio.COBRADO.equals(servicio.getEstado())) {
            throw new IllegalStateException("El servicio " + codigo + " ya está cobrado y no se puede modificar.");
        }
        return servicio;
    }

    private void validarImagen(Servicio servicio) {
        if (servicio.getImagen() == null) {
            throw new IllegalArgumentException("Debe seleccionar una imagen para el servicio.");
        }
    }

    private void validarRutRepetido(Cliente cliente) {
        if (cliente.getIdCliente() > 0) {
            return;
        }
        for (Cliente existente : clienteDAO.listarTodos()) {
            if (existente.getRut().equalsIgnoreCase(cliente.getRut())) {
                throw new IllegalArgumentException("Ya hay un cliente con el RUT " + cliente.getRut()
                        + ". Selecciónalo en la lista de clientes.");
            }
        }
    }
}
