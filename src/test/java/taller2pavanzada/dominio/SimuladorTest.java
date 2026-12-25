package taller2pavanzada.dominio;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.math.BigDecimal;

import org.junit.jupiter.api.Test;

class SimuladorTest {

    @Test
    void proyectaConCapitalizacionMensual() {
        Proyeccion p = Simulador.proyectar(new BigDecimal("200000"), TasaInteres.de("4"), 2, Dinero.CERO);

        assertEquals(3, p.puntos().size());
        assertEquals(new BigDecimal("200666.67"), p.puntos().get(1).saldo());
        // Mes 2: 200666.67 * 4 / 1200 = 668.89
        assertEquals(new BigDecimal("201335.56"), p.saldoFinal());
        assertEquals(new BigDecimal("1335.56"), p.interesTotal());
        assertEquals(2, p.meses());
    }

    @Test
    void sumaElAporteDespuesDelInteres() {
        Proyeccion p = Simulador.proyectar(new BigDecimal("1000"), TasaInteres.de("12"), 1, new BigDecimal("100"));

        assertEquals(new BigDecimal("10.00"), p.puntos().get(1).interesDelMes());
        assertEquals(new BigDecimal("1110.00"), p.saldoFinal());
        assertEquals(new BigDecimal("100.00"), p.aportesTotales());
    }

    @Test
    void tasaCeroSoloAcumulaAportes() {
        Proyeccion p = Simulador.proyectar(new BigDecimal("500"), TasaInteres.de("0"), 12, new BigDecimal("50"));

        assertEquals(new BigDecimal("1100.00"), p.saldoFinal());
        assertEquals(Dinero.CERO, p.interesTotal());
    }

    @Test
    void validaElPlazo() {
        assertThrows(ValidacionException.class,
                () -> Simulador.proyectar(Dinero.CERO, TasaInteres.de("4"), 0, Dinero.CERO));
        assertThrows(ValidacionException.class,
                () -> Simulador.proyectar(Dinero.CERO, TasaInteres.de("4"), Simulador.MESES_MAXIMOS + 1, Dinero.CERO));
    }
}
