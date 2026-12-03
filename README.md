# Deluxe Bikes — Registro de bicicletas (DSY1102 · Evaluación Parcial 3)

Aplicación de escritorio JavaFX (MVC + DAO) que guarda sus datos en **SQLite**, con imágenes por bicicleta,
diseño CSS propio e instalador para Windows.

**Autores:** Ignacio Ramos y Rafael Briceño

## Requisitos
- JDK 21 y Maven (IntelliJ IDEA Community ya trae Maven).
- No hay que instalar ningún servidor de base de datos: SQLite es un archivo local.

## Ejecutar desde IntelliJ
1. *File ▸ Open* y elegir la carpeta del proyecto (donde está `pom.xml`).
2. *Maven ▸ Reload All Maven Projects* (descarga JavaFX y `sqlite-jdbc`).
3. Ejecutar la clase `cl.duoc.tallerbicicletas.Launcher` (o `mvn javafx:run`).

Al primer inicio se crean solos `deluxebikes.db` y la carpeta `media/` en la carpeta del proyecto
(`user.dir`). Una vez instalada, quedan junto al ejecutable (`jpackage.app-path`).

## Estructura
```
pom.xml                              dependencias: JavaFX 21, sqlite-jdbc 3.46.1.3, copia de libs
scripts/
  deluxebikes_sqlite.sql             esquema de la base (la app ejecuta lo mismo automáticamente)
  crear_instalador_windows.bat       genera el instalador .exe (jpackage)
  crear_app_image_linux.sh           versión portable para probar el empaquetado en Linux
docs/                                cambios en archivos protegidos, plan de pruebas, guía de defensa
src/main/java/cl/duoc/tallerbicicletas/
  Launcher, App                      inicio (App: solo cambió el título)
  model/                             SIN CAMBIOS: Bicicleta, BicicletaElectrica, BicicletaMontanya, ConGarantiaExtendida
  dao/
    BicicletaDAO                     SIN CAMBIOS (interfaz)
    PersistenciaException            SIN CAMBIOS
    BicicletaDAOSqlite               NUEVA: implementa BicicletaDAO con SQLite
    ImagenDAO                        NUEVA: referencia de la imagen (columna imagen)
  conexion/
    ConexionBD                       COMPLETADA: URL, controlador, getConnection()/cerrar()
    InicializadorBD                  NUEVA: crea .db, media/, tablas y catálogo si no existen
  service/ImagenService              NUEVA: copia/borra archivos en media/ y guarda la referencia
  util/RutasApp                      NUEVA: ruta del .db y de media/ desde la carpeta de instalación
  controller/MainController          dao asignado + integración de imágenes
src/main/resources/cl/duoc/tallerbicicletas/
  view/main-view.fxml                título, estilos y sección de imagen
  css/deluxe-bikes.css               hoja de estilos (archivo aparte)
```

## Instalador para Windows
Se genera **en un equipo con Windows** (jpackage no compila de forma cruzada):
1. Instalar JDK 21 y [WiX Toolset](https://wixtoolset.org/) (versión que admita tu JDK; con JDK 21 funciona WiX 3.x).
2. Ejecutar `scripts\crear_instalador_windows.bat`. El `.exe` queda en `target\instalador`.

Se usa `--win-per-user-install`: instala en `%LOCALAPPDATA%\DeluxeBikes`, carpeta donde el usuario sí puede
escribir, así `deluxebikes.db` y `media\` se crean y persisten sin permisos de administrador.

Desde Linux Mint se puede probar el empaquetado con `scripts/crear_app_image_linux.sh` (carpeta portable).

## Qué se verificó antes de entregar (y qué no)
- Todo el código compila (Java 21) contra stubs de JavaFX: sin errores de tipos ni de sintaxis.
- El esquema SQL y las 5 sentencias del DAO se ejecutaron en SQLite: CRUD, ids, `CHECK` y claves foráneas.
- `RutasApp` e `ImagenService.eliminar` se ejecutaron: ruta con y sin `jpackage.app-path`, y borrado de `<id>.*`.
- **No** se pudo ejecutar con JavaFX real ni con `sqlite-jdbc` (sin internet en el entorno de desarrollo).
  Por eso la primera compilación con Maven y la prueba visual de la ventana son lo primero que hay que hacer.
