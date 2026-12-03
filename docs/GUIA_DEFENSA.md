# Guía de defensa oral — Deluxe Bikes

Respuestas cortas para las preguntas más probables, agrupadas por indicador de la pauta.

## IE 3.1 — Dependencia del conector
**1. ¿Qué es `sqlite-jdbc` y por qué va en el `pom.xml`?**
Es el controlador JDBC de SQLite: el puente entre las clases `java.sql` (`Connection`, `PreparedStatement`…) y el motor SQLite. Con Maven queda declarado con su versión (3.46.1.3) y disponible en el classpath; ya incluye el controlador `org.sqlite.JDBC` y la librería nativa, así que no se instala ningún servidor.

## IE 3.2 — Esquema y conexión
**2. ¿Cómo se diseñó el esquema?**
Dos tablas: `tipo_bicicleta` (catálogo) y `bicicleta` (una fila por objeto), con `id` como clave primaria, `id_tipo` como clave foránea, `codigo` único y `CHECK` que repiten las reglas del modelo (año 2000–2026, peso > 0, autonomía > 0, suspensiones ≥ 0) y exigen que los datos del tipo correcto estén presentes (eléctrica: autonomía, batería y garantía; montaña: suspensiones). Los booleanos son 0/1.

**3. ¿Por qué una sola tabla para las dos subclases?**
Es la estrategia «tabla única» para herencia: evita joins al leer, y las columnas propias de cada tipo quedan en NULL cuando no aplican; los `CHECK` garantizan que no se mezclen.

**4. ¿Qué hace `ConexionBD`?**
Centraliza el controlador y la URL; `getConnection()` abre la conexión, activa `PRAGMA foreign_keys = ON` (SQLite no valida claves foráneas si no se pide) y, la primera vez, ejecuta `InicializadorBD`. `cerrar()` cierra sin lanzar excepción. Quien usa la conexión la cierra con *try-with-resources*.

**5. ¿Cómo se crea la base automáticamente?**
`InicializadorBD.crearEsquema` crea la carpeta `media/`, las tablas con `CREATE TABLE IF NOT EXISTS` y el catálogo con `INSERT OR IGNORE`; es idempotente. SQLite crea el archivo `.db` al conectarse.

**6. ¿Cómo se evita una ruta absoluta del equipo?**
`RutasApp` toma la carpeta del ejecutable (`jpackage.app-path`) cuando está instalada, y la carpeta de trabajo (`user.dir`) cuando se corre desde el IDE. El `.db` y `media/` quedan ahí.

## IE 3.3 — Operaciones con sentencias parametrizadas
**7. ¿Por qué `PreparedStatement` y no concatenar?**
Evita la inyección SQL (los valores nunca se interpretan como SQL), maneja los tipos y `NULL` correctamente y permite que el motor reutilice la sentencia. Cada valor tiene su `?`.

**8. ¿Cómo se cierran los recursos?**
Con *try-with-resources* en `Connection`, `PreparedStatement` y `ResultSet`: se cierran solos aunque haya excepción.

**9. ¿Cómo se convierte una fila en objeto?**
`obtenerTodos` hace un `JOIN` con `tipo_bicicleta` y `mapearFila` crea `BicicletaElectrica` o `BicicletaMontanya` según la descripción del tipo, le asigna todos sus atributos y el `id`. La tabla recibe una `List<Bicicleta>` polimórfica.

**10. ¿Cómo se asigna el ID?**
La aplicación lo asigna antes de insertar: dentro de una transacción lee `MAX(id)+1`, lo pone en el objeto con `setId` y recién ahí hace el `INSERT`. La clave primaria y el `CHECK (id > 0)` impiden el 0 y los repetidos.

**11. ¿Por qué se verifica el número de filas afectadas?**
En `UPDATE` y `DELETE` se exige exactamente 1: si es 0, el registro no existía y se lanza `PersistenciaException` en vez de informar un éxito falso.

## IE 3.4 — Migración del DAO
**12. ¿Qué cambió al pasar de archivos a base de datos?**
Solo se escribió una clase nueva que implementa `BicicletaDAO` y se asignó en el controlador. La interfaz no cambió, por lo que el controlador y la vista siguen sin saber cómo se guardan los datos (bajo acoplamiento: dependen de la interfaz, no de la implementación).

**13. Archivo vs. base de datos: cohesión y mantenibilidad.**
La implementación de archivo mezclaba formato, lectura y escritura; la de base de datos delega integridad en el motor (claves, `CHECK`, unicidad), permite consultas y actualizaciones por registro sin reescribir todo, y es más fácil de mantener y de escalar.

## IE 3.5 — Integración con la interfaz
**14. ¿Cómo se carga la tabla al iniciar?**
`initialize` llama a `cargarTabla`, que ejecuta `dao.obtenerTodos()`, lo convierte en `ObservableList` y lo asigna con `tabla.setItems`. Si falla, `PersistenciaException` se muestra en el área de mensajes y la app sigue.

**15. ¿Cómo se refleja un registro o eliminación al instante?**
Después de cada `insertar`, `actualizar` o `eliminar` el controlador vuelve a llamar a `cargarTabla`, así la tabla siempre muestra el estado real de la base.

**16. ¿Cómo funcionan las imágenes?**
Al elegir un archivo se muestra la vista previa; al guardar, `ImagenService` copia el archivo a `media/<id>.<ext>` y `ImagenDAO` guarda solo el nombre en la columna `imagen`. Al reemplazar se borra el archivo anterior y al eliminar la bicicleta se borra su imagen. Se guarda el nombre y no el binario para mantener la base liviana.

**17. ¿Por qué `--win-per-user-install` y por qué `Launcher` es la clase principal?**
Instala en `%LOCALAPPDATA%`, donde el usuario puede escribir (ahí quedan la base y `media`). `Launcher` no extiende `Application`, lo que evita el aviso de módulos de JavaFX al ejecutar con las librerías en el classpath.
