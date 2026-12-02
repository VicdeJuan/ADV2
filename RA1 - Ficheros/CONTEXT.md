
## 3. RA1 — Ficheros

### 3.1 `Práctica 1 - GasolineraCSV`

Aplicación de consola para gestionar clientes y pagos de una gasolinera con
persistencia en dos ficheros CSV (`clientes.csv` y `pagos.csv`) dentro de
`data/` (generada en tiempo de ejecución y excluida de git).

Diseño principal, en el paquete `es.dam.accesodatos.gasolinera`:

| Clase | Responsabilidad |
| --- | --- |
| `Main` | Punto de entrada; crea almacenamiento y servicio. |
| `AplicacionConsola` | Menú, entrada/salida por teclado y presentación. |
| `ServicioGasolinera` | Reglas de negocio, validaciones y colecciones en memoria. |
| `Almacenamiento` | Interfaz de persistencia (frontera de almacenamiento). |
| `AlmacenamientoCsv` | Implementación CSV con `BufferedReader`/`BufferedWriter`. |
| `Cliente`, `Pago` | `record` inmutables del dominio. |
| `ErrorAlmacenamiento` | Excepción de lectura/escritura/interpretación. |

Puntos a tener en cuenta:

- La persistencia se inyecta mediante la interfaz `Almacenamiento`; el
  servicio no conoce rutas ni formato CSV.
- `AlmacenamientoJSON` y `TraductorCSVToJson` están **vacíos** (trabajo en
  curso para la ampliación de RA2).
- `PruebaCSV` es una implementación alternativa/experimental dentro del
  paquete, no la usada por `Main`.
- La carpeta `src/*.java` (sin `main/java`) es una **versión antigua legada**
  sin paquete (`Almacenamiento`, `AlmacenamientoEnCSV`, `Cliente`, `Pago`,
  `Main`). No se compila junto con el proyecto moderno y no debe tomarse como
  referencia.
- El proyecto se abre directamente con IntelliJ IDEA; no hay Maven ni Gradle.
  El `.idea/misc.xml` declara nivel de lenguaje JDK 21.
- `README.md` explica las decisiones de diseño (separación consola/servicio,
  gestión de errores) y `REGISTRO_PRUEBAS.md` recoge casos de prueba manuales.

Ejecución: clase principal `es.dam.accesodatos.gasolinera.Main`.

### 3.2 `Examen_RA1_Solucion_Profesor`

Solución de referencia del examen RA1 sobre alumnos y ficheros CSV. **Solo
para profesorado**; su `README.md` advierte explícitamente de que no debe
compartirse con el alumnado.

- Maven (`pom.xml`), Java 17, codificación UTF-8.
- Datos de entrada en `datos/entrada/alumnos1.csv`, `alumnos2.csv` y
  `alumnos3.csv`.
- Clases: `Alumno`, `ParseadorAlumnos`, `ExamenRA1` (los seis ejercicios),
  `NumeroCamposIncorrectoException` y `TipoDatoIncorrectoException`.
- El `README.md` incluye compilación con `javac`, resultados esperados
  (200 alumnos del fichero 2, 45 del fichero 3, 240/241 en la fusión, binario
  `00 00 00 C8`) y la indicación de usar `datos/salida` como salida.

### 3.3 `Modelo de examen`

Enunciado de un examen modelo (variante B) sobre **árboles, JSONL y un ID
binario**, con proyecto de alumno y solución.

- `Examen_RA1_Acceso_a_Datos_B.tex` y su PDF: enunciado completo con seis
  ejercicios puntuados (1 + 1 + 2 + 1 + 2 + 3 = 10 puntos).
- `Examen_RA1_Proyecto_Alumno_B`: esqueleto Maven Java 17. Solo deben
  completarse los seis métodos `TODO` de `ExamenRA1B.java`; el resto de clases
  se proporciona y no se modifica.
- `Examen_RA1_Solucion_Modelo_B`: misma estructura con la solución.
- Clases de apoyo: `Arbol`, `JsonPlano` (parser JSON plano),
  `ParseadorArboles`, `OperacionesArboles` (fusión y ordenación),
  `FormatoJsonIncorrectoException` y `TipoDatoIncorrectoException`.
- Datos: `datos/entrada/arboles1.jsonl`, `arboles2.jsonl`, `arboles3.jsonl`
  e `id_arbol.bin` (entero big-endian de 32 bits).
- Salidas esperadas: `arbol1.txt` y `arboles_ordenados.jsonl`.
