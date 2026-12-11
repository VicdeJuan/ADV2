package es.iesluisbraille.accesodatos.jardin.bloque03;

import java.sql.*;
import java.util.stream.IntStream;

public class Main {

    public static void main(String[] args){
        /*
        * Deberíamos recibir 3 argumentos para mysql (la URL, el usuario y la clave) pero solo 1 para sqlite.
        * Elegimos sqlite porque es lo que han hecho mis alumnos en clase. Entonces, será solo un argumento.
        * */

        if (args.length != 1){
            System.err.println("Uso: necesitamos como argumento la URL de conexión con SQLite");
            System.exit(-1);
        }

        String url = args[0];

        try (Connection conexion = DriverManager.getConnection(url)){
            System.out.println("Consulta 1: Árboles con más de 20 años.");
            String query1 = "SELECT id,nombre,especie,edad FROM arbol WHERE edad >= 20 LIMIT ;";


            Statement sentencia = conexion.createStatement();
            ResultSet resultados = sentencia.executeQuery(query1+"15");

            ResultSetMetaData metadata = resultados.getMetaData();

            StringBuilder cabecera = new StringBuilder();
            cabecera.append("|");
            for (int i = 1; i <= metadata.getColumnCount(); i++){
                cabecera.append(metadata.getColumnLabel(i)+"\t|\t");
            }
            System.out.println(cabecera);

            /* Chapuza: */
            System.out.printf("\t%s\t|\t%s\t\t|\t%s\t|\t%s|\n",
                    metadata.getColumnLabel(1),
                    metadata.getColumnLabel(2),
                    metadata.getColumnLabel(3),
                    metadata.getColumnLabel(4)
                    );

            while(resultados.next()){
                System.out.printf("|\t%d\t|\t%s\t|\t%s\t|\t%d\t|",
                        resultados.getInt("id"),
                        resultados.getString("nombre"),
                        resultados.getString("especie"),
                        resultados.getInt("edad"));

                System.out.println();

            }

        } catch (SQLException e) {
            throw new RuntimeException(e);
        }


    }
}
