# CONTEXT.md — RA2 · JDBC

> Instrucciones de trabajo para personas y agentes que intervengan en este RA.
> Revisión: 25/11/2026.

## 1. Alcance

En este RA se trabaja **exclusivamente JDBC**: conexión a bases de datos
relacionales desde Java, ejecución de SQL, lectura de resultados, transacciones
y errores.

- La **teoría** está en `Teoría/` y usa la base de datos del Jardín Botánico.
- La **práctica** está en `Práctica/` y continúa la aplicación de la gasolinera
  del RA1, añadiendo persistencia JDBC.

Queda fuera de este RA:

- Ampliar o reescribir la persistencia CSV/JSON del RA1. Se conservan como
  alternativas y deben seguir funcionando.
- El material de otros RA (`RA1 - Ficheros/`), los exámenes y sus soluciones.
- Cualquier contenido que no sea JDBC (ficheros, XML, servicios web, etc.).

El alcance concreto de la práctica (qué operaciones, qué tablas y hasta dónde
llega la entrega) **lo decide el usuario**. Este documento fija cómo se trabaja,
no qué se entrega.

## 2. Estructura

```text
RA2 - JDBC/
├── CONTEXT.md                  # este documento
├── Teoría/                     # proyecto Gradle con los ejemplos de clase
│   ├── build.gradle.kts
│   ├── settings.gradle.kts
│   ├── gradlew, gradlew.bat
│   ├── sql/
│   │   ├── sqlite/01-esquema.sql, 02-datos.sql
│   │   ├── mysql/01-esquema.sql, 02-datos.sql
│   │   ├── prepararMySQL.sql
│   │   ├── botanico.sql        # volcado binario de SQLite, no script de texto
│   │   └── ra2_botanico.mwb    # modelo de MySQL Workbench
│   ├── src/main/java/es/iesluisbraille/accesodatos/jardin/
│   │   ├── bloque02/           # conexión y metadatos
│   │   └── bloque03/           # sentencias y ResultSet
│   ├── src/test/java/.../bloque02/ConexionSqliteTest.java
│   ├── tools/                  # scripts Python de preparación y validación
│   └── data/                   # base SQLite local (no versionada)
└── Práctica/
    ├── Caso_practico_Gasolinera_MySQL_Fase_1.md   # enunciado de ampliación
    └── Práctica 1 - GasolineraCSV/                # copia del proyecto del RA1
```

La copia de la práctica **todavía no tiene `build.gradle.kts`**: se abre con
IntelliJ como módulo. Al incorporar JDBC habrá que añadir el driver al
classpath (Gradle o librería del IDE); la forma concreta es una decisión
pendiente del usuario.

## 3. Entorno y comandos

- **Java 21** (toolchain de Gradle y nivel del proyecto en IntelliJ).
- **IntelliJ IDEA** como IDE.
- **Gradle 9.8.0** mediante wrapper; no hace falta instalarlo.
- **UTF-8** en fuentes y scripts.
- **Git**: todos los comandos los ejecuta el usuario. Un agente no hace
  `commit`, `push`, `checkout`, `reset` ni cambios de rama sin permiso.

Desde `RA2 - JDBC/Teoría`:

| Comando | Efecto |
| --- | --- |
| `.\gradlew.bat runSqlite` | Abre la base SQLite y muestra datos de la conexión. |
| `.\gradlew.bat runSqliteMetadata` | Consulta metadatos del driver y del gestor. |
| `.\gradlew.bat runMysql` | Conecta con MySQL usando variables de entorno. |
| `.\gradlew.bat runErrorConexion` | Provoca un error de URL sin driver. |
| `.\gradlew.bat test` | Ejecuta la prueba JUnit de SQLite. |
| `.\gradlew.bat build` | Compila y ejecuta las pruebas. |

Los ejemplos de `bloque03` no tienen tarea Gradle registrada: se ejecutan desde
IntelliJ con su `main`.

Preparación de datos:

```powershell
# SQLite (desde Teoría)
python tools/preparar_sqlite.py
python tools/validar_sqlite.py

# MySQL (orden obligatorio)
# 1. sql/prepararMySQL.sql        -> usuario y base de datos
# 2. sql/mysql/01-esquema.sql     -> tablas, claves y restricciones
# 3. sql/mysql/02-datos.sql       -> datos de ejemplo
```

Credenciales de MySQL: el código lee `JARDIN_MYSQL_URL`,
`JARDIN_MYSQL_USER` y `JARDIN_MYSQL_PASSWORD` del entorno, o tres argumentos
de línea de comandos. **Nunca** se escriben credenciales reales en el código,
en scripts versionados ni en la documentación. No se accede a ficheros `.env`
ni similares.

## 4. La teoría: qué se enseña

| Bloque | Clase | Concepto |
| --- | --- | --- |
| 02 | `PrimeraConexionSqlite` | URL `jdbc:sqlite:`, `DriverManager`, `try-with-resources`, `PRAGMA foreign_keys`. |
| 02 | `PrimeraConexionMysql` | URL `jdbc:mysql://`, credenciales por entorno, `DatabaseMetaData`. |
| 02 | `MetadatosSqlite` | Producto, versión, driver, `isValid`, `isClosed`. |
| 02 | `ErrorDeConexion` | `SQLException` cuando ningún driver acepta la URL. |
| 02 | `CrearBaseDatos` | Scripts SQL, transacción, `commit`/`rollback`, verificación de FK e integridad. |
| 03 | `CrearTabla` | DDL con `Statement`, `execute`, `getTables`, `CREATE TABLE IF NOT EXISTS`. |
| 03 | `VariasSentencias` | `executeUpdate`, filas afectadas, DML y DDL. |
| 03 | `ConsultaSelect` | `executeQuery`, `ResultSet`, lectura por nombre y por posición, agregados y JOIN. |
| 03 | `ErrorSql` | Error de sintaxis, `SQLState`, auto-commit. |

La teoría **no** cubre todavía `PreparedStatement`, claves generadas ni
transacciones aplicadas a un DAO. Eso se introduce en la práctica.

## 5. La práctica: continuación de la gasolinera del RA1

### 5.1 Punto de partida

La aplicación del RA1 ya está separada en capas:

| Clase | Responsabilidad |
| --- | --- |
| `Main` | Crea el almacenamiento, prepara y arranca la consola. |
| `AplicacionConsola` | Menú, teclado y presentación. No conoce SQL. |
| `ServicioGasolinera` | Reglas de negocio y colecciones en memoria. |
| `Almacenamiento` | Interfaz de persistencia: `preparar`, `cargarClientes`, `cargarPagos`, `guardarCliente`, `guardarPago`. |
| `AlmacenamientoCsv` | Implementación CSV. |
| `Cliente`, `Pago` | `record` inmutables del dominio. |
| `ErrorAlmacenamiento` | Excepción de persistencia. |

### 5.2 Qué se añade en RA2

Una implementación JDBC de `Almacenamiento` (nombre y forma los decide el
usuario) que:

1. Abra una conexión con SQLite o MySQL.
2. Prepare el esquema si no existe (`preparar`).
3. Cargue clientes y pagos en `List<Cliente>` y `List<Pago>`.
4. Inserte clientes y pagos con `PreparedStatement`.
5. Traduzca `SQLException` a `ErrorAlmacenamiento`.
6. Cierre todos los recursos con `try-with-resources`.

No se cambia la consola ni las reglas de negocio salvo que el usuario lo
decida. La persistencia se sigue inyectando por la interfaz `Almacenamiento`.

### 5.3 Decisiones que debe tomar el usuario

Un agente **no decide por su cuenta**:

- Estrategia de identificadores: calcular el ID en Java (como hace
  `ServicioGasolinera`) o dejar que la base lo genere y devolverlo con
  `getGeneratedKeys`.
- Si `Almacenamiento` cambia de firma (por ejemplo, que `guardarCliente`
  devuelva el cliente con ID).
- Una clase de almacenamiento JDBC o un DAO por entidad.
- Esquema definitivo: tipos, `UNIQUE` de matrícula, claves foráneas y nombres.
- Límites de transacción: por operación, por sesión o solo en operaciones
  compuestas.
- Gestor por defecto de la práctica y qué se prueba en cada uno.
- Cómo conviven CSV, JSON y JDBC sin romper lo anterior.

### 5.4 Esquema mínimo de referencia

No es una decisión cerrada; sirve para orientar la conversación:

```sql
CREATE TABLE IF NOT EXISTS clientes (
    id        INTEGER PRIMARY KEY,
    nombre    TEXT    NOT NULL,
    telefono  TEXT    NOT NULL,
    matricula TEXT    NOT NULL UNIQUE
);

CREATE TABLE IF NOT EXISTS pagos (
    id           INTEGER PRIMARY KEY,
    cliente_id   INTEGER NOT NULL REFERENCES clientes(id),
    fecha        TEXT    NOT NULL,          -- ISO-8601: aaaa-MM-dd
    importe      NUMERIC NOT NULL CHECK (importe > 0),
    litros       NUMERIC NOT NULL CHECK (litros > 0),
    combustible  TEXT    NOT NULL
);
```

En MySQL, los equivalentes serían `AUTO_INCREMENT`, `DATE`, `DECIMAL(10,2)` e
`InnoDB`. La matrícula se normaliza a mayúsculas en el servicio, así que el
`UNIQUE` funciona sin `COLLATE` especial.

## 6. Reglas técnicas de JDBC

### 6.1 Conexión

- El driver se registra solo si está en el classpath (JDBC 4+). No hace falta
  `Class.forName` salvo que se explique expresamente.
- SQLite: `jdbc:sqlite:` + ruta absoluta del fichero. `:memory:` crea una base
  distinta por conexión.
- MySQL: `jdbc:mysql://host:puerto/base`.
- `Connection`, `PreparedStatement` y `ResultSet` siempre en
  `try-with-resources`, en ese orden de apertura.
- En SQLite, `PRAGMA foreign_keys = ON` en **cada** conexión y antes de abrir
  la transacción.
- No se usan pools de conexiones en este RA.

### 6.2 Sentencias

- `PreparedStatement` con `?` para todo dato variable. Nunca concatenar texto
  del usuario en el SQL.
- `Statement` solo para DDL fijo, `PRAGMA` o scripts controlados.
- `executeQuery` para `SELECT`; `executeUpdate` para `INSERT`, `UPDATE`,
  `DELETE` y DDL; `execute` cuando el tipo no se conoce.
- `executeBatch` para inserciones repetidas.
- No se reutiliza un `PreparedStatement` cerrado ni se comparte entre hilos.

### 6.3 ResultSet

- El cursor empieza antes de la primera fila: hay que llamar a `next()`.
- Leer por nombre de columna es preferible a leer por posición.
- Para una sola fila, comprobar `next()` antes de leer.
- `getObject(columna, LocalDate.class)` para fechas y
  `getBigDecimal(columna)` para importes. Evitar `double` para dinero.
- Comprobar `wasNull()` cuando el `null` sea significativo.
- Cerrar el `ResultSet` antes de reutilizar la sentencia.

### 6.4 Claves generadas

```java
try (PreparedStatement ps = conexion.prepareStatement(sql,
        Statement.RETURN_GENERATED_KEYS)) {
    // ... parámetros ...
    ps.executeUpdate();
    try (ResultSet claves = ps.getGeneratedKeys()) {
        if (claves.next()) {
            int id = claves.getInt(1);
        }
    }
}
```

Funciona en SQLite (rowid) y en MySQL (`AUTO_INCREMENT`). Si el ID se calcula
en Java, se inserta explícitamente y no se piden claves generadas.

### 6.5 Transacciones

- `conexion.setAutoCommit(false)` antes de la primera operación.
- `commit()` si todo va bien; `rollback()` en el `catch`.
- Restaurar `autoCommit` si la conexión va a reutilizarse.
- No dejar una transacción abierta al cerrar.
- Una operación compuesta (por ejemplo, alta de cliente y su primer pago) debe
  confirmarse entera o deshacerse entera.
- En SQLite, activar las FK antes de la transacción.

### 6.6 Errores

- Capturar `SQLException` en la frontera de persistencia y envolverla en
  `ErrorAlmacenamiento` conservando la causa.
- Incluir `getMessage()` y, cuando aporte, `getSQLState()`.
- No silenciar excepciones ni dejar una operación a medias anunciada como
  correcta.
- Distinguir error de conexión, error SQL y violación de restricción (clave
  duplicada, FK inexistente).

### 6.7 Mapeo de tipos

| Java | SQLite | MySQL |
| --- | --- | --- |
| `int` / `Integer` | `INTEGER` | `INT` |
| `String` | `TEXT` | `VARCHAR` / `TEXT` |
| `BigDecimal` | `NUMERIC` | `DECIMAL(p,s)` |
| `LocalDate` | `TEXT` ISO-8601 | `DATE` |
| `boolean` | `INTEGER` 0/1 | `BOOLEAN` / `TINYINT(1)` |

## 7. SQLite y MySQL: cuándo usar cada uno

Hay que saber usar **los dos** de forma intercambiable a nivel de API JDBC,
pero elegir con criterio:

| Criterio | SQLite | MySQL |
| --- | --- | --- |
| Despliegue | Embebido, un fichero | Servidor y servicio |
| Configuración | Ninguna | Usuario, permisos, puerto |
| Driver | `org.xerial:sqlite-jdbc` | `com.mysql:mysql-connector-j` |
| URL | `jdbc:sqlite:ruta` | `jdbc:mysql://host:puerto/base` |
| Concurrencia | Un escritor; bloqueos | Multiusuario con InnoDB |
| Tipado | Dinámico (`STRICT` opcional) | Estricto |
| Auto-incremento | `INTEGER PRIMARY KEY` | `AUTO_INCREMENT` |
| Claves foráneas | `PRAGMA` por conexión | InnoDB, siempre |
| Fechas | `TEXT` / número | `DATE`, `DATETIME` |
| Decimales | `NUMERIC` / `REAL` | `DECIMAL` |
| Transacciones | Sí | Sí (InnoDB) |
| `ALTER TABLE` | Limitado | Amplio |
| Metadatos | Básicos | Completos |

Criterio práctico:

- **SQLite**: clase, prototipos, pruebas automáticas, aplicaciones de un solo
  usuario, entornos sin servidor, datos locales y despliegue inmediato.
- **MySQL**: varios usuarios o equipos, concurrencia real, permisos por
  usuario, despliegue en red, tipos estrictos, triggers y procedimientos, y
  escenarios cercanos a producción.
- **Pruebas**: siempre SQLite en un directorio temporal (`@TempDir`). MySQL
  solo como prueba de integración y omitida si faltan las variables de
  entorno.
- El código JDBC debe ser común; las diferencias de dialecto se aíslan en los
  scripts de esquema y en pequeños ayudantes, no se reparten por el dominio.

## 8. Convenciones de código

- Java 21: `record` para datos inmutables, `var` cuando aclare, `switch`
  moderno cuando encaje.
- Priorizar estilo funcional (`Stream`, `Optional`, `Collectors`) frente a
  bucles manuales, salvo que el bucle sea más claro.
- El dominio (`Cliente`, `Pago`) no importa `java.sql` ni abre conexiones.
- El SQL vive en la capa de persistencia, no en la consola ni en el servicio.
- Nombres de dominio en español, como en el RA1; API JDBC en inglés.
- Paquete de la práctica: `es.dam.accesodatos.gasolinera`. Paquete de la
  teoría: `es.iesluisbraille.accesodatos.jardin`.
- Comentarios breves y en español; explicar el porqué, no repetir el código.
- No añadir dependencias sin necesidad ni sin permiso.

## 9. Cómo debe trabajar un agente

1. Leer `AGENTS.md` de la raíz y este documento antes de tocar código.
2. Inspeccionar la estructura real; no suponer ficheros o firmas.
3. **Preguntar antes de decidir** arquitectura: herencia o composición, tipo de
   colección, forma del DAO, estrategia de ID, transacciones, esquema y gestor.
4. Hacer cambios pequeños y compilables; explicar qué se cambia y por qué.
5. Verificar con `gradlew build`, `gradlew test` o ejecutando el `main`
   correspondiente. No afirmar que algo funciona sin evidencia.
6. No ejecutar comandos de Git.
7. No leer `.env` ni ficheros de secretos; usar variables de entorno.
8. No tocar `RA1 - Ficheros/`, los exámenes ni las soluciones del profesorado.
9. No reescribir CSV/JSON para "aprovechar" el cambio a JDBC.
10. Al terminar, indicar archivos modificados, comandos ejecutados y resultado.

## 10. Checklist de verificación

Antes de dar una tarea por terminada:

- [ ] El proyecto compila (`.\gradlew.bat build` o el módulo de IntelliJ).
- [ ] La aplicación CSV del RA1 sigue arrancando y funcionando.
- [ ] Una base nueva crea el esquema en el primer arranque.
- [ ] Las claves foráneas están activas y se rechaza un pago con cliente
      inexistente.
- [ ] Se rechaza una matrícula duplicada.
- [ ] Los IDs generados se recuperan correctamente (si aplica).
- [ ] Un fallo a mitad de una operación compuesta no deja datos parciales.
- [ ] No hay credenciales en el código ni en ficheros versionados.
- [ ] `Connection`, `PreparedStatement` y `ResultSet` se cierran siempre.
- [ ] Las pruebas usan SQLite temporal y no dependen de un MySQL local.
- [ ] El comportamiento en SQLite y MySQL está probado o documentado.

## 11. Estado actual y pendientes

Hecho:

- Teoría de los bloques 02 y 03 con SQLite y MySQL.
- Scripts de esquema y datos para ambos gestores.
- Tareas Gradle de los ejemplos del bloque 02 y prueba JUnit de conexión.
- Copia de la práctica del RA1 dentro de `Práctica/`.
- Enunciado de ampliación `Caso_practico_Gasolinera_MySQL_Fase_1.md`.

Pendiente:

- Incorporar el driver JDBC al proyecto de la práctica.
- Diseñar y acordar la persistencia JDBC de clientes y pagos.
- Decidir el gestor por defecto y el alcance de la entrega.
- Añadir casos JDBC a `REGISTRO_PRUEBAS.md`.
- Registrar las pruebas realizadas y sus evidencias.
