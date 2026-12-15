package cl.navajas.barbershop.dao;

import cl.navajas.barbershop.exception.PersistenciaException;
import cl.navajas.barbershop.model.Cliente;
import cl.navajas.barbershop.model.EstadoServicio;
import cl.navajas.barbershop.model.Servicio;
import cl.navajas.barbershop.model.ServicioCorte;
import cl.navajas.barbershop.model.ServicioDetalle;
import cl.navajas.barbershop.model.ServicioExtra;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Implementación con SQLite. Todas las sentencias usan PreparedStatement.
 * Cada servicio ocupa dos tablas: "servicios" y la tabla de su tipo.
 */
public class ServicioDAOSQLite implements ServicioDAO {

    @Override
    public List<Servicio> listarTodos() {
        String sql = "SELECT s.codigo, s.tipo, s.fecha_hora, s.estado, s.imagen, "
                + "c.id_cliente, c.rut, c.nombre, c.telefono, "
                + "co.estilo_corte, co.incluye_lavado, co.adicional, "
                + "d.tipo_detalle, "
                + "e.concepto_extra, e.cantidad "
                + "FROM servicios s "
                + "JOIN clientes c ON c.id_cliente = s.id_cliente "
                + "LEFT JOIN servicio_corte co ON co.codigo = s.codigo "
                + "LEFT JOIN servicio_detalle d ON d.codigo = s.codigo "
                + "LEFT JOIN servicio_extra e ON e.codigo = s.codigo "
                + "ORDER BY s.fecha_hora, s.codigo";
        List<Servicio> servicios = new ArrayList<>();

        try (Connection conexion = ConexionBD.obtener();
             PreparedStatement ps = conexion.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                servicios.add(crearServicio(rs));
            }
        } catch (SQLException e) {
            throw new PersistenciaException("No se pudieron leer los servicios.", e);
        }
        return servicios;
    }

    // Convierte una fila de la consulta en el objeto del tipo que corresponde
    private Servicio crearServicio(ResultSet rs) throws SQLException {
        Cliente cliente = new Cliente(rs.getInt("id_cliente"), rs.getString("rut"),
                rs.getString("nombre"), rs.getString("telefono"));
        String codigo = rs.getString("codigo");
        LocalDateTime fechaHora = LocalDateTime.parse(rs.getString("fecha_hora"));
        EstadoServicio estado = EstadoServicio.valueOf(rs.getString("estado"));

        Servicio servicio;
        switch (rs.getString("tipo")) {
            case "Corte":
                servicio = new ServicioCorte(codigo, cliente, fechaHora, estado,
                        ServicioCorte.EstiloCorte.valueOf(rs.getString("estilo_corte")),
                        rs.getBoolean("incluye_lavado"),
                        ServicioCorte.Adicional.valueOf(rs.getString("adicional")));
                break;
            case "Detalle":
                servicio = new ServicioDetalle(codigo, cliente, fechaHora, estado,
                        ServicioDetalle.TipoDetalle.valueOf(rs.getString("tipo_detalle")));
                break;
            case "Extra":
                servicio = new ServicioExtra(codigo, cliente, fechaHora, estado,
                        ServicioExtra.ConceptoExtra.valueOf(rs.getString("concepto_extra")),
                        rs.getInt("cantidad"));
                break;
            default:
                throw new PersistenciaException("Tipo de servicio desconocido en el código " + codigo);
        }
        servicio.setImagen(rs.getBytes("imagen"));
        return servicio;
    }

    @Override
    public void insertar(Servicio servicio) {
        String sql = "INSERT INTO servicios (codigo, id_cliente, tipo, fecha_hora, estado, imagen) "
                + "VALUES (?, ?, ?, ?, ?, ?)";
        Connection conexion = null;
        try {
            conexion = ConexionBD.obtener();
            conexion.setAutoCommit(false);   // transacción: se guarda todo o nada

            int idCliente = guardarClienteSiEsNuevo(conexion, servicio.getCliente());

            try (PreparedStatement ps = conexion.prepareStatement(sql)) {
                ps.setString(1, servicio.getCodigo());
                ps.setInt(2, idCliente);
                ps.setString(3, servicio.getTipoServicio());
                ps.setString(4, servicio.getFechaHora().toString());
                ps.setString(5, servicio.getEstado().name());
                ps.setBytes(6, servicio.getImagen());
                verificarUnaFila(ps.executeUpdate());
            }
            insertarDetalle(conexion, servicio);

            conexion.commit();
            servicio.getCliente().setIdCliente(idCliente);
        } catch (SQLException e) {
            deshacer(conexion);
            if (esRestriccion(e)) {
                throw new PersistenciaException("Ya existe un servicio con ese código o un cliente con ese RUT.", e);
            }
            throw new PersistenciaException("No se pudo guardar el servicio.", e);
        } catch (PersistenciaException e) {
            deshacer(conexion);
            throw e;
        } finally {
            ConexionBD.cerrar(conexion);
        }
    }

    @Override
    public void actualizar(Servicio servicio) {
        // El código no está en el SET: nunca se modifica
        String sql = "UPDATE servicios SET id_cliente = ?, imagen = ? WHERE codigo = ?";
        Connection conexion = null;
        try {
            conexion = ConexionBD.obtener();
            conexion.setAutoCommit(false);

            int idCliente = guardarClienteSiEsNuevo(conexion, servicio.getCliente());

            try (PreparedStatement ps = conexion.prepareStatement(sql)) {
                ps.setInt(1, idCliente);
                ps.setBytes(2, servicio.getImagen());
                ps.setString(3, servicio.getCodigo());
                verificarUnaFila(ps.executeUpdate());
            }
            actualizarDetalle(conexion, servicio);

            conexion.commit();
            servicio.getCliente().setIdCliente(idCliente);
        } catch (SQLException e) {
            deshacer(conexion);
            if (esRestriccion(e)) {
                throw new PersistenciaException("Ya existe un cliente con ese RUT.", e);
            }
            throw new PersistenciaException("No se pudo actualizar el servicio.", e);
        } catch (PersistenciaException e) {
            deshacer(conexion);
            throw e;
        } finally {
            ConexionBD.cerrar(conexion);
        }
    }

    @Override
    public void actualizarEstado(String codigo, EstadoServicio estado) {
        String sql = "UPDATE servicios SET estado = ? WHERE codigo = ?";
        try (Connection conexion = ConexionBD.obtener();
             PreparedStatement ps = conexion.prepareStatement(sql)) {
            ps.setString(1, estado.name());
            ps.setString(2, codigo);
            verificarUnaFila(ps.executeUpdate());
        } catch (SQLException e) {
            throw new PersistenciaException("No se pudo cambiar el estado.", e);
        }
    }

    @Override
    public void eliminar(String codigo) {
        // La tabla del tipo se borra sola por el ON DELETE CASCADE
        String sql = "DELETE FROM servicios WHERE codigo = ?";
        try (Connection conexion = ConexionBD.obtener();
             PreparedStatement ps = conexion.prepareStatement(sql)) {
            ps.setString(1, codigo);
            verificarUnaFila(ps.executeUpdate());
        } catch (SQLException e) {
            throw new PersistenciaException("No se pudo eliminar el servicio.", e);
        }
    }

    // Si el cliente ya existe devuelve su id; si es nuevo lo inserta
    private int guardarClienteSiEsNuevo(Connection conexion, Cliente cliente) throws SQLException {
        if (cliente.getIdCliente() > 0) {
            return cliente.getIdCliente();
        }
        String sql = "INSERT INTO clientes (rut, nombre, telefono) VALUES (?, ?, ?)";
        try (PreparedStatement ps = conexion.prepareStatement(sql)) {
            ps.setString(1, cliente.getRut());
            ps.setString(2, cliente.getNombre());
            ps.setString(3, cliente.getTelefono());
            verificarUnaFila(ps.executeUpdate());
        }
        // SQLite entrega el id recién generado en la misma conexión
        try (PreparedStatement ps = conexion.prepareStatement("SELECT last_insert_rowid()");
             ResultSet rs = ps.executeQuery()) {
            rs.next();
            return rs.getInt(1);
        }
    }

    private void insertarDetalle(Connection conexion, Servicio servicio) throws SQLException {
        if (servicio instanceof ServicioCorte) {
            ServicioCorte corte = (ServicioCorte) servicio;
            String sql = "INSERT INTO servicio_corte (codigo, estilo_corte, incluye_lavado, adicional) VALUES (?, ?, ?, ?)";
            try (PreparedStatement ps = conexion.prepareStatement(sql)) {
                ps.setString(1, corte.getCodigo());
                ps.setString(2, corte.getEstiloCorte().name());
                ps.setBoolean(3, corte.isIncluyeLavado());
                ps.setString(4, corte.getAdicional().name());
                verificarUnaFila(ps.executeUpdate());
            }
        } else if (servicio instanceof ServicioDetalle) {
            ServicioDetalle detalle = (ServicioDetalle) servicio;
            String sql = "INSERT INTO servicio_detalle (codigo, tipo_detalle) VALUES (?, ?)";
            try (PreparedStatement ps = conexion.prepareStatement(sql)) {
                ps.setString(1, detalle.getCodigo());
                ps.setString(2, detalle.getTipoDetalle().name());
                verificarUnaFila(ps.executeUpdate());
            }
        } else if (servicio instanceof ServicioExtra) {
            ServicioExtra extra = (ServicioExtra) servicio;
            String sql = "INSERT INTO servicio_extra (codigo, concepto_extra, cantidad) VALUES (?, ?, ?)";
            try (PreparedStatement ps = conexion.prepareStatement(sql)) {
                ps.setString(1, extra.getCodigo());
                ps.setString(2, extra.getConceptoExtra().name());
                ps.setInt(3, extra.getCantidad());
                verificarUnaFila(ps.executeUpdate());
            }
        }
    }

    private void actualizarDetalle(Connection conexion, Servicio servicio) throws SQLException {
        if (servicio instanceof ServicioCorte) {
            ServicioCorte corte = (ServicioCorte) servicio;
            String sql = "UPDATE servicio_corte SET estilo_corte = ?, incluye_lavado = ?, adicional = ? WHERE codigo = ?";
            try (PreparedStatement ps = conexion.prepareStatement(sql)) {
                ps.setString(1, corte.getEstiloCorte().name());
                ps.setBoolean(2, corte.isIncluyeLavado());
                ps.setString(3, corte.getAdicional().name());
                ps.setString(4, corte.getCodigo());
                verificarUnaFila(ps.executeUpdate());
            }
        } else if (servicio instanceof ServicioDetalle) {
            ServicioDetalle detalle = (ServicioDetalle) servicio;
            String sql = "UPDATE servicio_detalle SET tipo_detalle = ? WHERE codigo = ?";
            try (PreparedStatement ps = conexion.prepareStatement(sql)) {
                ps.setString(1, detalle.getTipoDetalle().name());
                ps.setString(2, detalle.getCodigo());
                verificarUnaFila(ps.executeUpdate());
            }
        } else if (servicio instanceof ServicioExtra) {
            ServicioExtra extra = (ServicioExtra) servicio;
            String sql = "UPDATE servicio_extra SET concepto_extra = ?, cantidad = ? WHERE codigo = ?";
            try (PreparedStatement ps = conexion.prepareStatement(sql)) {
                ps.setString(1, extra.getConceptoExtra().name());
                ps.setInt(2, extra.getCantidad());
                ps.setString(3, extra.getCodigo());
                verificarUnaFila(ps.executeUpdate());
            }
        }
    }

    // 19 es el código de SQLite para una restricción incumplida (UNIQUE, PRIMARY KEY, CHECK...)
    private boolean esRestriccion(SQLException e) {
        return e.getErrorCode() == 19;
    }

    private void verificarUnaFila(int filas) {
        if (filas != 1) {
            throw new PersistenciaException("La operación no afectó ningún registro. Actualiza la lista.");
        }
    }

    private void deshacer(Connection conexion) {
        if (conexion != null) {
            try {
                conexion.rollback();
            } catch (SQLException e) {
                System.err.println("No se pudo deshacer la transacción: " + e.getMessage());
            }
        }
    }
}
