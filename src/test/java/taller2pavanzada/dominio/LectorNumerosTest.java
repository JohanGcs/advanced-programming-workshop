package taller2pavanzada.dominio;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.math.BigDecimal;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;

class LectorNumerosTest {

    @ParameterizedTest(name = "\"{0}\" -> {1}")
    @CsvSource(delimiter = '|', value = {
            "200000        | 200000",
            "200.000       | 200000",
            "1.250.000     | 1250000",
            "200.000,50    | 200000.50",
            "200000,5      | 200000.5",
            "1,250,000.75  | 1250000.75",
            "4.5           | 4.5",
            "4,25          | 4.25",
            "0.500         | 0.500",
            "$ 200.000     | 200000",
            "  50 000      | 50000",
            "4 %           | 4",
            "-20           | -20",
    })
    void aceptaFormatosColombianosYConPuntoDecimal(String texto, String esperado) {
        assertEquals(new BigDecimal(esperado), LectorNumeros.leerMonto(texto));
    }

    @ParameterizedTest
    @ValueSource(strings = {"abc", "1.2.3,4,5", "12,34,5", "1.23.456", ",5", "5.", "1e5", "--3"})
    void rechazaTextoQueNoEsUnNumero(String texto) {
        assertThrows(ValidacionException.class, () -> LectorNumeros.leerMonto(texto));
    }

    @ParameterizedTest
    @ValueSource(strings = {"", "   "})
    void rechazaCamposVacios(String texto) {
        assertThrows(ValidacionException.class, () -> LectorNumeros.leerMonto(texto));
    }

    @org.junit.jupiter.api.Test
    void montoOpcionalVacioEsCero() {
        assertEquals(Dinero.CERO, LectorNumeros.leerMontoOpcional(" "));
    }

    @org.junit.jupiter.api.Test
    void leeTasasYAplicaSusLimites() {
        assertEquals(TasaInteres.de("4.5"), LectorNumeros.leerTasa("4,5 %"));
        assertThrows(ValidacionException.class, () -> LectorNumeros.leerTasa("45"));
    }
}
