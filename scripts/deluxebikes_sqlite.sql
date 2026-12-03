-- =====================================================================
-- Deluxe Bikes - Base de datos (SQLite)
-- Esquema relacional derivado del modelo orientado a objetos:
--   tipo_bicicleta  -> catalogo de tipos (Electrica / Montana)
--   bicicleta       -> una fila por objeto Bicicleta (BicicletaElectrica o BicicletaMontanya)
--
-- La aplicacion ejecuta estas mismas sentencias automaticamente (clase InicializadorBD)
-- cuando el archivo deluxebikes.db o sus tablas no existen; este script queda como
-- respaldo para revisar el esquema o crear la base a mano:
--     sqlite3 deluxebikes.db < scripts/deluxebikes_sqlite.sql
-- =====================================================================

PRAGMA foreign_keys = ON;

-- Catalogo de tipos
CREATE TABLE IF NOT EXISTS tipo_bicicleta (
    id_tipo      INTEGER PRIMARY KEY,
    descripcion  TEXT    NOT NULL UNIQUE
);

-- Registros.
-- autonomia, bateria_certificada y garantia_extendida se usan solo en Bicicleta Electrica;
-- suspensiones se usa solo en Bicicleta de Montana. Los booleanos se guardan como 1 (si) o 0 (no).
-- El id lo asigna la aplicacion antes de insertar (nunca 0, nunca repetido).
-- imagen guarda solo el nombre del archivo en la carpeta media (ej. 5.jpg), no la imagen.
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
);

-- Datos iniciales (catalogo)
INSERT OR IGNORE INTO tipo_bicicleta (id_tipo, descripcion) VALUES (1, 'Bicicleta Eléctrica');
INSERT OR IGNORE INTO tipo_bicicleta (id_tipo, descripcion) VALUES (2, 'Bicicleta de Montaña');
