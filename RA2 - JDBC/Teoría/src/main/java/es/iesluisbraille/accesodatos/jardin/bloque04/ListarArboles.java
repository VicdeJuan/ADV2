package es.iesluisbraille.accesodatos.jardin.bloque04;

import es.iesluisbraille.accesodatos.Arbol;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

/** Lee filas de arbol y construye objetos del modelo original del RA1. */
public final class ListarArboles {
    private ListarArboles() {
    }

    public static void main(String[] args) {
        Path archivo = Path.of("data", "jardin-botanico.db");
        if (!Files.isRegularFile(archivo)) {
            System.err.println("Prepara la base con: python tools/preparar_sqlite.py");
            return;
        }

        // La conexión se mantiene abierta durante toda la consulta y el mapeo de filas.
        try (Connection conexion = DriverManager.getConnection("jdbc:sqlite:" + archivo.toAbsolutePath())) {
            try (Statement configuracion = conexion.createStatement()) {
                configuracion.execute("PRAGMA foreign_keys = ON");
            }
            List<Arbol> arboles = listar(conexion);
            System.out.println("Árboles recuperados: " + arboles.size());
            arboles.stream().limit(3).forEach(System.out::println);
        } catch (SQLException e) {
            System.err.println("Error al listar árboles: " + e.getMessage());
        }
    }

    static List<Arbol> listar(Connection conexion) throws SQLException {
        String sql = "SELECT id, nombre, especie, edad, altura FROM arbol ORDER BY id";
        List<Arbol> arboles = new ArrayList<>();
        try (Statement sentencia = conexion.createStatement();
             ResultSet filas = sentencia.executeQuery(sql)) {
            // executeQuery devuelve un cursor. next() avanza una fila cada vez y
            // devuelve false al alcanzar el final.
            while (filas.next()) {
                // Los nombres son las columnas/alias del SELECT y evitan depender de su posición.
                arboles.add(new Arbol(
                        filas.getInt("id"),
                        filas.getString("nombre"),
                        filas.getString("especie"),
                        filas.getInt("edad"),
                        filas.getDouble("altura")));
            }
        }
        return arboles;
    }
}
