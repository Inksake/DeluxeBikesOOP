package cl.duoc.tallerbicicletas.dao;

import cl.duoc.tallerbicicletas.conexion.ConexionBD;
import cl.duoc.tallerbicicletas.conexion.InicializadorBD;
import cl.duoc.tallerbicicletas.model.Bicicleta;
import cl.duoc.tallerbicicletas.model.BicicletaElectrica;
import cl.duoc.tallerbicicletas.model.BicicletaMontanya;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;

/**
 * Implementación de {@link BicicletaDAO} sobre SQLite.
 * <p>
 * Reemplaza a la implementación basada en archivos: la interfaz BicicletaDAO no cambió,
 * por eso el controlador y la ventana funcionan igual sin tocar su código.
 * <p>
 * Todas las sentencias son PreparedStatement con un marcador "?" por cada valor
 * (no se concatena ningún dato en el SQL) y todos los recursos se cierran con try-with-resources.
 */
public class BicicletaDAOSqlite implements BicicletaDAO {

    private static final String SQL_SELECT_TODOS = """
            SELECT b.id, t.descripcion AS tipo, b.codigo, b.anio_fabricacion, b.peso,
                   b.autonomia, b.bateria_certificada, b.garantia_extendida, b.suspensiones
              FROM bicicleta b
              JOIN tipo_bicicleta t ON t.id_tipo = b.id_tipo
             ORDER BY b.id
            """;

    private static final String SQL_SIGUIENTE_ID = "SELECT COALESCE(MAX(id), 0) + 1 FROM bicicleta";

    private static final String SQL_INSERTAR = """
            INSERT INTO bicicleta (id, id_tipo, codigo, anio_fabricacion, peso,
                                   autonomia, bateria_certificada, garantia_extendida, suspensiones)
            VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)
            """;

    private static final String SQL_ACTUALIZAR = """
            UPDATE bicicleta
               SET id_tipo = ?, codigo = ?, anio_fabricacion = ?, peso = ?,
                   autonomia = ?, bateria_certificada = ?, garantia_extendida = ?, suspensiones = ?
             WHERE id = ?
            """;

    private static final String SQL_ELIMINAR = "DELETE FROM bicicleta WHERE id = ?";

    // ------------------------------------------------------------------ lectura

    @Override
    public List<Bicicleta> obtenerTodos() throws PersistenciaException {
        List<Bicicleta> bicicletas = new ArrayList<>();
        try (Connection conexion = ConexionBD.getConnection();
             PreparedStatement ps = conexion.prepareStatement(SQL_SELECT_TODOS);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                bicicletas.add(mapearFila(rs));
            }
        } catch (SQLException | IllegalArgumentException e) {
            throw new PersistenciaException("No se pudieron leer las bicicletas: " + detalle(e), e);
        }
        return bicicletas;
    }

    /** Convierte la fila actual en un objeto de su tipo (eléctrica o de montaña), con todos sus datos. */
    private Bicicleta mapearFila(ResultSet rs) throws SQLException {
        String tipo = rs.getString("tipo");
        String codigo = rs.getString("codigo");
        int anioFabricacion = rs.getInt("anio_fabricacion");
        double peso = rs.getDouble("peso");

        Bicicleta bicicleta;
        if (BicicletaElectrica.TIPO.equals(tipo)) {
            bicicleta = new BicicletaElectrica(codigo, anioFabricacion, peso,
                    rs.getInt("autonomia"),
                    rs.getInt("bateria_certificada") == 1,
                    rs.getInt("garantia_extendida") == 1);
        } else if (BicicletaMontanya.TIPO.equals(tipo)) {
            bicicleta = new BicicletaMontanya(codigo, anioFabricacion, peso, rs.getInt("suspensiones"));
        } else {
            throw new IllegalArgumentException("tipo desconocido en la base de datos: " + tipo);
        }
        bicicleta.setId(rs.getInt("id"));
        return bicicleta;
    }

    // ------------------------------------------------------------------ inserción

    @Override
    public void insertar(Bicicleta bicicleta) throws PersistenciaException {
        try (Connection conexion = ConexionBD.getConnection()) {
            conexion.setAutoCommit(false);
            try {
                // La aplicación asigna el ID único ANTES de insertar (nunca 0, nunca repetido).
                int nuevoId = obtenerSiguienteId(conexion);
                bicicleta.setId(nuevoId);

                try (PreparedStatement ps = conexion.prepareStatement(SQL_INSERTAR)) {
                    ps.setInt(1, nuevoId);
                    ps.setInt(2, idTipoDe(bicicleta));
                    ps.setString(3, bicicleta.getCodigo());
                    ps.setInt(4, bicicleta.getAnioFabricacion());
                    ps.setDouble(5, bicicleta.getPeso());
                    asignarDatosDelTipo(ps, bicicleta, 6);
                    verificarUnaFila(ps.executeUpdate());
                }
                conexion.commit();
            } catch (SQLException | RuntimeException e) {
                bicicleta.setId(0);
                conexion.rollback();
                throw e;
            }
        } catch (SQLException | IllegalArgumentException e) {
            throw new PersistenciaException("No se pudo insertar la bicicleta " + bicicleta.getCodigo()
                    + ": " + detalle(e), e);
        }
    }

    private int obtenerSiguienteId(Connection conexion) throws SQLException {
        try (PreparedStatement ps = conexion.prepareStatement(SQL_SIGUIENTE_ID);
             ResultSet rs = ps.executeQuery()) {
            rs.next();
            return rs.getInt(1);
        }
    }

    // ------------------------------------------------------------------ actualización

    @Override
    public void actualizar(Bicicleta bicicleta) throws PersistenciaException {
        if (bicicleta.getId() <= 0) {
            throw new PersistenciaException("No se pudo actualizar la bicicleta " + bicicleta.getCodigo()
                    + ": no tiene identificador.");
        }
        try (Connection conexion = ConexionBD.getConnection();
             PreparedStatement ps = conexion.prepareStatement(SQL_ACTUALIZAR)) {
            ps.setInt(1, idTipoDe(bicicleta));
            ps.setString(2, bicicleta.getCodigo());
            ps.setInt(3, bicicleta.getAnioFabricacion());
            ps.setDouble(4, bicicleta.getPeso());
            asignarDatosDelTipo(ps, bicicleta, 5);
            ps.setInt(9, bicicleta.getId());

            int filas = ps.executeUpdate();
            if (filas != 1) {
                throw new PersistenciaException("No se pudo actualizar la bicicleta " + bicicleta.getCodigo()
                        + ": no existe un registro con id " + bicicleta.getId() + ".");
            }
        } catch (SQLException | IllegalArgumentException e) {
            throw new PersistenciaException("No se pudo actualizar la bicicleta " + bicicleta.getCodigo()
                    + ": " + detalle(e), e);
        }
    }

    // ------------------------------------------------------------------ eliminación

    @Override
    public void eliminar(int id) throws PersistenciaException {
        try (Connection conexion = ConexionBD.getConnection();
             PreparedStatement ps = conexion.prepareStatement(SQL_ELIMINAR)) {
            ps.setInt(1, id);

            int filas = ps.executeUpdate();
            if (filas != 1) {
                throw new PersistenciaException("No se pudo eliminar la bicicleta con id " + id
                        + ": no existe ese registro.");
            }
        } catch (SQLException e) {
            throw new PersistenciaException("No se pudo eliminar la bicicleta con id " + id
                    + ": " + detalle(e), e);
        }
    }

    // ------------------------------------------------------------------ apoyo

    private static int idTipoDe(Bicicleta bicicleta) {
        if (bicicleta instanceof BicicletaElectrica) {
            return InicializadorBD.ID_TIPO_ELECTRICA;
        }
        if (bicicleta instanceof BicicletaMontanya) {
            return InicializadorBD.ID_TIPO_MONTANYA;
        }
        throw new IllegalArgumentException("tipo de bicicleta no soportado.");
    }

    /**
     * Asigna a partir de la posición indicada los 4 datos propios de cada tipo, en este orden:
     * autonomia, bateria_certificada, garantia_extendida, suspensiones.
     * Los que no corresponden al tipo se guardan como NULL.
     */
    private static void asignarDatosDelTipo(PreparedStatement ps, Bicicleta bicicleta, int posicion)
            throws SQLException {
        if (bicicleta instanceof BicicletaElectrica electrica) {
            ps.setInt(posicion, electrica.getAutonomia());
            ps.setInt(posicion + 1, electrica.isBateriaCertificada() ? 1 : 0);
            ps.setInt(posicion + 2, electrica.isGarantiaExtendida() ? 1 : 0);
            ps.setNull(posicion + 3, Types.INTEGER);
        } else if (bicicleta instanceof BicicletaMontanya montanya) {
            ps.setNull(posicion, Types.INTEGER);
            ps.setNull(posicion + 1, Types.INTEGER);
            ps.setNull(posicion + 2, Types.INTEGER);
            ps.setInt(posicion + 3, montanya.getSuspensiones());
        } else {
            throw new IllegalArgumentException("tipo de bicicleta no soportado.");
        }
    }

    private static void verificarUnaFila(int filasAfectadas) throws SQLException {
        if (filasAfectadas != 1) {
            throw new SQLException("se esperaba afectar 1 fila y se afectaron " + filasAfectadas + ".");
        }
    }

    /** Mensaje legible para el área de mensajes. */
    private static String detalle(Exception e) {
        String mensaje = e.getMessage() == null ? e.getClass().getSimpleName() : e.getMessage();
        if (mensaje.contains("UNIQUE constraint failed") && mensaje.contains("codigo")) {
            return "ya existe una bicicleta con ese código.";
        }
        return mensaje;
    }
}
