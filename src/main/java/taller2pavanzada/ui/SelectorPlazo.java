package taller2pavanzada.ui;

import java.awt.FlowLayout;
import java.util.ArrayList;
import java.util.List;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.ButtonGroup;
import javax.swing.JPanel;
import javax.swing.JSpinner;
import javax.swing.JToggleButton;
import javax.swing.SpinnerNumberModel;

import com.formdev.flatlaf.FlatClientProperties;

import taller2pavanzada.dominio.Simulador;
import taller2pavanzada.ui.componentes.Estilos;
import taller2pavanzada.ui.tema.TemaAhorro;

/** Selección del plazo en meses: botones con plazos frecuentes y un campo para cualquier otro. */
final class SelectorPlazo extends JPanel {

    private static final int[] PLAZOS = {6, 12, 24, 36};

    private final ButtonGroup grupo = new ButtonGroup();
    private final List<JToggleButton> botones = new ArrayList<>();
    private final JSpinner meses = new JSpinner(new SpinnerNumberModel(12, 1, Simulador.MESES_MAXIMOS, 1));
    private final List<Runnable> oyentes = new ArrayList<>();

    SelectorPlazo() {
        super(new FlowLayout(FlowLayout.LEFT, 0, 0));
        setOpaque(false);
        setBorder(BorderFactory.createEmptyBorder());

        for (int plazo : PLAZOS) {
            JToggleButton boton = new JToggleButton(String.valueOf(plazo));
            boton.setToolTipText(plazo + " meses");
            boton.putClientProperty(FlatClientProperties.STYLE, "font: $semibold.font; margin: 6,12,6,12");
            boton.addActionListener(e -> meses.setValue(plazo));
            grupo.add(boton);
            botones.add(boton);
            add(boton);
            add(Box.createHorizontalStrut(6));
        }
        add(Box.createHorizontalStrut(6));
        meses.setToolTipText("Plazo en meses (1 a " + Simulador.MESES_MAXIMOS + ")");
        meses.getAccessibleContext().setAccessibleName("Plazo en meses");
        ((JSpinner.DefaultEditor) meses.getEditor()).getTextField().setColumns(3);
        meses.addChangeListener(e -> sincronizar());
        add(meses);
        add(Box.createHorizontalStrut(8));
        add(Estilos.texto("meses", null, TemaAhorro.TEXTO_SECUNDARIO));
        sincronizar();
    }

    int getMeses() {
        return (Integer) meses.getValue();
    }

    void setMeses(int valor) {
        meses.setValue(valor);
    }

    void alCambiar(Runnable oyente) {
        oyentes.add(oyente);
    }

    private void sincronizar() {
        int valor = getMeses();
        grupo.clearSelection();
        for (int i = 0; i < PLAZOS.length; i++) {
            if (PLAZOS[i] == valor) {
                botones.get(i).setSelected(true);
            }
        }
        oyentes.forEach(Runnable::run);
    }
}
