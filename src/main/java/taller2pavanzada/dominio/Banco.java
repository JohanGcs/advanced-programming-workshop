package taller2pavanzada.dominio;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.CopyOnWriteArrayList;

/**
 * Punto de entrada del dominio: administra las cuentas, la tasa anual común y el historial.
 *
 * <p>Todas las operaciones que cambian datos registran un {@link Movimiento} y notifican a los
 * oyentes. La clase no es segura para hilos; en la aplicación se usa siempre desde el hilo de Swing.
 */
public final class Banco {

    /** Recibe un aviso cada vez que cambian las cuentas, la tasa o el historial. */
    @FunctionalInterface
    public interface Oyente {
        void alCambiar();
    }

    private final Map<UUID, CuentaAhorro> cuentas = new LinkedHashMap<>();
    private final List<Movimiento> movimientos = new ArrayList<>();
    private final List<Oyente> oyentes = new CopyOnWriteArrayList<>();
    private final Clock reloj;
    private TasaInteres tasa;

    public Banco(TasaInteres tasaInicial, Clock reloj) {
        this(tasaInicial, List.of(), List.of(), reloj);
    }

    /** Reconstruye un banco a partir de datos guardados. */
    public Banco(TasaInteres tasa, Collection<CuentaAhorro> cuentas, List<Movimiento> movimientos, Clock reloj) {
        this.tasa = Objects.requireNonNull(tasa, "tasa");
        this.reloj = Objects.requireNonNull(reloj, "reloj");
        for (CuentaAhorro cuenta : cuentas) {
            if (this.cuentas.putIfAbsent(cuenta.getId(), cuenta) != null) {
                throw new IllegalArgumentException("Cuenta duplicada: " + cuenta.getId());
            }
        }
        for (Movimiento movimiento : movimientos) {
            if (!this.cuentas.containsKey(movimiento.cuentaId())) {
                throw new IllegalArgumentException("Movimiento de una cuenta inexistente: " + movimiento.id());
            }
        }
        this.movimientos.addAll(movimientos);
        this.movimientos.sort(Comparator.comparing(Movimiento::fecha));
    }

    // ---------------------------------------------------------------- consultas

    public TasaInteres getTasa() {
        return tasa;
    }

    public List<CuentaAhorro> getCuentas() {
        return List.copyOf(cuentas.values());
    }

    public Optional<CuentaAhorro> buscarCuenta(UUID id) {
        return Optional.ofNullable(cuentas.get(id));
    }

    /** Historial completo en orden cronológico. */
    public List<Movimiento> getMovimientos() {
        return Collections.unmodifiableList(new ArrayList<>(movimientos));
    }

    public List<Movimiento> movimientosDe(UUID cuentaId) {
        return movimientos.stream().filter(m -> m.cuentaId().equals(cuentaId)).toList();
    }

    public Optional<Movimiento> ultimoMovimiento(UUID cuentaId) {
        for (int i = movimientos.size() - 1; i >= 0; i--) {
            if (movimientos.get(i).cuentaId().equals(cuentaId)) {
                return Optional.of(movimientos.get(i));
            }
        }
        return Optional.empty();
    }

    public BigDecimal saldoTotal() {
        return cuentas.values().stream().map(CuentaAhorro::getSaldo).reduce(Dinero.CERO, BigDecimal::add);
    }

    /** Interés que generarían todas las cuentas en el próximo mes con la tasa actual. */
    public BigDecimal interesMensualEstimado() {
        return cuentas.values().stream().map(c -> c.calcularInteresMensual(tasa)).reduce(Dinero.CERO, BigDecimal::add);
    }

    /** Suma de los intereses abonados a la cuenta indicada, o a todas si {@code cuentaId} es nulo. */
    public BigDecimal interesesAbonados(UUID cuentaId) {
        return movimientos.stream()
                .filter(m -> m.tipo() == TipoMovimiento.INTERES)
                .filter(m -> cuentaId == null || m.cuentaId().equals(cuentaId))
                .map(Movimiento::monto)
                .reduce(Dinero.CERO, BigDecimal::add);
    }

    public String nombreDeCuenta(UUID cuentaId) {
        CuentaAhorro cuenta = cuentas.get(cuentaId);
        return cuenta == null ? "(cuenta eliminada)" : cuenta.getNombre();
    }

    // ---------------------------------------------------------------- operaciones

    public CuentaAhorro crearCuenta(String nombre, BigDecimal saldoInicial) {
        String nombreValido = CuentaAhorro.validarNombre(nombre);
        validarNombreDisponible(nombreValido, null);
        LocalDateTime ahora = ahora();
        CuentaAhorro cuenta = new CuentaAhorro(UUID.randomUUID(), nombreValido, saldoInicial, ahora);
        cuentas.put(cuenta.getId(), cuenta);
        registrar(cuenta, TipoMovimiento.APERTURA, cuenta.getSaldo(), ahora);
        notificar();
        return cuenta;
    }

    public void renombrarCuenta(UUID cuentaId, String nuevoNombre) {
        CuentaAhorro cuenta = obtener(cuentaId);
        String nombreValido = CuentaAhorro.validarNombre(nuevoNombre);
        if (nombreValido.equals(cuenta.getNombre())) {
            return;
        }
        validarNombreDisponible(nombreValido, cuentaId);
        cuenta.renombrar(nombreValido);
        notificar();
    }

    /** Elimina la cuenta y todos sus movimientos. */
    public void eliminarCuenta(UUID cuentaId) {
        obtener(cuentaId);
        cuentas.remove(cuentaId);
        movimientos.removeIf(m -> m.cuentaId().equals(cuentaId));
        notificar();
    }

    public Movimiento depositar(UUID cuentaId, BigDecimal monto) {
        CuentaAhorro cuenta = obtener(cuentaId);
        BigDecimal valor = cuenta.depositar(monto);
        Movimiento movimiento = registrar(cuenta, TipoMovimiento.DEPOSITO, valor, ahora());
        notificar();
        return movimiento;
    }

    public Movimiento retirar(UUID cuentaId, BigDecimal monto) {
        CuentaAhorro cuenta = obtener(cuentaId);
        BigDecimal valor = cuenta.retirar(monto);
        Movimiento movimiento = registrar(cuenta, TipoMovimiento.RETIRO, valor, ahora());
        notificar();
        return movimiento;
    }

    /**
     * Abona el interés de un mes a la cuenta. Devuelve vacío si el interés es cero
     * (saldo o tasa en cero), en cuyo caso no se registra ningún movimiento.
     */
    public Optional<Movimiento> aplicarInteresMensual(UUID cuentaId) {
        CuentaAhorro cuenta = obtener(cuentaId);
        Optional<Movimiento> movimiento = abonarInteres(cuenta, ahora());
        movimiento.ifPresent(m -> notificar());
        return movimiento;
    }

    /** Abona el interés de un mes a todas las cuentas con saldo; devuelve los movimientos generados. */
    public List<Movimiento> aplicarInteresMensualATodas() {
        // Se valida antes de modificar para que la operación sea todo o nada.
        for (CuentaAhorro cuenta : cuentas.values()) {
            BigDecimal saldoFinal = cuenta.getSaldo().add(cuenta.calcularInteresMensual(tasa));
            if (saldoFinal.compareTo(Dinero.MAXIMO) > 0) {
                throw new ValidacionException("La cuenta \"" + cuenta.getNombre() + "\" superaría el saldo máximo permitido.");
            }
        }
        LocalDateTime ahora = ahora();
        List<Movimiento> generados = new ArrayList<>();
        for (CuentaAhorro cuenta : cuentas.values()) {
            abonarInteres(cuenta, ahora).ifPresent(generados::add);
        }
        if (!generados.isEmpty()) {
            notificar();
        }
        return generados;
    }

    public void cambiarTasa(TasaInteres nuevaTasa) {
        Objects.requireNonNull(nuevaTasa, "nuevaTasa");
        if (!nuevaTasa.equals(tasa)) {
            tasa = nuevaTasa;
            notificar();
        }
    }

    // ---------------------------------------------------------------- oyentes

    public void agregarOyente(Oyente oyente) {
        oyentes.add(Objects.requireNonNull(oyente, "oyente"));
    }

    public void quitarOyente(Oyente oyente) {
        oyentes.remove(oyente);
    }

    // ---------------------------------------------------------------- internos

    private Optional<Movimiento> abonarInteres(CuentaAhorro cuenta, LocalDateTime fecha) {
        if (cuenta.calcularInteresMensual(tasa).signum() == 0) {
            return Optional.empty();
        }
        BigDecimal interes = cuenta.aplicarInteresMensual(tasa);
        return Optional.of(registrar(cuenta, TipoMovimiento.INTERES, interes, fecha));
    }

    private Movimiento registrar(CuentaAhorro cuenta, TipoMovimiento tipo, BigDecimal monto, LocalDateTime fecha) {
        Movimiento movimiento = new Movimiento(UUID.randomUUID(), cuenta.getId(), fecha, tipo, monto, cuenta.getSaldo());
        movimientos.add(movimiento);
        return movimiento;
    }

    private CuentaAhorro obtener(UUID cuentaId) {
        CuentaAhorro cuenta = cuentas.get(cuentaId);
        if (cuenta == null) {
            throw new ValidacionException("La cuenta seleccionada ya no existe.");
        }
        return cuenta;
    }

    private void validarNombreDisponible(String nombre, UUID excepto) {
        String clave = nombre.toLowerCase(Locale.ROOT);
        boolean repetido = cuentas.values().stream()
                .filter(c -> !c.getId().equals(excepto))
                .anyMatch(c -> c.getNombre().toLowerCase(Locale.ROOT).equals(clave));
        if (repetido) {
            throw new ValidacionException("Ya existe una cuenta llamada \"" + nombre + "\".");
        }
    }

    private LocalDateTime ahora() {
        LocalDateTime ahora = LocalDateTime.now(reloj).truncatedTo(ChronoUnit.SECONDS);
        // Mantiene el historial ordenado aunque el reloj del sistema retroceda.
        if (!movimientos.isEmpty()) {
            LocalDateTime ultima = movimientos.get(movimientos.size() - 1).fecha();
            if (ahora.isBefore(ultima)) {
                return ultima;
            }
        }
        return ahora;
    }

    private void notificar() {
        for (Oyente oyente : oyentes) {
            oyente.alCambiar();
        }
    }
}
