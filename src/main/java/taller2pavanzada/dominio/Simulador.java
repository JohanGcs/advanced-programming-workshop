package taller2pavanzada.dominio;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * Proyecta la evolución de un saldo con capitalización mensual. Es una simulación: supone que la
 * tasa y el aporte se mantienen constantes durante todo el plazo.
 */
public final class Simulador {

    public static final int MESES_MAXIMOS = 600;

    private Simulador() {
    }

    /**
     * Calcula mes a mes: primero se abona el interés sobre el saldo y luego se suma el aporte.
     * El resultado incluye el mes 0 con el saldo inicial.
     */
    public static Proyeccion proyectar(BigDecimal saldoInicial, TasaInteres tasa, int meses, BigDecimal aporteMensual) {
        Objects.requireNonNull(tasa, "tasa");
        BigDecimal saldo = Dinero.validarMontoNoNegativo(saldoInicial);
        BigDecimal aporte = Dinero.validarMontoNoNegativo(aporteMensual);
        if (meses < 1 || meses > MESES_MAXIMOS) {
            throw new ValidacionException("El plazo debe estar entre 1 y " + MESES_MAXIMOS + " meses.");
        }

        List<Proyeccion.Punto> puntos = new ArrayList<>(meses + 1);
        BigDecimal interesAcumulado = Dinero.CERO;
        BigDecimal aportesAcumulados = Dinero.CERO;
        puntos.add(new Proyeccion.Punto(0, Dinero.CERO, Dinero.CERO, saldo, Dinero.CERO, Dinero.CERO));

        for (int mes = 1; mes <= meses; mes++) {
            BigDecimal interes = tasa.interesMensualSobre(saldo);
            saldo = saldo.add(interes).add(aporte);
            if (saldo.compareTo(Dinero.MAXIMO) > 0) {
                throw new ValidacionException("La proyección supera el saldo máximo representable; reduce el plazo o los montos.");
            }
            interesAcumulado = interesAcumulado.add(interes);
            aportesAcumulados = aportesAcumulados.add(aporte);
            puntos.add(new Proyeccion.Punto(mes, interes, aporte, saldo, interesAcumulado, aportesAcumulados));
        }
        return new Proyeccion(Dinero.normalizar(saldoInicial), tasa, aporte, puntos);
    }
}
