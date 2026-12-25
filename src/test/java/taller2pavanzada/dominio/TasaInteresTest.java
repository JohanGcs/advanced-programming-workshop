package taller2pavanzada.dominio;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.math.BigDecimal;

import org.junit.jupiter.api.Test;

class TasaInteresTest {

    @Test
    void calculaElInteresMensualComoSaldoPorTasaSobre1200() {
        TasaInteres tasa = TasaInteres.de("4");
        assertEquals(new BigDecimal("666.67"), tasa.interesMensualSobre(new BigDecimal("200000")));
        assertEquals(new BigDecimal("1000.00"), tasa.interesMensualSobre(new BigDecimal("300000")));
    }

    @Test
    void usaRedondeoBancario() {
        // 0.125 se redondea al par más cercano: 0.12
        TasaInteres tasa = TasaInteres.de("12");
        assertEquals(new BigDecimal("0.12"), tasa.interesMensualSobre(new BigDecimal("12.50")));
    }

    @Test
    void validaLimitesYDecimales() {
        assertDoesNotThrow(() -> TasaInteres.de("0"));
        assertDoesNotThrow(() -> TasaInteres.de("30"));
        assertThrows(ValidacionException.class, () -> TasaInteres.de("-0.01"));
        assertThrows(ValidacionException.class, () -> TasaInteres.de("30.01"));
        assertThrows(ValidacionException.class, () -> TasaInteres.de("4.125"));
    }

    @Test
    void tasasIgualesConDistintaEscalaSonIguales() {
        assertEquals(TasaInteres.de("4"), TasaInteres.de("4.00"));
    }

    @Test
    void formatoEnEspanol() {
        assertEquals("4,50 %", TasaInteres.de("4.5").formatear());
        assertEquals("4,5", TasaInteres.de("4.5").formatearSinSimbolo());
    }
}
