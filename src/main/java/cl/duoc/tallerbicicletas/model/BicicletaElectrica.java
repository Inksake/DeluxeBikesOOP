package cl.duoc.tallerbicicletas.model;

/**
 * Bicicleta Eléctrica.
 * <p>
 * Costo de mantención: base de $45.000; si la batería no está certificada, se incrementa en un 25%.
 */
public class BicicletaElectrica extends Bicicleta implements ConGarantiaExtendida {

    public static final String TIPO = "Bicicleta Eléctrica";
    private static final double COSTO_BASE = 45000;
    private static final double RECARGO = 0.25;

    private int autonomia;
    private boolean bateriaCertificada;
    private boolean garantiaExtendida;

    public BicicletaElectrica(String codigo, int anioFabricacion, double peso, int autonomia, boolean bateriaCertificada, boolean garantiaExtendida) {
        super(codigo, anioFabricacion, peso);
        setAutonomia(autonomia);
        this.bateriaCertificada = bateriaCertificada;
        this.garantiaExtendida = garantiaExtendida;
    }

    public int getAutonomia() {
        return autonomia;
    }

    public void setAutonomia(int autonomia) {
        if (autonomia <= 0) {
            throw new IllegalArgumentException("La autonomía debe ser mayor que cero.");
        }
        this.autonomia = autonomia;
    }

    public boolean isBateriaCertificada() {
        return bateriaCertificada;
    }

    public void setBateriaCertificada(boolean bateriaCertificada) {
        this.bateriaCertificada = bateriaCertificada;
    }

    @Override
    public boolean isGarantiaExtendida() {
        return garantiaExtendida;
    }

    @Override
    public void setGarantiaExtendida(boolean garantiaExtendida) {
        this.garantiaExtendida = garantiaExtendida;
    }

    @Override
    public String getTipo() {
        return TIPO;
    }

    @Override
    public double calcularCostoMantencion() {
        double costo = COSTO_BASE;
        if (!bateriaCertificada) {
            costo += COSTO_BASE * RECARGO;
        }
        return costo;
    }
}
