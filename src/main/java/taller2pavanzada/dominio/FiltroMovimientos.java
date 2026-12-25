package taller2pavanzada.dominio;

import java.time.LocalDate;
import java.util.Objects;
import java.util.UUID;
import java.util.function.Predicate;

/**
 * Criterios para filtrar el historial.
 *
 * @param cuentaId cuenta a mostrar, o {@code null} para todas
 * @param tipo     tipo de movimiento, o {@code null} para todos
 */
public record FiltroMovimientos(UUID cuentaId, Periodo periodo, TipoMovimiento tipo) {

    public static final FiltroMovimientos TODOS = new FiltroMovimientos(null, Periodo.TODO, null);

    public FiltroMovimientos {
        Objects.requireNonNull(periodo, "periodo");
    }

    public Predicate<Movimiento> comoPredicado(LocalDate hoy) {
        return m -> (cuentaId == null || cuentaId.equals(m.cuentaId()))
                && (tipo == null || tipo == m.tipo())
                && periodo.incluye(m.fecha(), hoy);
    }
}
