package cl.duoc.tallerbicicletas.conexion;

import cl.duoc.tallerbicicletas.model.BicicletaElectrica;
import cl.duoc.tallerbicicletas.model.BicicletaMontanya;
import cl.duoc.tallerbicicletas.util.RutasApp;

import java.io.IOException;
import java.nio.file.Files;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.sql.Statement;

/**
 * Crea las tablas de la base de datos (y la carpeta media) cuando todavia no existen.
 * Es idempotente: ejecutarla varias veces no duplica ni borra datos.
 * <p>
 * El mismo esquema esta disponible como script en scripts/deluxebikes_sqlite.sql.
 */
public final class InicializadorBD {

    /** Identificadores del catalogo tipo_bicicleta. */
    public static final int ID_TIPO_ELECTRICA = 1;
    public static final int ID_TIPO_MONTANYA = 2;

    private static final String DDL_TIPO_BICICLETA = """
            CREATE TABLE IF NOT EXISTS tipo_bicicleta (
                id_tipo      INTEGER PRIMARY KEY,
                descripcion  TEXT    NOT NULL UNIQUE
            )
            """;

    private static final String DDL_BICICLETA = """
            CREATE TABLE IF NOT EXISTS bicicleta (
                id                   INTEGER PRIMARY KEY CHECK (id > 0),
                id_tipo              INTEGER NOT NULL,
                codigo               TEXT    NOT NULL UNIQUE CHECK (length(trim(codigo)) > 0),
                anio_fabricacion     INTEGER NOT NULL CHECK (anio_fabricacion BETWEEN 2000 AND 2026),
                peso                 REAL    NOT NULL CHECK (peso > 0),
                autonomia            INTEGER CHECK (autonomia IS NULL OR autonomia > 0),
                bateria_certificada  INTEGER CHECK (bateria_certificada IN (0, 1)),
                garantia_extendida   INTEGER CHECK (garantia_extendida IN (0, 1)),
                suspensiones         INTEGER CHECK (suspensiones IS NULL OR suspensiones >= 0),
                imagen               TEXT,
                FOREIGN KEY (id_tipo) REFERENCES tipo_bicicleta (id_tipo),
                CHECK (
                    (id_tipo = 1
                        AND autonomia IS NOT NULL
                        AND bateria_certificada IS NOT NULL
                        AND garantia_extendida IS NOT NULL
                        AND suspensiones IS NULL)
                    OR
                    (id_tipo = 2
                        AND suspensiones IS NOT NULL
                        AND autonomia IS NULL
                        AND bateria_certificada IS NULL
                        AND garantia_extendida IS NULL)
                )
            )
            """;

    private static final String SQL_INSERTAR_TIPO =
            "INSERT OR IGNORE INTO tipo_bicicleta (id_tipo, descripcion) VALUES (?, ?)";

    private InicializadorBD() {
    }

    /**
     * Crea la carpeta media, las tablas y el catalogo de tipos si no existen.
     * Lo invoca ConexionBD con la conexion recien abierta.
     */
    static void crearEsquema(Connection conexion) throws SQLException {
        try {
            Files.createDirectories(RutasApp.carpetaMedia());
        } catch (IOException e) {
            throw new SQLException("No se pudo crear la carpeta de imágenes " + RutasApp.carpetaMedia()
                    + ": " + e.getMessage(), e);
        }

        try (Statement sentencia = conexion.createStatement()) {
            sentencia.execute(DDL_TIPO_BICICLETA);
            sentencia.execute(DDL_BICICLETA);
        }

        try (PreparedStatement ps = conexion.prepareStatement(SQL_INSERTAR_TIPO)) {
            insertarTipo(ps, ID_TIPO_ELECTRICA, BicicletaElectrica.TIPO);
            insertarTipo(ps, ID_TIPO_MONTANYA, BicicletaMontanya.TIPO);
        }
    }

    private static void insertarTipo(PreparedStatement ps, int idTipo, String descripcion) throws SQLException {
        ps.setInt(1, idTipo);
        ps.setString(2, descripcion);
        ps.executeUpdate();
    }
}
