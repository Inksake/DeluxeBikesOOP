package cl.duoc.tallerbicicletas.model;

/**
 * Bicicleta de Montaña.
 * <p>
 * Costo de mantención: base de $30.000; si tiene más de una suspensión, se incrementa en un 15%.
 */
public class BicicletaMontanya extends Bicicleta {

    public static final String TIPO = "Bicicleta de Montaña";
    private static final double COSTO_BASE = 30000;
    private static final double RECARGO = 0.15;

    private int suspensiones;

    public BicicletaMontanya(String codigo, int anioFabricacion, double peso, int suspensiones) {
        super(codigo, anioFabricacion, peso);
        setSuspensiones(suspensiones);
    }

    public int getSuspensiones() {
        return suspensiones;
    }

    public void setSuspensiones(int suspensiones) {
        if (suspensiones < 0) {
            throw new IllegalArgumentException("Las suspensiones no pueden ser negativas.");
        }
        this.suspensiones = suspensiones;
    }

    @Override
    public String getTipo() {
        return TIPO;
    }

    @Override
    public double calcularCostoMantencion() {
        double costo = COSTO_BASE;
        if (suspensiones > 1) {
            costo += COSTO_BASE * RECARGO;
        }
        return costo;
    }
}
