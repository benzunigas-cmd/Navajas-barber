package cl.navajas.barbershop.dao;

import cl.navajas.barbershop.model.Cliente;
import java.util.List;

/**
 * Contrato de acceso a los datos de los clientes.
 * Los clientes nuevos se guardan junto con su servicio (ver ServicioDAO).
 */
public interface ClienteDAO {

    List<Cliente> listarTodos();
}
