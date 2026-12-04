# Deluxe Bikes — Registro de bicicletas (DSY1102 · Evaluación Parcial 3)

Aplicación de escritorio JavaFX (MVC + DAO) que guarda sus datos en SQLite, con imágenes por bicicleta, diseño CSS propio e instalador para Windows.

Autores: Ignacio Ramos y Rafael Briceño

---

## 🚀 Descarga directa del instalador (Windows)

Para instalar y probar el sistema sin compilar el código fuente:

👉 **[Descargar instalador oficial (v1.0)](https://github.com/Inksake/DeluxeBikesOOP/releases/tag/v1.0)**  
*(O descarga directa del binario: **[DeluxeBikes-Instalador.exe](https://github.com/Inksake/DeluxeBikesOOP/releases/download/v1.0/DeluxeBikes-Instalador.exe)**)*

> **Requisito para ejecutar:** El equipo destino debe tener **Java 21 instalado** en el sistema (con `javaw` en el PATH) para que el lanzador inicie la aplicación.

---

## Requisitos de desarrollo
- JDK 21 y Maven (IntelliJ IDEA Community ya incluye Maven).
- No requiere servidor de base de datos externo: SQLite gestiona un archivo local (`deluxebikes.db`).

## Ejecutar desde IntelliJ IDEA
1. `File ▸ Open` y seleccionar la carpeta raíz del proyecto (donde reside `pom.xml`).
2. `Maven ▸ Reload All Maven Projects` (descarga las dependencias de JavaFX y `sqlite-jdbc`).
3. Ejecutar la clase principal `cl.duoc.tallerbicicletas.Launcher` (o mediante el comando `mvn javafx:run`).

En el primer arranque se generan automáticamente el archivo `deluxebikes.db` y el directorio `media/` en la raíz de ejecución. Al ejecutarse desde la versión instalada, estos se crean junto a los archivos del programa.

## Estructura del proyecto
- `pom.xml`: gestión de dependencias (JavaFX 21, `sqlite-jdbc 3.46.1.3`) y empaquetado de librerías en `target/libs`.
- `DeluxeBikes.bat`: script lanzador para Windows que invoca `Launcher` resolviendo el *classpath* junto con `libs/*`.
- `scripts/`
  - `deluxebikes_sqlite.sql`: script DDL con el esquema relacional, restricciones `CHECK` y catálogo inicial.
  - `crear_instalador_windows.bat`: script de referencia para empaquetado con `jpackage`.
  - `crear_app_image_linux.sh`: script para generación de imagen portable en entornos Linux.
- `target/Instalador/`
  - `Instalador.iss`: script de Inno Setup con la configuración de empaquetado, icono y accesos directos.
  - `DeluxeBikes-Instalador.exe`: instalador generado listo para distribución.
- `docs/`: documentación de soporte (`CAMBIOS_ARCHIVOS_PROTEGIDOS.md`, `PLAN_DE_PRUEBAS.md`, `GUIA_DEFENSA.md`).
- `src/main/java/cl/duoc/tallerbicicletas/`
  - `Launcher`, `App`: puntos de entrada y configuración de la ventana principal.
  - `model/`: clases de dominio (`Bicicleta`, `BicicletaElectrica`, `BicicletaMontanya`, `ConGarantiaExtendida`).
  - `dao/`
    - `BicicletaDAO`, `PersistenciaException`: interfaces y excepciones base.
    - `BicicletaDAOSqlite`: implementación de persistencia completa sobre SQLite con `PreparedStatement`.
    - `ImagenDAO`: gestión de referencias fotográficas en base de datos.
  - `conexion/`
    - `ConexionBD`: administración de la conexión JDBC (`jdbc:sqlite:...`).
    - `InicializadorBD`: verificación y creación automática de esquema DDL, carpetas y datos base.
  - `service/ImagenService`: almacenamiento y limpieza de archivos físicos en `media/`.
  - `util/RutasApp`: resolución dinámica de rutas de base de datos e imágenes según el contexto de ejecución.
  - `controller/MainController`: controlador JavaFX (patrón MVC), eventos de formulario, tabla y previsualización.
- `src/main/resources/cl/duoc/tallerbicicletas/`
  - `view/main-view.fxml`: vista declarativa de la interfaz.
  - `css/deluxe-bikes.css`: estilos visuales personalizados.

## Instalador para Windows (Inno Setup)

### Integración y arquitectura
Para evitar dependencias externas como WiX Toolset en el entorno local, la distribución para Windows se integró utilizando **Inno Setup** junto a un lanzador por lotes:
1. **Compilación de artefactos:** Maven genera el ejecutable `deluxebikes-1.0.jar` y copia las dependencias en `target/libs/`.
2. **Lanzador de ejecución:** Se configuró `DeluxeBikes.bat`, el cual llama a `javaw` pasando el archivo principal y el comodín de librerías (`libs/*`) para evitar fallos de inicialización de módulos JavaFX.
3. **Empaquetado:** El script `Instalador.iss` compila el instalador en modo de usuario (`PrivilegesRequired=lowest`), vincula el icono `DeluxeBikes.ico`, genera accesos directos en el menú de inicio y escritorio, y deposita el ejecutable resultante en `target/Instalador/DeluxeBikes-Instalador.exe`.

### Requisitos para instalación y ejecución
- **Sistema operativo:** Windows 10 / 11 (64-bit).
- **Entorno de ejecución:** Java Runtime Environment (JRE) o JDK 21 instalado en el sistema.
- **Permisos:** La instalación corre a nivel de usuario, garantizando permisos de lectura y escritura para la persistencia del archivo `.db` y la subida de imágenes a `media/`.

## Verificaciones realizadas
- Compilación completa bajo Java 21 sin advertencias de tipos en los módulos DAO y servicios.
- Validación de operaciones CRUD, integridad referencial y restricciones `CHECK` en SQLite.
- Copia y eliminación física controlada de archivos mediante `ImagenService`.
- Verificación de ejecución del instalador y persistencia de datos tras reinicio de la aplicación.
