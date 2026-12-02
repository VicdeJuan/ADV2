package es.iesluisbraille.accesodatos.jardin.bloque04;

import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

/** Filtra por una especie literal fija; la parametrización llegará en el bloque 5. */
public final class BuscarArbolesPorEspecie {
    private BuscarArbolesPorEspecie() {
    }

    public static void main(String[] args) {
        Path archivo = Path.of("data", "jardin-botanico.db");
        if (!Files.isRegularFile(archivo)) {
            System.err.println("Prepara la base con: python tools/preparar_sqlite.py");
            return;
        }

        String sql = "SELECT id, nombre, especie FROM arbol WHERE especie = 'Roble' ORDER BY id";
        try (Connection conexion = DriverManager.getConnection("jdbc:sqlite:" + archivo.toAbsolutePath());
             Statement sentencia = conexion.createStatement()) {
            sentencia.execute("PRAGMA foreign_keys = ON");
            // executeQuery se reserva para SELECT y obliga a gestionar el ResultSet devuelto.
            try (ResultSet filas = sentencia.executeQuery(sql)) {
                int total = 0;
                while (filas.next()) {
                    total++;
                    if (total <= 3) {
                        // getInt/getString convierten el valor SQL al tipo Java solicitado.
                        System.out.printf("%d: %s (%s)%n", filas.getInt("id"),
                                filas.getString("nombre"), filas.getString("especie"));
                    }
                }
                System.out.println("Robles encontrados: " + total);
            }
        } catch (SQLException e) {
            System.err.println("Error al filtrar por especie: " + e.getMessage());
        }
    }
}
