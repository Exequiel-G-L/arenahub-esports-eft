# ArenaHub Esports — carpeta 08

Esta carpeta guarda una etapa intermedia del proyecto de Evaluación Final Transversal DSY1102. Incluye los modelos de jugadores y torneos, las reglas de negocio, los repositorios, el acceso a MySQL y los recursos iniciales de la interfaz.

## Tecnologías

- Java 21
- JavaFX 21
- Maven
- MySQL 8

## Estado de esta versión

Esta etapa todavía no incluye `MainController`, requerido por `MainApp` para cargar la ventana principal. Por eso, esta carpeta no representa todavía la versión ejecutable completa. La interfaz y su controlador se incorporan en la etapa siguiente.

El código de búsqueda y conteo usa ciclos `for`, y la selección de tipos usa `switch` tradicional. Las búsquedas que no encuentran un registro devuelven `null`; quien las use debe comprobar ese resultado antes de ocuparlo.

## Base de datos

El archivo `database/schema.sql` crea la base `arenahub_db` y sus datos iniciales. Antes de ejecutarlo, verifica que no haya información importante con ese nombre, porque el script elimina y vuelve a crear la base. Si MySQL utiliza otras credenciales, ajusta `USUARIO` y `CLAVE` en `src/main/java/cl/arenahub/util/ConexionDB.java`.

## Compilación

Desde esta carpeta, ejecuta:

```text
mvn clean compile
```

En esta etapa la compilación queda pendiente de incorporar el controlador principal en la siguiente versión.

## Integrantes

- Exequiel Garcia
- Marcos
