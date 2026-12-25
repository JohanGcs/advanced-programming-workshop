package taller2pavanzada.dominio;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Objects;
import java.util.UUID;

/**
 * TDA cuenta de ahorro. Guarda el saldo con {@link BigDecimal} para evitar errores de redondeo.
 *
 * <p>Las operaciones que modifican el saldo son de paquete: solo {@link Banco} puede invocarlas,
 * de modo que cada cambio queda registrado en el historial. La tasa de interés es común a todas
 * las cuentas y la administra el banco, como la variable estática del TDA original.
 */
public final class CuentaAhorro {

    public static final int LONGITUD_MAXIMA_NOMBRE = 40;

    private final UUID id;
    private final LocalDateTime fechaCreacion;
    private String nombre;
    private BigDecimal saldo;

    public CuentaAhorro(UUID id, String nombre, BigDecimal saldo, LocalDateTime fechaCreacion) {
        this.id = Objects.requireNonNull(id, "id");
        this.fechaCreacion = Objects.requireNonNull(fechaCreacion, "fechaCreacion");
        this.nombre = validarNombre(nombre);
        this.saldo = Dinero.validarMontoNoNegativo(saldo);
    }

    /** Limpia y valida un nombre de cuenta; devuelve el nombre sin espacios sobrantes. */
    public static String validarNombre(String nombre) {
        String limpio = nombre == null ? "" : nombre.strip().replaceAll("\\s+", " ");
        if (limpio.isEmpty()) {
            throw new ValidacionException("Escribe un nombre para la cuenta.");
        }
        if (limpio.length() > LONGITUD_MAXIMA_NOMBRE) {
            throw new ValidacionException("El nombre admite como máximo " + LONGITUD_MAXIMA_NOMBRE + " caracteres.");
        }
        return limpio;
    }

    public UUID getId() {
        return id;
    }

    public String getNombre() {
        return nombre;
    }

    public BigDecimal getSaldo() {
        return saldo;
    }

    public LocalDateTime getFechaCreacion() {
        return fechaCreacion;
    }

    /** Interés que generaría el saldo actual en un mes con la tasa dada, sin aplicarlo. */
    public BigDecimal calcularInteresMensual(TasaInteres tasa) {
        return tasa.interesMensualSobre(saldo);
    }

    void renombrar(String nuevoNombre) {
        this.nombre = validarNombre(nuevoNombre);
    }

    BigDecimal depositar(BigDecimal monto) {
        BigDecimal valor = Dinero.validarMontoPositivo(monto);
        BigDecimal nuevoSaldo = saldo.add(valor);
        validarTope(nuevoSaldo);
        saldo = nuevoSaldo;
        return valor;
    }

    BigDecimal retirar(BigDecimal monto) {
        BigDecimal valor = Dinero.validarMontoPositivo(monto);
        if (valor.compareTo(saldo) > 0) {
            throw new ValidacionException("Fondos insuficientes: el saldo disponible es " + Dinero.formatear(saldo) + ".");
        }
        saldo = saldo.subtract(valor);
        return valor;
    }

    /** Suma al saldo el interés de un mes y devuelve el valor abonado. */
    BigDecimal aplicarInteresMensual(TasaInteres tasa) {
        BigDecimal interes = calcularInteresMensual(tasa);
        BigDecimal nuevoSaldo = saldo.add(interes);
        validarTope(nuevoSaldo);
        saldo = nuevoSaldo;
        return interes;
    }

    private static void validarTope(BigDecimal nuevoSaldo) {
        if (nuevoSaldo.compareTo(Dinero.MAXIMO) > 0) {
            throw new ValidacionException("La operación supera el saldo máximo permitido (" + Dinero.formatear(Dinero.MAXIMO) + ").");
        }
    }

    @Override
    public boolean equals(Object otro) {
        return this == otro || otro instanceof CuentaAhorro cuenta && id.equals(cuenta.id);
    }

    @Override
    public int hashCode() {
        return id.hashCode();
    }

    @Override
    public String toString() {
        return nombre;
    }
}
