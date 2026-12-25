package taller2pavanzada.ui;

import java.util.UUID;

import taller2pavanzada.dominio.CuentaAhorro;

/** Elemento de los combos de cuentas; {@code id == null} representa "Todas las cuentas". */
record OpcionCuenta(UUID id, String nombre) {

    static final OpcionCuenta TODAS = new OpcionCuenta(null, "Todas las cuentas");

    static OpcionCuenta de(CuentaAhorro cuenta) {
        return new OpcionCuenta(cuenta.getId(), cuenta.getNombre());
    }

    @Override
    public String toString() {
        return nombre;
    }
}
