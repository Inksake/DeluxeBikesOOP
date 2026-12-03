# Cambios en archivos "protegidos" del proyecto base

El enunciado dice no modificar el modelo, `BicicletaDAO`, `PersistenciaException`, `Launcher`, `App` ni la vista,
pero a la vez exige imágenes, CSS y que el controlador asigne el DAO. Estos son **todos** los cambios hechos,
para poder explicarlos si el profesor pregunta.

| Archivo | ¿Se modificó? | Qué cambió y por qué |
|---|---|---|
| `model/*` | No | Sin cambios. |
| `dao/BicicletaDAO`, `dao/PersistenciaException` | No | Sin cambios: la interfaz se respeta tal cual. |
| `Launcher` | No | Sin cambios. |
| `App.java` | Sí (1 texto) | Solo el título de la ventana: «Deluxe Bikes — Registro de bicicletas». |
| `controller/MainController` | Sí (mínimo) | (1) `dao = new BicicletaDAOSqlite()` en la marca EP3. (2) Integración de imágenes: botón *Seleccionar imagen*, vista previa, guardar la imagen tras registrar/editar y borrarla tras eliminar. No contiene SQL ni datos de conexión. |
| `view/main-view.fxml` | Sí | Título «Deluxe Bikes», hoja CSS en archivo aparte, `styleClass` en vez de estilos en línea y sección de imagen (botón + vista previa). Se mantienen todos los `fx:id` y `onAction` originales. |
| `pom.xml` | Sí | Dependencia `sqlite-jdbc` (marca EP3) y copia de dependencias a `target/libs`. **Se corrigió además `<n>` por `<name>`**: el POM base traía una etiqueta inválida que Maven rechaza. |
| `bicicletas_sqlite.sql`, `scripts/*_mysql.sql`, `*_oracle.sql` del proyecto base | Eliminados | No se usan: el de SQLite del zip usa `codigo` como PK y no tiene `id`, lo que no calza con `BicicletaDAO` (usa `int id`) ni con la pauta (FK). Se diseñó `scripts/deluxebikes_sqlite.sql`. |

## Archivos nuevos
`BicicletaDAOSqlite`, `ImagenDAO`, `InicializadorBD`, `ImagenService`, `RutasApp`, `deluxebikes-sqlite.sql`,
`deluxe-bikes.css`, scripts de instalador y esta documentación.

## Detalle del controlador (qué métodos se tocaron)
- Campo `dao` y campo nuevo `imagenes` (`ImagenService`).
- `initialize`: se agrega un *listener* de selección de la tabla que muestra la imagen de la fila.
- `onRegistrar`: tras `dao.insertar` / `dao.actualizar` llama a `guardarImagenSeleccionada(id)`.
- `onEditar`: reinicia `imagenSeleccionada`.
- `onEliminar`: tras `dao.eliminar` llama a `imagenes.eliminar(id)`.
- Nuevos: `onSeleccionarImagen`, `guardarImagenSeleccionada`, `mostrarImagenDe`, `cargarImagen`, `mostrarResultado`.
- `limpiarFormulario`: limpia también la vista previa.
