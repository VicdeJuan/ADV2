package es.iesluisbraille.accesodatos.jardin.bloque04;

import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.Locale;

/** Consulta edades y alturas con filtros literales fijos. */
public final class FiltrarArboles {
    private FiltrarArboles() {
    }

    public static void main(String[] args) {
        Path archivo = Path.of("data", "jardin-botanico.db");
        if (!Files.isRegularFile(archivo)) {
            System.err.println("Prepara la base con: python tools/preparar_sqlite.py");
            return;
        }

        try (Connection conexion = DriverManager.getConnection("jdbc:sqlite:" + archivo.toAbsolutePath());
             Statement sentencia = conexion.createStatement()) {
            sentencia.execute("PRAGMA foreign_keys = ON");
            String porEdad = "SELECT id, nombre, edad FROM arbol WHERE edad >= 100 ORDER BY id";
            // Un Statement puede reutilizarse para SQL fijo, pero cada ResultSet se cierra
            // antes de ejecutar la consulta siguiente sobre esa misma sentencia.
            try (ResultSet filas = sentencia.executeQuery(porEdad)) {
                int total = 0;
                while (filas.next()) {
                    total++;
                    if (total <= 3) {
                        System.out.printf(Locale.ROOT, "Edad: %d - %s (%d años)%n", filas.getInt("id"),
                                filas.getString("nombre"), filas.getInt("edad"));
                    }
                }
                System.out.println("Árboles con al menos 100 años: " + total);
            }

            String porAltura = "SELECT id, nombre, altura FROM arbol WHERE altura >= 20.0 ORDER BY id";
            try (ResultSet filas = sentencia.executeQuery(porAltura)) {
                int total = 0;
                while (filas.next()) {
                    total++;
                    if (total <= 3) {
                        System.out.printf(Locale.ROOT, "Altura: %d - %s (%.1f m)%n", filas.getInt("id"),
                                filas.getString("nombre"), filas.getDouble("altura"));
                    }
                }
                System.out.println("Árboles de al menos 20 m: " + total);
            }
        } catch (SQLException e) {
            System.err.println("Error al filtrar árboles: " + e.getMessage());
        }
    }
}
