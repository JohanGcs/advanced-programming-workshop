package taller2pavanzada.dominio;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.util.Objects;

/**
 * Tasa de interés anual expresada en porcentaje (por ejemplo {@code 4.5} significa 4,5 % anual).
 * El interés mensual se calcula como {@code saldo × tasa / 1200}, igual que en el TDA original.
 */
public record TasaInteres(BigDecimal porcentajeAnual) implements Comparable<TasaInteres> {

    public static final BigDecimal MINIMO = BigDecimal.ZERO;
    public static final BigDecimal MAXIMO = new BigDecimal("30");
    public static final int DECIMALES = 2;

    private static final BigDecimal DIVISOR_MENSUAL = new BigDecimal("1200");

    public TasaInteres {
        if (porcentajeAnual == null) {
            throw new ValidacionException("Ingresa una tasa anual.");
        }
        if (porcentajeAnual.compareTo(MINIMO) < 0 || porcentajeAnual.compareTo(MAXIMO) > 0) {
            throw new ValidacionException("La tasa anual debe estar entre "
                    + formatearPorcentaje(MINIMO) + " y " + formatearPorcentaje(MAXIMO) + ".");
        }
        if (porcentajeAnual.stripTrailingZeros().scale() > DECIMALES) {
            throw new ValidacionException("La tasa admite como máximo dos decimales.");
        }
        porcentajeAnual = porcentajeAnual.setScale(DECIMALES, RoundingMode.UNNECESSARY);
    }

    public static TasaInteres de(String porcentajeAnual) {
        return new TasaInteres(new BigDecimal(porcentajeAnual));
    }

    /** Interés de un mes sobre el saldo dado, redondeado a centavos. No modifica nada. */
    public BigDecimal interesMensualSobre(BigDecimal saldo) {
        Objects.requireNonNull(saldo, "saldo");
        return saldo.multiply(porcentajeAnual).divide(DIVISOR_MENSUAL, Dinero.ESCALA, Dinero.REDONDEO);
    }

    public boolean esCero() {
        return porcentajeAnual.signum() == 0;
    }

    /** Por ejemplo {@code 4,50 %}. */
    public String formatear() {
        return formatearPorcentaje(porcentajeAnual);
    }

    /** Por ejemplo {@code 4,5}; útil para prellenar campos de texto. */
    public String formatearSinSimbolo() {
        DecimalFormat formato = new DecimalFormat("0.##", DecimalFormatSymbols.getInstance(Dinero.LOCALE));
        return formato.format(porcentajeAnual);
    }

    private static String formatearPorcentaje(BigDecimal valor) {
        DecimalFormat formato = new DecimalFormat("0.00", DecimalFormatSymbols.getInstance(Dinero.LOCALE));
        return formato.format(valor) + " %";
    }

    @Override
    public int compareTo(TasaInteres otra) {
        return porcentajeAnual.compareTo(otra.porcentajeAnual);
    }

    @Override
    public String toString() {
        return formatear();
    }
}
