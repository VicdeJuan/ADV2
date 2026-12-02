package es.iesluisbraille.accesodatos.jardin.bloque04;

import es.iesluisbraille.accesodatos.Arbol;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.Optional;

/** Compara una consulta de una fila con otra que no devuelve resultados. */
public final class BuscarArbolPorId {
    private BuscarArbolPorId() {
    }

    public static void main(String[] args) {
        Path archivo = Path.of("data", "jardin-botanico.db");
        if (!Files.isRegularFile(archivo)) {
            System.err.println("Prepara la base con: python tools/preparar_sqlite.py");
            return;
        }

        try (Connection conexion = DriverManager.getConnection("jdbc:sqlite:" + archivo.toAbsolutePath())) {
            try (Statement configuracion = conexion.createStatement()) {
                configuracion.execute("PRAGMA foreign_keys = ON");
            }
            buscar(conexion, "SELECT id, nombre, especie, edad, altura FROM arbol WHERE id = 4")
                    .ifPresentOrElse(
                            arbol -> System.out.println("ID 4: " + arbol),
                            () -> System.out.println("ID 4: no encontrado"));
            buscar(conexion, "SELECT id, nombre, especie, edad, altura FROM arbol WHERE id = 999999")
                    .ifPresentOrElse(
                            arbol -> System.out.println("ID 999999: " + arbol),
                            () -> System.out.println("ID 999999: no encontrado"));
        } catch (SQLException e) {
            System.err.println("Error al buscar el árbol: " + e.getMessage());
        }
    }

    static Optional<Arbol> buscar(Connection conexion, String sqlFijo) throws SQLException {
        // Al declarar ambos recursos juntos, Java cierra primero ResultSet y después Statement.
        try (Statement sentencia = conexion.createStatement();
             ResultSet filas = sentencia.executeQuery(sqlFijo)) {
            // No encontrar una fila no es un error SQL: next() devuelve false.
            if (!filas.next()) {
                return Optional.empty();
            }
            // Los get... solo son válidos después de next() y antes de cerrar ResultSet.
            Arbol arbol = new Arbol(
                    filas.getInt("id"),
                    filas.getString("nombre"),
                    filas.getString("especie"),
                    filas.getInt("edad"),
                    filas.getDouble("altura"));
            return Optional.of(arbol);
        }
    }
}
