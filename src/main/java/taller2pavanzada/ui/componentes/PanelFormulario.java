package taller2pavanzada.ui.componentes;

import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;

import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;

import taller2pavanzada.ui.tema.TemaAhorro;

/** Formulario vertical: etiqueta arriba, campo y texto de ayuda o error debajo. */
public final class PanelFormulario extends JPanel {

    private static final long serialVersionUID = 1L;

    private int fila;

    public PanelFormulario() {
        super(new GridBagLayout());
        setOpaque(false);
    }

    /**
     * Agrega un campo y devuelve la etiqueta de ayuda, que puede reutilizarse para mostrar errores.
     *
     * @param ayuda texto opcional bajo el campo; con {@code null} no se reserva espacio para la nota
     */
    public JLabel agregar(String etiqueta, JComponent campo, String ayuda) {
        JLabel titulo = Estilos.texto(etiqueta, "semibold", TemaAhorro.TEXTO);
        titulo.setLabelFor(campo);
        add(titulo, restricciones(fila == 0 ? 0 : 14, 6));
        add(campo, restricciones(0, 0));
        JLabel nota = Estilos.texto(ayuda == null ? " " : ayuda, "small", TemaAhorro.TEXTO_SECUNDARIO);
        if (ayuda != null) {
            add(nota, restricciones(4, 0));
        }
        return nota;
    }

    /** Agrega un componente que ocupa todo el ancho (avisos, botones, etc.). */
    public void agregarLibre(JComponent componente, int espacioSuperior) {
        add(componente, restricciones(espacioSuperior, 0));
    }

    /** Empuja el contenido hacia arriba cuando el formulario es más alto que sus campos. */
    public void cerrar() {
        GridBagConstraints c = restricciones(0, 0);
        c.weighty = 1;
        JPanel relleno = new JPanel(null);
        relleno.setOpaque(false);
        add(relleno, c);
    }

    private GridBagConstraints restricciones(int arriba, int abajo) {
        GridBagConstraints c = new GridBagConstraints();
        c.gridx = 0;
        c.gridy = fila++;
        c.weightx = 1;
        c.fill = GridBagConstraints.HORIZONTAL;
        c.anchor = GridBagConstraints.NORTHWEST;
        c.insets = new Insets(arriba, 0, abajo, 0);
        return c;
    }
}
