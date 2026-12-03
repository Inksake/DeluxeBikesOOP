package cl.duoc.tallerbicicletas.dao;

import cl.duoc.tallerbicicletas.conexion.ConexionBD;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Types;

/**
 * Guarda y consulta la referencia a la imagen de cada bicicleta (columna "imagen" de la tabla bicicleta).
 * <p>
 * En SQLite se almacena solo el nombre del archivo (por ejemplo "5.jpg"), nunca la imagen como dato binario.
 * El archivo en sí vive en la carpeta media (ver ImagenService).
 */
public class ImagenDAO {

    private static final String SQL_ACTUALIZAR_REFERENCIA = "UPDATE bicicleta SET imagen = ? WHERE id = ?";
    private static final String SQL_OBTENER_REFERENCIA = "SELECT imagen FROM bicicleta WHERE id = ?";

    /**
     * @param id            identificador de la bicicleta.
     * @param nombreArchivo nombre del archivo de imagen, o null para quitar la referencia.
     */
    public void guardarReferencia(int id, String nombreArchivo) throws PersistenciaException {
        try (Connection conexion = ConexionBD.getConnection();
             PreparedStatement ps = conexion.prepareStatement(SQL_ACTUALIZAR_REFERENCIA)) {
            if (nombreArchivo == null) {
                ps.setNull(1, Types.VARCHAR);
            } else {
                ps.setString(1, nombreArchivo);
            }
            ps.setInt(2, id);

            int filas = ps.executeUpdate();
            if (filas != 1) {
                throw new PersistenciaException("No se pudo guardar la referencia de la imagen: "
                        + "no existe una bicicleta con id " + id + ".");
            }
        } catch (SQLException e) {
            throw new PersistenciaException("No se pudo guardar la referencia de la imagen de la bicicleta "
                    + id + ": " + e.getMessage(), e);
        }
    }

    /** @return nombre del archivo de imagen de la bicicleta, o null si no tiene. */
    public String obtenerReferencia(int id) throws PersistenciaException {
        try (Connection conexion = ConexionBD.getConnection();
             PreparedStatement ps = conexion.prepareStatement(SQL_OBTENER_REFERENCIA)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getString("imagen") : null;
            }
        } catch (SQLException e) {
            throw new PersistenciaException("No se pudo leer la referencia de la imagen de la bicicleta "
                    + id + ": " + e.getMessage(), e);
        }
    }
}
