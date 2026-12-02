package es.iesluisbraille.accesodatos.jardin.bloque03;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

/** Ejecuta consultas SELECT contra MySQL con Statement (SQL fijo, sin parámetros) y recorre el ResultSet. */
public final class ConsultaSelect {
    private ConsultaSelect() {
    }

    public static void main(String[] args) {
        // Ej.: JARDIN_MYSQL_URL=jdbc:mysql://localhost:3306/ra2_botanico
        String url = System.getenv("JARDIN_MYSQL_URL");
        String usuario = System.getenv("JARDIN_MYSQL_USER");
        String clave = System.getenv("JARDIN_MYSQL_PASSWORD");

        if (args != null && args.length == 3) {
            url = args[0];
            usuario = args[1];
            clave = args[2];
        }

        if (url == null || url.isBlank() || usuario == null || usuario.isBlank()) {
            System.err.println("Configura JARDIN_MYSQL_URL y JARDIN_MYSQL_USER.");
            return;
        }
        if (clave == null) {
            clave = "";
        }

        try (Connection conexion = DriverManager.getConnection(url, usuario, clave);
             Statement sentencia = conexion.createStatement()) {

            // executeQuery devuelve un ResultSet; next() avanza fila a fila.
            System.out.println("== Árboles más altos ==");
            try (ResultSet filas = sentencia.executeQuery(
                    "SELECT id, nombre, especie, edad, altura FROM arbol ORDER BY altura DESC LIMIT 5")) {
                while (filas.next()) {
                    // Se puede leer por nombre de columna (más legible) o por posición (desde 1).
                    int id = filas.getInt("id");
                    String nombre = filas.getString("nombre");
                    String especie = filas.getString(3);
                    int edad = filas.getInt("edad");
                    double altura = filas.getDouble("altura");
                    System.out.printf("%d | %s | %s | %d años | %.2f m%n",
                            id, nombre, especie, edad, altura);
                }
            }

            // Una consulta de agregación devuelve una sola fila.
            System.out.println("== Resumen ==");
            try (ResultSet resumen = sentencia.executeQuery(
                    "SELECT COUNT(*) AS total, AVG(altura) AS altura_media FROM arbol")) {
                if (resumen.next()) {
                    System.out.printf("Árboles: %d, altura media: %.2f m%n",
                            resumen.getInt("total"), resumen.getDouble("altura_media"));
                }
            }

            // Con JOIN: cada fila combina columnas de varias tablas.
            System.out.println("== Parcelas y su botánico ==");
            try (ResultSet filas = sentencia.executeQuery("""
                    SELECT p.nombre AS parcela, p.superficie, b.nombre AS botanico
                    FROM parcela p
                    JOIN botanico b ON b.id = p.botanico_id
                    ORDER BY p.nombre
                    LIMIT 5
                    """)) {
                while (filas.next()) {
                    System.out.printf("%s (%.1f m²) -> %s%n",
                            filas.getString("parcela"),
                            filas.getDouble("superficie"),
                            filas.getString("botanico"));
                }
            }
        } catch (SQLException e) {
            System.err.println("Error SQL: " + e.getMessage());
        }
    }
}
