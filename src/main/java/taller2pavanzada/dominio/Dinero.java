package taller2pavanzada.dominio;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.text.NumberFormat;
import java.util.Locale;
import java.util.Objects;

/**
 * Reglas comunes para manejar dinero con {@link BigDecimal}: dos decimales, redondeo bancario
 * ({@link RoundingMode#HALF_EVEN}) y formato de pesos colombianos.
 */
public final class Dinero {

    public static final int ESCALA = 2;
    public static final RoundingMode REDONDEO = RoundingMode.HALF_EVEN;
    public static final BigDecimal CERO = BigDecimal.ZERO.setScale(ESCALA);
    /** Límite superior para cualquier saldo o monto; evita cifras absurdas por errores de digitación. */
    public static final BigDecimal MAXIMO = new BigDecimal("999999999999.99");
    public static final Locale LOCALE = Locale.forLanguageTag("es-CO");

    private static final BigDecimal MIL = new BigDecimal("1000");
    private static final BigDecimal MILLON = new BigDecimal("1000000");
    private static final BigDecimal MIL_MILLONES = new BigDecimal("1000000000");

    private Dinero() {
    }

    /** Lleva el valor a dos decimales con redondeo bancario. */
    public static BigDecimal normalizar(BigDecimal valor) {
        return Objects.requireNonNull(valor, "valor").setScale(ESCALA, REDONDEO);
    }

    /** Valida un monto de operación (depósito, retiro, aporte): mayor que cero y con máximo dos decimales. */
    public static BigDecimal validarMontoPositivo(BigDecimal monto) {
        validarFormato(monto);
        if (monto.signum() <= 0) {
            throw new ValidacionException("El monto debe ser mayor que cero.");
        }
        return normalizar(monto);
    }

    /** Valida un saldo o aporte opcional: cero o positivo y con máximo dos decimales. */
    public static BigDecimal validarMontoNoNegativo(BigDecimal monto) {
        validarFormato(monto);
        if (monto.signum() < 0) {
            throw new ValidacionException("El monto no puede ser negativo.");
        }
        return normalizar(monto);
    }

    private static void validarFormato(BigDecimal monto) {
        if (monto == null) {
            throw new ValidacionException("Ingresa un monto.");
        }
        if (monto.stripTrailingZeros().scale() > ESCALA) {
            throw new ValidacionException("El monto admite como máximo dos decimales.");
        }
        if (monto.abs().compareTo(MAXIMO) > 0) {
            throw new ValidacionException("El monto supera el máximo permitido (" + formatear(MAXIMO) + ").");
        }
    }

    /** Formato completo, por ejemplo {@code $ 200.000,00}. */
    public static String formatear(BigDecimal valor) {
        NumberFormat formato = NumberFormat.getCurrencyInstance(LOCALE);
        formato.setMinimumFractionDigits(ESCALA);
        formato.setMaximumFractionDigits(ESCALA);
        formato.setRoundingMode(REDONDEO);
        return formato.format(valor).replace('\u00A0', ' ');
    }

    /** Número sin símbolo de moneda, por ejemplo {@code 200.000,00}; útil para prellenar campos. */
    public static String formatearSinSimbolo(BigDecimal valor) {
        DecimalFormat formato = new DecimalFormat("#,##0.00", DecimalFormatSymbols.getInstance(LOCALE));
        formato.setRoundingMode(REDONDEO);
        return formato.format(valor);
    }

    /** Formato abreviado para ejes de gráficas, por ejemplo {@code $ 1,2 M} o {@code $ 350 mil}. */
    public static String formatearCompacto(BigDecimal valor) {
        BigDecimal absoluto = valor.abs();
        String signo = valor.signum() < 0 ? "-" : "";
        DecimalFormat formato = new DecimalFormat("#,##0.#", DecimalFormatSymbols.getInstance(LOCALE));
        formato.setRoundingMode(RoundingMode.HALF_UP);
        if (absoluto.compareTo(MIL_MILLONES) >= 0) {
            return signo + "$ " + formato.format(absoluto.divide(MIL_MILLONES)) + " mil M";
        }
        if (absoluto.compareTo(MILLON) >= 0) {
            return signo + "$ " + formato.format(absoluto.divide(MILLON)) + " M";
        }
        if (absoluto.compareTo(MIL) >= 0) {
            return signo + "$ " + formato.format(absoluto.divide(MIL)) + " mil";
        }
        return signo + "$ " + formato.format(absoluto);
    }

    /** Texto en formato numérico estándar para archivos (punto decimal, sin separador de miles). */
    public static String aTextoPlano(BigDecimal valor) {
        return normalizar(valor).toPlainString();
    }
}
