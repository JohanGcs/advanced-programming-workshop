package taller2pavanzada.ui;

import java.math.BigDecimal;
import java.util.List;
import java.util.Objects;
import java.util.UUID;

import javax.swing.DefaultComboBoxModel;
import javax.swing.JComboBox;
import javax.swing.JTextField;

import com.formdev.flatlaf.FlatClientProperties;

import taller2pavanzada.dominio.CuentaAhorro;
import taller2pavanzada.dominio.Dinero;
import taller2pavanzada.dominio.LectorNumeros;
import taller2pavanzada.ui.componentes.Estilos;
import taller2pavanzada.ui.tema.TemaAhorro;

/**
 * Combo de cuentas más un campo de saldo inicial. Al elegir una cuenta se copia su saldo al campo,
 * que sigue siendo editable para simular con otro valor.
 */
final class SelectorSaldoInicial {

    private final DefaultComboBoxModel<OpcionCuenta> modelo = new DefaultComboBoxModel<>();
    private final JComboBox<OpcionCuenta> combo = new JComboBox<>(modelo);
    private final JTextField saldo = Estilos.campo("0", 12);
    private List<CuentaAhorro> cuentas = List.of();
    private boolean actualizando;
    private String ultimoSaldoCopiado = "";

    SelectorSaldoInicial() {
        saldo.putClientProperty(FlatClientProperties.TEXT_FIELD_LEADING_COMPONENT,
                Estilos.texto("$", null, TemaAhorro.TEXTO_SECUNDARIO));
        combo.addActionListener(e -> {
            if (!actualizando) {
                copiarSaldoDeCuenta();
            }
        });
    }

    JComboBox<OpcionCuenta> getCombo() {
        return combo;
    }

    JTextField getCampoSaldo() {
        return saldo;
    }

    /** Lee el saldo del campo; lanza {@code ValidacionException} si no es válido. */
    BigDecimal leerSaldo() {
        return Dinero.validarMontoNoNegativo(LectorNumeros.leerMonto(saldo.getText()));
    }

    /** Actualiza la lista conservando la cuenta elegida si todavía existe. */
    void setCuentas(List<CuentaAhorro> nuevas) {
        OpcionCuenta anterior = (OpcionCuenta) combo.getSelectedItem();
        boolean habiaCuentas = !cuentas.isEmpty();
        cuentas = List.copyOf(nuevas);
        actualizando = true;
        try {
            modelo.removeAllElements();
            nuevas.forEach(c -> modelo.addElement(OpcionCuenta.de(c)));
            OpcionCuenta aSeleccionar = null;
            for (int i = 0; i < modelo.getSize(); i++) {
                if (anterior != null && Objects.equals(modelo.getElementAt(i).id(), anterior.id())) {
                    aSeleccionar = modelo.getElementAt(i);
                }
            }
            if (aSeleccionar == null && modelo.getSize() > 0) {
                aSeleccionar = modelo.getElementAt(0);
            }
            combo.setSelectedItem(aSeleccionar);
        } finally {
            actualizando = false;
        }
        combo.setEnabled(!nuevas.isEmpty());
        // Se vuelve a copiar el saldo salvo que el usuario haya escrito otro valor a propósito.
        boolean sinEditar = saldo.getText().isBlank() || saldo.getText().equals(ultimoSaldoCopiado);
        if (!habiaCuentas || sinEditar) {
            copiarSaldoDeCuenta();
        }
    }

    void seleccionar(UUID cuentaId) {
        for (int i = 0; i < modelo.getSize(); i++) {
            if (modelo.getElementAt(i).id().equals(cuentaId)) {
                combo.setSelectedIndex(i);
                return;
            }
        }
    }

    private void copiarSaldoDeCuenta() {
        OpcionCuenta opcion = (OpcionCuenta) combo.getSelectedItem();
        if (opcion == null) {
            return;
        }
        cuentas.stream()
                .filter(c -> c.getId().equals(opcion.id()))
                .findFirst()
                .ifPresent(c -> {
                    ultimoSaldoCopiado = Dinero.formatearSinSimbolo(c.getSaldo());
                    saldo.setText(ultimoSaldoCopiado);
                });
    }
}
