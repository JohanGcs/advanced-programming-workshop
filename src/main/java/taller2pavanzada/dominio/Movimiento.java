package taller2pavanzada.dominio;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Objects;
import java.util.UUID;

/**
 * Registro inmutable de una operación sobre una cuenta.
 *
 * @param monto           valor de la operación, siempre positivo; el signo lo determina {@link #tipo()}
 * @param saldoResultante saldo de la cuenta inmediatamente después de la operación
 */
public record Movimiento(
        UUID id,
        UUID cuentaId,
        LocalDateTime fecha,
        TipoMovimiento tipo,
        BigDecimal monto,
        BigDecimal saldoResultante) {

    public Movimiento {
        Objects.requireNonNull(id, "id");
        Objects.requireNonNull(cuentaId, "cuentaId");
        Objects.requireNonNull(fecha, "fecha");
        Objects.requireNonNull(tipo, "tipo");
        monto = Dinero.normalizar(monto);
        saldoResultante = Dinero.normalizar(saldoResultante);
        if (monto.signum() < 0) {
            throw new IllegalArgumentException("El monto de un movimiento no puede ser negativo");
        }
    }

    /** Monto con signo: negativo para retiros. */
    public BigDecimal montoConSigno() {
        return tipo.esIngreso() ? monto : monto.negate();
    }
}
