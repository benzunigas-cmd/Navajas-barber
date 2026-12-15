package cl.navajas.barbershop.dao;

import cl.navajas.barbershop.exception.PersistenciaException;
import cl.navajas.barbershop.model.Cliente;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class ClienteDAOSQLite implements ClienteDAO {

    @Override
    public List<Cliente> listarTodos() {
        String sql = "SELECT id_cliente, rut, nombre, telefono FROM clientes ORDER BY nombre";
        List<Cliente> clientes = new ArrayList<>();

        // try-with-resources: cierra todo automáticamente, incluso si hay error
        try (Connection conexion = ConexionBD.obtener();
             PreparedStatement ps = conexion.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                clientes.add(new Cliente(rs.getInt("id_cliente"), rs.getString("rut"),
                        rs.getString("nombre"), rs.getString("telefono")));
            }
        } catch (SQLException e) {
            throw new PersistenciaException("No se pudieron leer los clientes.", e);
        }
        return clientes;
    }
}
