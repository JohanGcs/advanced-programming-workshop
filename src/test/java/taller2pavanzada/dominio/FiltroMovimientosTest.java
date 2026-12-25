package taller2pavanzada.dominio;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

import org.junit.jupiter.api.Test;

class FiltroMovimientosTest {

    private static final LocalDate HOY = LocalDate.of(2026, 5, 12);
    private static final UUID CUENTA_A = UUID.randomUUID();
    private static final UUID CUENTA_B = UUID.randomUUID();

    private static Movimiento movimiento(UUID cuenta, LocalDate dia, TipoMovimiento tipo) {
        return new Movimiento(UUID.randomUUID(), cuenta, dia.atTime(10, 0), tipo, BigDecimal.TEN, BigDecimal.TEN);
    }

    @Test
    void periodosIncluyenLosLimitesEsperados() {
        assertTrue(Periodo.HOY.incluye(HOY.atStartOfDay(), HOY));
        assertFalse(Periodo.HOY.incluye(HOY.minusDays(1).atTime(23, 59), HOY));
        assertTrue(Periodo.ULTIMOS_7_DIAS.incluye(HOY.minusDays(6).atStartOfDay(), HOY));
        assertFalse(Periodo.ULTIMOS_7_DIAS.incluye(HOY.minusDays(7).atStartOfDay(), HOY));
        assertTrue(Periodo.ESTE_MES.incluye(LocalDateTime.of(2026, 5, 1, 0, 0), HOY));
        assertFalse(Periodo.ESTE_MES.incluye(LocalDateTime.of(2026, 4, 30, 23, 0), HOY));
        assertTrue(Periodo.ESTE_ANIO.incluye(LocalDateTime.of(2026, 1, 1, 0, 0), HOY));
        assertFalse(Periodo.ESTE_ANIO.incluye(LocalDateTime.of(2025, 12, 31, 0, 0), HOY));
    }

    @Test
    void combinaCuentaPeriodoYTipo() {
        List<Movimiento> todos = List.of(
                movimiento(CUENTA_A, HOY, TipoMovimiento.DEPOSITO),
                movimiento(CUENTA_A, HOY.minusMonths(2), TipoMovimiento.DEPOSITO),
                movimiento(CUENTA_A, HOY, TipoMovimiento.RETIRO),
                movimiento(CUENTA_B, HOY, TipoMovimiento.DEPOSITO));

        FiltroMovimientos filtro = new FiltroMovimientos(CUENTA_A, Periodo.ESTE_MES, TipoMovimiento.DEPOSITO);

        assertEquals(1, todos.stream().filter(filtro.comoPredicado(HOY)).count());
        assertEquals(4, todos.stream().filter(FiltroMovimientos.TODOS.comoPredicado(HOY)).count());
    }
}
