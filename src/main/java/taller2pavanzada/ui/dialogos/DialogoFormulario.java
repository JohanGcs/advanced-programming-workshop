package taller2pavanzada.ui.dialogos;

import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.FlowLayout;
import java.awt.Window;
import java.awt.event.KeyEvent;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.KeyStroke;
import javax.swing.SwingUtilities;
import javax.swing.WindowConstants;
import javax.swing.text.JTextComponent;

import taller2pavanzada.dominio.ValidacionException;
import taller2pavanzada.ui.componentes.Escuchas;
import taller2pavanzada.ui.componentes.Estilos;
import taller2pavanzada.ui.tema.TemaAhorro;

/**
 * Diálogo modal genérico con título, descripción, contenido y botones Cancelar / Aceptar.
 * Si la acción lanza {@link ValidacionException}, el mensaje se muestra dentro del diálogo
 * y este permanece abierto para que el usuario corrija el dato.
 */
public final class DialogoFormulario extends JDialog {

    private static final long serialVersionUID = 1L;

    /** Operación que se ejecuta al pulsar el botón principal. */
    @FunctionalInterface
    public interface Accion {
        void ejecutar();
    }

    private final JLabel error = Estilos.mensajeError();
    private final JComponent campoPrincipal;
    private final Accion accion;
    private boolean aceptado;

    private DialogoFormulario(Window padre, String titulo, String descripcion, JComponent contenido,
                              JComponent campoPrincipal, JButton botonAceptar, Accion accion) {
        super(padre, titulo, ModalityType.APPLICATION_MODAL);
        this.campoPrincipal = campoPrincipal;
        this.accion = accion;
        setDefaultCloseOperation(WindowConstants.DISPOSE_ON_CLOSE);
        setResizable(false);

        JPanel raiz = new JPanel(new BorderLayout(0, 16));
        raiz.setBackground(TemaAhorro.SUPERFICIE);
        raiz.setBorder(BorderFactory.createEmptyBorder(24, 28, 20, 28));

        JPanel encabezado = new JPanel(new BorderLayout(0, 6));
        encabezado.setOpaque(false);
        encabezado.add(Estilos.texto(titulo, "h3", TemaAhorro.TEXTO), BorderLayout.NORTH);
        if (descripcion != null) {
            encabezado.add(Estilos.descripcion(descripcion), BorderLayout.CENTER);
        }
        raiz.add(encabezado, BorderLayout.NORTH);

        JPanel centro = new JPanel(new BorderLayout());
        centro.setOpaque(false);
        centro.add(contenido, BorderLayout.CENTER);
        centro.add(error, BorderLayout.SOUTH);
        raiz.add(centro, BorderLayout.CENTER);

        JButton cancelar = Estilos.botonSecundario("Cancelar", null);
        cancelar.addActionListener(e -> dispose());
        botonAceptar.addActionListener(e -> intentarAceptar());
        JPanel botones = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        botones.setOpaque(false);
        botones.add(cancelar);
        botones.add(botonAceptar);
        raiz.add(botones, BorderLayout.SOUTH);

        getRootPane().setDefaultButton(botonAceptar);
        getRootPane().registerKeyboardAction(e -> dispose(),
                KeyStroke.getKeyStroke(KeyEvent.VK_ESCAPE, 0), JComponent.WHEN_IN_FOCUSED_WINDOW);

        if (campoPrincipal instanceof JTextComponent texto) {
            Escuchas.alEditar(texto, this::limpiarError);
        }

        setContentPane(raiz);
        pack();
        setSize(Math.max(getWidth(), 440), getHeight());
        setLocationRelativeTo(padre);
    }

    /**
     * Muestra el diálogo y bloquea hasta que se cierre.
     *
     * @return {@code true} si la acción se ejecutó sin errores
     */
    public static boolean mostrar(Component origen, String titulo, String descripcion, JComponent contenido,
                                  JComponent campoPrincipal, JButton botonAceptar, Accion accion) {
        Window padre = origen == null ? null : SwingUtilities.getWindowAncestor(origen);
        DialogoFormulario dialogo = new DialogoFormulario(padre, titulo, descripcion, contenido,
                campoPrincipal, botonAceptar, accion);
        if (campoPrincipal != null) {
            SwingUtilities.invokeLater(campoPrincipal::requestFocusInWindow);
        }
        dialogo.setVisible(true);
        return dialogo.aceptado;
    }

    private void intentarAceptar() {
        try {
            accion.ejecutar();
            aceptado = true;
            dispose();
        } catch (ValidacionException e) {
            Estilos.mostrarError(error, e.getMessage());
            if (campoPrincipal != null) {
                Estilos.marcarError(campoPrincipal, true);
                campoPrincipal.requestFocusInWindow();
            }
        }
    }

    private void limpiarError() {
        Estilos.mostrarError(error, null);
        if (campoPrincipal != null) {
            Estilos.marcarError(campoPrincipal, false);
        }
    }
}
