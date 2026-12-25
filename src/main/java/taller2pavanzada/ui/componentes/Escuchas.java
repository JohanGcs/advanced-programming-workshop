package taller2pavanzada.ui.componentes;

import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.text.JTextComponent;

/** Atajos para registrar oyentes de Swing con lambdas. */
public final class Escuchas {

    private Escuchas() {
    }

    /** Ejecuta la acción cada vez que cambia el texto del campo. */
    public static void alEditar(JTextComponent campo, Runnable accion) {
        campo.getDocument().addDocumentListener(new DocumentListener() {
            @Override
            public void insertUpdate(DocumentEvent e) {
                accion.run();
            }

            @Override
            public void removeUpdate(DocumentEvent e) {
                accion.run();
            }

            @Override
            public void changedUpdate(DocumentEvent e) {
                accion.run();
            }
        });
    }
}
