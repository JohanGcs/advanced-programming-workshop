package taller2pavanzada.dominio;

import java.math.BigDecimal;
import java.util.List;

/** Resultado de {@link Simulador#proyectar}. */
public record Proyeccion(BigDecimal saldoInicial, TasaInteres tasa, BigDecimal aporteMensual, List<Punto> puntos) {

    /** Estado al cierre de un mes de la simulación. */
    public record Punto(
            int mes,
            BigDecimal interesDelMes,
            BigDecimal aporteDelMes,
            BigDecimal saldo,
            BigDecimal interesAcumulado,
            BigDecimal aportesAcumulados) {
    }

    public Proyeccion {
        puntos = List.copyOf(puntos);
        if (puntos.isEmpty()) {
            throw new IllegalArgumentException("Una proyección necesita al menos el punto inicial");
        }
    }

    public int meses() {
        return puntos.size() - 1;
    }

    public BigDecimal saldoFinal() {
        return ultimo().saldo();
    }

    public BigDecimal interesTotal() {
        return ultimo().interesAcumulado();
    }

    public BigDecimal aportesTotales() {
        return ultimo().aportesAcumulados();
    }

    private Punto ultimo() {
        return puntos.get(puntos.size() - 1);
    }
}
