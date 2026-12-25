package taller2pavanzada.dominio;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.Instant;
import java.time.ZoneId;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.atomic.AtomicInteger;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class BancoTest {

    private static final Clock RELOJ = Clock.fixed(Instant.parse("2026-05-12T15:30:00Z"), ZoneId.of("America/Bogota"));

    private Banco banco;

    @BeforeEach
    void preparar() {
        banco = new Banco(TasaInteres.de("4"), RELOJ);
    }

    private static BigDecimal pesos(String valor) {
        return new BigDecimal(valor);
    }

    @Test
    void reproduceElEjercicioOriginalDelTaller() {
        CuentaAhorro ahorrador1 = banco.crearCuenta("Ahorrador 1", pesos("200000"));
        CuentaAhorro ahorrador2 = banco.crearCuenta("Ahorrador 2", pesos("300000"));

        banco.aplicarInteresMensualATodas();
        assertEquals(pesos("200666.67"), ahorrador1.getSaldo());
        assertEquals(pesos("301000.00"), ahorrador2.getSaldo());

        banco.cambiarTasa(TasaInteres.de("5"));
        banco.aplicarInteresMensualATodas();
        assertEquals(pesos("201502.78"), ahorrador1.getSaldo());
        assertEquals(pesos("302254.17"), ahorrador2.getSaldo());
    }

    @Test
    void crearCuentaRegistraLaApertura() {
        CuentaAhorro cuenta = banco.crearCuenta("  Viaje   a  Cartagena ", pesos("150000.5"));

        assertEquals("Viaje a Cartagena", cuenta.getNombre());
        assertEquals(pesos("150000.50"), cuenta.getSaldo());
        List<Movimiento> historial = banco.movimientosDe(cuenta.getId());
        assertEquals(1, historial.size());
        assertEquals(TipoMovimiento.APERTURA, historial.get(0).tipo());
    }

    @Test
    void rechazaNombresVaciosLargosORepetidos() {
        banco.crearCuenta("Ahorros", Dinero.CERO);

        assertThrows(ValidacionException.class, () -> banco.crearCuenta("   ", Dinero.CERO));
        assertThrows(ValidacionException.class, () -> banco.crearCuenta("x".repeat(41), Dinero.CERO));
        assertThrows(ValidacionException.class, () -> banco.crearCuenta("AHORROS", Dinero.CERO));
    }

    @Test
    void rechazaSaldoInicialNegativoOConMasDeDosDecimales() {
        assertThrows(ValidacionException.class, () -> banco.crearCuenta("A", pesos("-1")));
        assertThrows(ValidacionException.class, () -> banco.crearCuenta("B", pesos("10.555")));
    }

    @Test
    void depositoYRetiroActualizanSaldoEHistorial() {
        CuentaAhorro cuenta = banco.crearCuenta("Principal", pesos("100000"));

        Movimiento deposito = banco.depositar(cuenta.getId(), pesos("25000"));
        Movimiento retiro = banco.retirar(cuenta.getId(), pesos("5000.25"));

        assertEquals(pesos("125000.00"), deposito.saldoResultante());
        assertEquals(pesos("119999.75"), retiro.saldoResultante());
        assertEquals(pesos("-5000.25"), retiro.montoConSigno());
        assertEquals(pesos("119999.75"), cuenta.getSaldo());
        assertEquals(3, banco.movimientosDe(cuenta.getId()).size());
    }

    @Test
    void montosDebenSerPositivos() {
        CuentaAhorro cuenta = banco.crearCuenta("Principal", pesos("100"));

        assertThrows(ValidacionException.class, () -> banco.depositar(cuenta.getId(), Dinero.CERO));
        assertThrows(ValidacionException.class, () -> banco.depositar(cuenta.getId(), pesos("-10")));
        assertThrows(ValidacionException.class, () -> banco.retirar(cuenta.getId(), Dinero.CERO));
    }

    @Test
    void noPermiteRetirarMasDelSaldoDisponible() {
        CuentaAhorro cuenta = banco.crearCuenta("Principal", pesos("100"));

        ValidacionException error = assertThrows(ValidacionException.class,
                () -> banco.retirar(cuenta.getId(), pesos("100.01")));
        assertTrue(error.getMessage().contains("Fondos insuficientes"));
        assertEquals(pesos("100.00"), cuenta.getSaldo());
        assertEquals(1, banco.movimientosDe(cuenta.getId()).size());

        banco.retirar(cuenta.getId(), pesos("100"));
        assertEquals(Dinero.CERO, cuenta.getSaldo());
    }

    @Test
    void interesCeroNoGeneraMovimiento() {
        CuentaAhorro vacia = banco.crearCuenta("Vacía", Dinero.CERO);

        Optional<Movimiento> resultado = banco.aplicarInteresMensual(vacia.getId());

        assertFalse(resultado.isPresent());
        assertEquals(1, banco.movimientosDe(vacia.getId()).size());
    }

    @Test
    void renombrarYEliminarCuenta() {
        CuentaAhorro cuenta = banco.crearCuenta("Vieja", pesos("1000"));
        banco.crearCuenta("Otra", pesos("1000"));

        banco.renombrarCuenta(cuenta.getId(), "Nueva");
        assertEquals("Nueva", cuenta.getNombre());
        assertThrows(ValidacionException.class, () -> banco.renombrarCuenta(cuenta.getId(), "otra"));

        banco.eliminarCuenta(cuenta.getId());
        assertTrue(banco.buscarCuenta(cuenta.getId()).isEmpty());
        assertTrue(banco.movimientosDe(cuenta.getId()).isEmpty());
        assertThrows(ValidacionException.class, () -> banco.depositar(cuenta.getId(), pesos("1")));
    }

    @Test
    void totalesDelPanel() {
        CuentaAhorro a = banco.crearCuenta("A", pesos("200000"));
        banco.crearCuenta("B", pesos("300000"));

        assertEquals(pesos("500000.00"), banco.saldoTotal());
        assertEquals(pesos("1666.67"), banco.interesMensualEstimado());

        banco.aplicarInteresMensualATodas();
        assertEquals(pesos("1666.67"), banco.interesesAbonados(null));
        assertEquals(pesos("666.67"), banco.interesesAbonados(a.getId()));
    }

    @Test
    void notificaALosOyentesSoloCuandoHayCambios() {
        AtomicInteger avisos = new AtomicInteger();
        banco.agregarOyente(avisos::incrementAndGet);

        CuentaAhorro cuenta = banco.crearCuenta("A", pesos("100"));
        banco.cambiarTasa(TasaInteres.de("4"));
        banco.renombrarCuenta(cuenta.getId(), "A");
        assertEquals(1, avisos.get());

        assertThrows(ValidacionException.class, () -> banco.retirar(cuenta.getId(), pesos("1000")));
        assertEquals(1, avisos.get());

        banco.cambiarTasa(TasaInteres.de("6"));
        assertEquals(2, avisos.get());
    }
}
