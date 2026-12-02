# CONTEXT.md — Repositorio ADV2 (Acceso a Datos)

> Documento de contexto para personas y agentes que trabajen en este repositorio.
> Revisión: 25/11/2026.

## 1. Qué es este repositorio

Repositorio docente del módulo **Acceso a Datos** (2.º curso del ciclo DAM,
IES Luis Braille, Coslada). Reúne material de dos resultados de aprendizaje:

- **RA1 — Ficheros**: práctica de la gasolinera con persistencia CSV, examen
  de referencia sobre ficheros CSV y modelo de examen sobre JSON/ficheros
  binarios.
- **RA2 — JDBC**: ejemplos de conexión y sentencias SQL contra SQLite y MySQL
  usando la base de datos del Jardín Botánico, más el enunciado de una
  práctica de ampliación con MySQL.

No es un monorepo con una única aplicación: conviven varios proyectos Java
independientes, cada uno con su propio sistema de construcción o configuración
de IDE. 

El `README.md` de la raíz es meramente testimonial (solo contiene el título).

## 2. Estructura de carpetas

```text
ADV2/
├── README.md
├── .gitignore                          # auxiliares LaTeX y temporales
├── RA1 - Ficheros/
│   ├── Práctica 1 - GasolineraCSV/
│   │   ├── README.md                   # decisiones de diseño de la práctica
│   │   ├── REGISTRO_PRUEBAS.md         # casos de prueba manuales
│   │   ├── *.iml, .idea/               # proyecto IntelliJ
│   │   └── src/
│   │       ├── *.java                  # versión antigua sin paquete (legado)
│   │       └── main/java/es/dam/accesodatos/gasolinera/
│   ├── Examen_RA1_Solucion_Profesor/
│   └── Modelo de examen/
└── RA2 - JDBC/
    ├── Práctica/
    │   └── Caso_practico_Gasolinera_MySQL_Fase_1.md
    └── Teoría/
```


## 3. Convenciones del repositorio

- **Codificación**: UTF-8 (declarada en Gradle y en los `pom.xml`).
- **Persistencia**: en RA1 se usa una interfaz `Almacenamiento` con
  implementaciones intercambiables; la implementación activa es CSV.
- **Versiones de Java**: Java 21.
- **Ficheros ignorados**: auxiliares LaTeX en la raíz; `out/` y `data/` en la
  práctica; `.gradle/`, `build/`, `*.db`, `*.sqlite` y `*.sqlite3` en RA2.


## 4. Estado del árbol de trabajo (importante)

El repositorio tiene cambios pendientes de confirmar que afectan a las rutas:

- La antigua carpeta `RA2-JDBC/` aparece como borrada y su contenido se
  encuentra ahora en `RA2 - JDBC/` (sin confirmar en git).
- Los dos únicos ficheros que git seguía en la antigua carpeta raíz
  `Práctica 1 - GasolineraCSV/` (`AlmacenamientoJSON.java` y
  `TraductorCSVToJson.java`) figuran como borrados allí y existen sin
  confirmar en `RA1 - Ficheros/Práctica 1 - GasolineraCSV/`.

Antes de hacer limpieza o renombrados, conviene revisar `git status` y
confirmar la estructura final. No eliminar las soluciones de examen ni el
material del profesorado.

## 6. Puntos de entrada rápidos

| Objetivo | Cómo |
| --- | --- |
| Práctica gasolinera CSV | Abrir en IntelliJ y ejecutar `Main`. |
| Examen RA1 (CSV) | `mvn` o `javac`; clase `ExamenRA1`; datos en `datos/entrada`. |
| Modelo de examen B (JSON) | `mvn` o IDE; clase `ExamenRA1B`; datos en `datos/entrada`. |
| Ejemplos JDBC | `gradlew.bat runSqlite` (y tareas análogas) en `RA2 - JDBC/Teoría`. |
| Prueba JDBC | `gradlew.bat test` en `RA2 - JDBC/Teoría`. |
| Preparar SQLite | `python tools/preparar_sqlite.py` en `RA2 - JDBC/Teoría`. |
| Preparar MySQL | Ejecutar `sql/prepararMySQL.sql`, luego `sql/mysql/01-esquema.sql` y `02-datos.sql`. |
