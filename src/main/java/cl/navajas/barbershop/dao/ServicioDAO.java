package cl.navajas.barbershop.dao;

import cl.navajas.barbershop.model.EstadoServicio;
import cl.navajas.barbershop.model.Servicio;
import java.util.List;

/**
 * Contrato de acceso a los datos de los servicios.
 */
public interface ServicioDAO {

    List<Servicio> listarTodos();

    void insertar(Servicio servicio);

    void actualizar(Servicio servicio);

    void actualizarEstado(String codigo, EstadoServicio estado);

    void eliminar(String codigo);
}
