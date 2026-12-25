package taller2pavanzada.dominio;

/** Tipos de movimiento que se registran en el historial de una cuenta. */
public enum TipoMovimiento {

    APERTURA("Apertura", true),
    DEPOSITO("Depósito", true),
    RETIRO("Retiro", false),
    INTERES("Interés", true);

    private final String etiqueta;
    private final boolean ingreso;

    TipoMovimiento(String etiqueta, boolean ingreso) {
        this.etiqueta = etiqueta;
        this.ingreso = ingreso;
    }

    public String etiqueta() {
        return etiqueta;
    }

    /** {@code true} si el movimiento suma al saldo. */
    public boolean esIngreso() {
        return ingreso;
    }

    @Override
    public String toString() {
        return etiqueta;
    }
}
