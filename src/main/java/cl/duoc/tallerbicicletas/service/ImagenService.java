package cl.duoc.tallerbicicletas.service;

import cl.duoc.tallerbicicletas.dao.ImagenDAO;
import cl.duoc.tallerbicicletas.dao.PersistenciaException;
import cl.duoc.tallerbicicletas.util.RutasApp;

import java.io.File;
import java.io.IOException;
import java.nio.file.DirectoryStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.Locale;
import java.util.Set;

/**
 * Administra los archivos de imagen de las bicicletas.
 * <p>
 * Cada imagen se copia a la carpeta media (junto al archivo SQLite) con el ID de la bicicleta
 * como nombre y conservando su extensión (ejemplo: 5.jpg). La referencia (solo el nombre)
 * se guarda en la base de datos mediante {@link ImagenDAO}.
 * <p>
 * Esta clase no usa JavaFX: devuelve {@link File} y es el controlador quien arma la imagen visual.
 */
public class ImagenService {

    private static final Set<String> EXTENSIONES_VALIDAS = Set.of("png", "jpg", "jpeg");

    private final ImagenDAO imagenDAO = new ImagenDAO();

    /**
     * Copia el archivo a la carpeta media como "&lt;id&gt;.&lt;extensión&gt;" y actualiza la referencia en la base.
     * Si la bicicleta ya tenía otra imagen con distinta extensión, el archivo anterior se elimina.
     */
    public void guardar(int id, File origen) throws PersistenciaException {
        String errorBase = "No se pudo guardar la imagen de la bicicleta " + id + ": ";
        if (id <= 0) {
            throw new PersistenciaException(errorBase + "la bicicleta no tiene identificador.");
        }
        if (origen == null || !origen.isFile()) {
            throw new PersistenciaException(errorBase + "el archivo seleccionado no existe.");
        }
        String extension = extensionDe(origen.getName());
        if (!EXTENSIONES_VALIDAS.contains(extension)) {
            throw new PersistenciaException(errorBase + "solo se aceptan imágenes png, jpg o jpeg.");
        }

        String nombreNuevo = id + "." + extension;
        Path carpeta = RutasApp.carpetaMedia();
        try {
            Files.createDirectories(carpeta);
            String nombreAnterior = imagenDAO.obtenerReferencia(id);

            Files.copy(origen.toPath(), carpeta.resolve(nombreNuevo), StandardCopyOption.REPLACE_EXISTING);
            imagenDAO.guardarReferencia(id, nombreNuevo);

            // Al reemplazar con otra extensión no debe quedar el archivo (ni la referencia) anterior.
            if (nombreAnterior != null && !nombreAnterior.equals(nombreNuevo)) {
                Files.deleteIfExists(carpeta.resolve(Paths.get(nombreAnterior).getFileName()));
            }
        } catch (IOException e) {
            throw new PersistenciaException(errorBase + e.getMessage(), e);
        }
    }

    /** @return el archivo de imagen de la bicicleta, o null si no tiene imagen o el archivo no existe. */
    public File obtener(int id) throws PersistenciaException {
        String nombre = imagenDAO.obtenerReferencia(id);
        if (nombre == null || nombre.isBlank()) {
            return null;
        }
        File archivo = RutasApp.carpetaMedia().resolve(Paths.get(nombre).getFileName()).toFile();
        return archivo.isFile() ? archivo : null;
    }

    /**
     * Elimina el/los archivos de imagen de la bicicleta (se llama después de eliminar el registro).
     *
     * @return true si no hubo problemas; false si algún archivo no pudo borrarse.
     */
    public boolean eliminar(int id) {
        Path carpeta = RutasApp.carpetaMedia();
        if (!Files.isDirectory(carpeta)) {
            return true;
        }
        boolean todoBien = true;
        // El patrón "<id>.*" no coincide con otros ids (por ejemplo, "5.*" no incluye "15.jpg").
        try (DirectoryStream<Path> archivos = Files.newDirectoryStream(carpeta, id + ".*")) {
            for (Path archivo : archivos) {
                try {
                    Files.deleteIfExists(archivo);
                } catch (IOException e) {
                    todoBien = false;
                }
            }
        } catch (IOException e) {
            return false;
        }
        return todoBien;
    }

    private static String extensionDe(String nombreArchivo) {
        int punto = nombreArchivo.lastIndexOf('.');
        return punto < 0 ? "" : nombreArchivo.substring(punto + 1).toLowerCase(Locale.ROOT);
    }
}
