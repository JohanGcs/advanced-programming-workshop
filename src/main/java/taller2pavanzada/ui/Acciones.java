package taller2pavanzada.ui;

import java.awt.Component;
import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.function.Consumer;

import taller2pavanzada.dominio.Banco;
import taller2pavanzada.dominio.CuentaAhorro;
import taller2pavanzada.dominio.Dinero;
import taller2pavanzada.dominio.Movimiento;
import taller2pavanzada.dominio.TipoMovimiento;
import taller2pavanzada.dominio.ValidacionException;
import taller2pavanzada.ui.componentes.BarraEstado;
import taller2pavanzada.ui.dialogos.Dialogos;

/**
 * Operaciones que el usuario puede lanzar desde distintos lugares (encabezado, tarjetas, menú).
 * Abre el diálogo correspondiente y deja un aviso en la barra de estado con el resultado.
 */
final class Acciones {

    private final Banco banco;
    private final BarraEstado barra;
    private final Component padre;
    private Consumer<UUID> alCrearCuenta = id -> { };

    Acciones(Banco banco, BarraEstado barra, Component padre) {
        this.banco = banco;
        this.barra = barra;
        this.padre = padre;
    }

    /** Se invoca con la cuenta recién creada (por ejemplo, para seleccionarla). */
    void setAlCrearCuenta(Consumer<UUID> alCrearCuenta) {
        this.alCrearCuenta = alCrearCuenta;
    }

    void nuevaCuenta() {
        Dialogos.nuevaCuenta(padre, banco).ifPresent(cuenta -> {
            alCrearCuenta.accept(cuenta.getId());
            barra.mostrar(BarraEstado.Tipo.EXITO, "Cuenta \"" + cuenta.getNombre() + "\" creada con "
                    + Dinero.formatear(cuenta.getSaldo()) + ".");
        });
    }

    void depositar(CuentaAhorro cuenta) {
        Dialogos.movimiento(padre, banco, cuenta, TipoMovimiento.DEPOSITO).ifPresent(m ->
                barra.mostrar(BarraEstado.Tipo.EXITO, "Depósito de " + Dinero.formatear(m.monto()) + " en \""
                        + cuenta.getNombre() + "\". Nuevo saldo: " + Dinero.formatear(m.saldoResultante()) + "."));
    }

    void retirar(CuentaAhorro cuenta) {
        if (cuenta.getSaldo().signum() == 0) {
            barra.mostrar(BarraEstado.Tipo.INFO, "La cuenta \"" + cuenta.getNombre() + "\" no tiene saldo para retirar.");
            return;
        }
        Dialogos.movimiento(padre, banco, cuenta, TipoMovimiento.RETIRO).ifPresent(m ->
                barra.mostrar(BarraEstado.Tipo.EXITO, "Retiro de " + Dinero.formatear(m.monto()) + " de \""
                        + cuenta.getNombre() + "\". Nuevo saldo: " + Dinero.formatear(m.saldoResultante()) + "."));
    }

    void aplicarInteres(CuentaAhorro cuenta) {
        try {
            Optional<Movimiento> movimiento = banco.aplicarInteresMensual(cuenta.getId());
            if (movimiento.isPresent()) {
                barra.mostrar(BarraEstado.Tipo.EXITO, "Interés de " + Dinero.formatear(movimiento.get().monto())
                        + " abonado a \"" + cuenta.getNombre() + "\" con tasa " + banco.getTasa().formatear() + ".");
            } else {
                barra.mostrar(BarraEstado.Tipo.INFO, "No se generó interés: el saldo o la tasa están en cero.");
            }
        } catch (ValidacionException e) {
            barra.mostrar(BarraEstado.Tipo.ERROR, e.getMessage());
        }
    }

    void aplicarInteresATodas() {
        if (banco.getCuentas().isEmpty()) {
            barra.mostrar(BarraEstado.Tipo.INFO, "Crea una cuenta para poder calcular intereses.");
            return;
        }
        try {
            List<Movimiento> generados = banco.aplicarInteresMensualATodas();
            if (generados.isEmpty()) {
                barra.mostrar(BarraEstado.Tipo.INFO, "No se generó interés: los saldos o la tasa están en cero.");
                return;
            }
            BigDecimal total = generados.stream().map(Movimiento::monto).reduce(Dinero.CERO, BigDecimal::add);
            barra.mostrar(BarraEstado.Tipo.EXITO, "Interés del mes abonado a " + generados.size()
                    + (generados.size() == 1 ? " cuenta" : " cuentas") + ": " + Dinero.formatear(total)
                    + " en total con tasa " + banco.getTasa().formatear() + ".");
        } catch (ValidacionException e) {
            barra.mostrar(BarraEstado.Tipo.ERROR, e.getMessage());
        }
    }

    void renombrar(CuentaAhorro cuenta) {
        String anterior = cuenta.getNombre();
        if (Dialogos.renombrar(padre, banco, cuenta) && !anterior.equals(cuenta.getNombre())) {
            barra.mostrar(BarraEstado.Tipo.EXITO, "\"" + anterior + "\" ahora se llama \"" + cuenta.getNombre() + "\".");
        }
    }

    void eliminar(CuentaAhorro cuenta) {
        if (Dialogos.confirmarEliminacion(padre, banco, cuenta)) {
            banco.eliminarCuenta(cuenta.getId());
            barra.mostrar(BarraEstado.Tipo.INFO, "Cuenta \"" + cuenta.getNombre() + "\" eliminada.");
        }
    }
}
