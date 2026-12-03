package cl.duoc.tallerbicicletas.util;

import java.nio.file.Path;
import java.nio.file.Paths;

/**
 * Resuelve donde viven el archivo SQLite y la carpeta de imagenes.
 * <p>
 * Ambos quedan en la carpeta de instalacion de la aplicacion, sin usar rutas absolutas
 * propias del equipo donde se desarrollo:
 * <ul>
 *   <li>Instalada con jpackage: la carpeta del ejecutable (propiedad "jpackage.app-path").</li>
 *   <li>Desde el IDE o con Maven: la carpeta de trabajo del proyecto (propiedad "user.dir").</li>
 * </ul>
 */
public final class RutasApp {

    private static final String NOMBRE_BD = "deluxebikes.db";
    private static final String NOMBRE_CARPETA_MEDIA = "media";

    private static final Path CARPETA_INSTALACION = resolverCarpetaInstalacion();

    private RutasApp() {
    }

    /** @return carpeta de instalacion de la aplicacion. */
    public static Path carpetaInstalacion() {
        return CARPETA_INSTALACION;
    }

    /** @return ruta del archivo SQLite (junto al ejecutable). */
    public static Path archivoBaseDatos() {
        return CARPETA_INSTALACION.resolve(NOMBRE_BD);
    }

    /** @return carpeta "media", ubicada junto al archivo SQLite. */
    public static Path carpetaMedia() {
        return CARPETA_INSTALACION.resolve(NOMBRE_CARPETA_MEDIA);
    }

    private static Path resolverCarpetaInstalacion() {
        String rutaEjecutable = System.getProperty("jpackage.app-path");
        if (rutaEjecutable != null && !rutaEjecutable.isBlank()) {
            Path padre = Paths.get(rutaEjecutable).toAbsolutePath().getParent();
            if (padre != null) {
                return padre;
            }
        }
        return Paths.get(System.getProperty("user.dir")).toAbsolutePath();
    }
}
