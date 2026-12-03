package cl.duoc.tallerbicicletas.model;

/**
 * Datos comunes de todos los registros de tipo bicicleta.
 * <p>
 * El identificador (id) vale 0 mientras el registro no ha sido almacenado.
 * Los métodos set rechazan los datos inválidos con una IllegalArgumentException
 * cuyo mensaje explica el motivo.
 */
public abstract class Bicicleta {

    private int id;
    private String codigo;
    private int anioFabricacion;
    private double peso;

    protected Bicicleta(String codigo, int anioFabricacion, double peso) {
        setCodigo(codigo);
        setAnioFabricacion(anioFabricacion);
        setPeso(peso);
    }

    /** @return identificador (0 si aún no ha sido almacenado). */
    public int getId() {
        return id;
    }

    /** @param id identificador asignado al almacenar el registro (no negativo). */
    public void setId(int id) {
        if (id < 0) {
            throw new IllegalArgumentException("El identificador no puede ser negativo.");
        }
        this.id = id;
    }

    public String getCodigo() {
        return codigo;
    }

    public void setCodigo(String codigo) {
        if (codigo == null || codigo.isBlank()) {
            throw new IllegalArgumentException("El código no puede estar vacío.");
        }
        this.codigo = codigo.trim();
    }

    public int getAnioFabricacion() {
        return anioFabricacion;
    }

    public void setAnioFabricacion(int anioFabricacion) {
        if (anioFabricacion < 2000 || anioFabricacion > 2026) {
            throw new IllegalArgumentException("El año de fabricación debe estar entre 2000 y 2026.");
        }
        this.anioFabricacion = anioFabricacion;
    }

    public double getPeso() {
        return peso;
    }

    public void setPeso(double peso) {
        if (peso <= 0) {
            throw new IllegalArgumentException("El peso debe ser mayor que cero.");
        }
        this.peso = peso;
    }

    /** @return tipo del registro: "Bicicleta Eléctrica" o "Bicicleta de Montaña". */
    public abstract String getTipo();

    /** @return costo de mantención, en pesos. */
    public abstract double calcularCostoMantencion();
}
