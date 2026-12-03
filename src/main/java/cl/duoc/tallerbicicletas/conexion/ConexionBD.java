package cl.duoc.tallerbicicletas.conexion;

import cl.duoc.tallerbicicletas.util.RutasApp;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;

/**
 * Reune los datos de conexion a la base de datos y entrega conexiones.
 * Ninguna otra clase debe contener estos datos.
 * <p>
 * SQLite es una base de datos embebida en un archivo local: no hay servidor, por lo que
 * no existen usuario ni clave. La ruta del archivo la entrega {@link RutasApp}.
 */
public class ConexionBD {

    /** Controlador JDBC de SQLite (dependencia org.xerial:sqlite-jdbc del pom.xml). */
    private static final String DRIVER = "org.sqlite.JDBC";

    /** Prefijo de la URL JDBC; se le agrega la ruta del archivo .db. */
    private static final String PREFIJO_URL = "jdbc:sqlite:";

    /** Indica si ya se verifico que el archivo .db tiene sus tablas (se hace una vez por ejecucion). */
    private static boolean esquemaVerificado = false;

    private ConexionBD() {
    }

    /**
     * @return una conexion abierta a la base de datos, con las claves foraneas activadas.
     *         Si el archivo o las tablas no existen, se crean automaticamente.
     *         Quien la utiliza debe cerrarla.
     * @throws SQLException si no es posible conectarse.
     */
    public static Connection getConnection() throws SQLException {
        try {
            Class.forName(DRIVER);
        } catch (ClassNotFoundException e) {
            throw new SQLException("No se encontró el controlador JDBC de SQLite (" + DRIVER + ").", e);
        }

        Connection conexion = DriverManager.getConnection(PREFIJO_URL + RutasApp.archivoBaseDatos());
        try {
            // SQLite no valida las claves foraneas a menos que se pida en cada conexion.
            try (Statement sentencia = conexion.createStatement()) {
                sentencia.execute("PRAGMA foreign_keys = ON");
            }
            asegurarEsquema(conexion);
            return conexion;
        } catch (SQLException | RuntimeException e) {
            cerrar(conexion);
            throw e;
        }
    }

    /** Cierra la conexion sin lanzar excepciones (para usar en bloques finally o al fallar). */
    public static void cerrar(Connection conexion) {
        if (conexion != null) {
            try {
                conexion.close();
            } catch (SQLException e) {
                // Nada mas que hacer: el recurso ya no es utilizable.
            }
        }
    }

    private static synchronized void asegurarEsquema(Connection conexion) throws SQLException {
        if (!esquemaVerificado) {
            InicializadorBD.crearEsquema(conexion);
            esquemaVerificado = true;
        }
    }
}
