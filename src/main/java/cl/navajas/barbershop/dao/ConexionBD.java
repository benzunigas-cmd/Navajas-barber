package cl.navajas.barbershop.dao;

import cl.navajas.barbershop.exception.PersistenciaException;
import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

/**
 * Único lugar del proyecto con los datos de conexión a SQLite.
 * La base de datos es un archivo: no hay servidor, usuario ni clave.
 */
public class ConexionBD {

    // Se guarda en la carpeta del usuario, donde siempre hay permiso para escribir
    private static final File CARPETA = new File(System.getProperty("user.home"), "navajas-barbershop");
    private static final File ARCHIVO = new File(CARPETA, "navajas.db");

    // foreign_keys=on: SQLite trae las claves foráneas apagadas por defecto
    private static final String URL = "jdbc:sqlite:" + ARCHIVO.getAbsolutePath() + "?foreign_keys=on";

    public static Connection obtener() throws SQLException {
        return DriverManager.getConnection(URL);
    }

    public static void cerrar(Connection conexion) {
        if (conexion != null) {
            try {
                conexion.close();
            } catch (SQLException e) {
                System.err.println("No se pudo cerrar la conexión: " + e.getMessage());
            }
        }
    }

    // Crea la carpeta, el archivo y las tablas la primera vez
    public static void crearTablas() {
        if (!CARPETA.exists() && !CARPETA.mkdirs()) {
            throw new PersistenciaException("No se pudo crear la carpeta " + CARPETA.getAbsolutePath());
        }
        try (InputStream entrada = ConexionBD.class.getResourceAsStream("/sql/navajas.sql");
             Connection conexion = obtener();
             Statement sentencia = conexion.createStatement()) {

            if (entrada == null) {
                throw new PersistenciaException("No se encontró el script sql/navajas.sql.");
            }
            String script = new String(entrada.readAllBytes(), StandardCharsets.UTF_8);
            // El script es fijo y propio: se ejecuta una instrucción a la vez
            for (String instruccion : script.split(";")) {
                if (!instruccion.trim().isEmpty()) {
                    sentencia.execute(instruccion);
                }
            }
            actualizarTablas(sentencia);
        } catch (SQLException | IOException e) {
            throw new PersistenciaException("No se pudo preparar la base de datos.", e);
        }
    }

    // Adapta las bases creadas con versiones anteriores, sin borrar los registros
    private static void actualizarTablas(Statement sentencia) throws SQLException {
        if (!existeColumna(sentencia, "servicio_corte", "adicional")) {
            sentencia.execute("ALTER TABLE servicio_corte ADD COLUMN adicional TEXT NOT NULL DEFAULT 'Ninguno' "
                    + "CHECK (adicional IN ('Ninguno','Barba','Cejas'))");
        }
        if (existeColumna(sentencia, "servicio_detalle", "nivel_terminacion")) {
            sentencia.execute("ALTER TABLE servicio_detalle DROP COLUMN nivel_terminacion");
        }
    }

    private static boolean existeColumna(Statement sentencia, String tabla, String columna) throws SQLException {
        // "tabla" siempre es un texto fijo del programa, nunca algo escrito por el usuario
        try (ResultSet columnas = sentencia.executeQuery("PRAGMA table_info(" + tabla + ")")) {
            while (columnas.next()) {
                if (columnas.getString("name").equals(columna)) {
                    return true;
                }
            }
        }
        return false;
    }
}
