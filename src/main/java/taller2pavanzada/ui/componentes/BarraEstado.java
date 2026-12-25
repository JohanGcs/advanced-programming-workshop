package taller2pavanzada.ui.componentes;

import java.awt.BorderLayout;
import java.awt.Color;

import javax.swing.BorderFactory;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.Timer;

import taller2pavanzada.ui.tema.TemaAhorro;

/**
 * Barra inferior con avisos breves ("Depósito registrado…") que desaparecen solos,
 * y el estado del guardado automático a la derecha.
 */
public final class BarraEstado extends JPanel {

    private static final long serialVersionUID = 1L;
    private static final int DURACION_MS = 6000;

    public enum Tipo {
        INFO(Iconos.INFO, TemaAhorro.PRIMARIO),
        EXITO(Iconos.EXITO, TemaAhorro.EXITO),
        ERROR(Iconos.ERROR, TemaAhorro.PELIGRO);

        private final String icono;
        private final Color color;

        Tipo(String icono, Color color) {
            this.icono = icono;
            this.color = color;
        }
    }

    private final JLabel aviso = Estilos.texto(" ", null, TemaAhorro.TEXTO);
    private final JLabel guardado = Estilos.etiqueta(" ");
    private final Timer temporizador;

    public BarraEstado() {
        super(new BorderLayout(16, 0));
        setOpaque(true);
        setBackground(TemaAhorro.SUPERFICIE);
        setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(1, 0, 0, 0, TemaAhorro.BORDE),
                BorderFactory.createEmptyBorder(8, 24, 8, 24)));
        aviso.setIconTextGap(8);
        add(aviso, BorderLayout.CENTER);
        add(guardado, BorderLayout.EAST);

        temporizador = new Timer(DURACION_MS, e -> limpiar());
        temporizador.setRepeats(false);
    }

    public void mostrar(Tipo tipo, String mensaje) {
        aviso.setIcon(Iconos.de(tipo.icono, 14, tipo.color));
        aviso.setText(mensaje);
        aviso.setForeground(tipo == Tipo.ERROR ? TemaAhorro.PELIGRO : TemaAhorro.TEXTO);
        temporizador.restart();
    }

    public void setEstadoGuardado(String texto, boolean conError) {
        guardado.setText(texto);
        guardado.setForeground(conError ? TemaAhorro.PELIGRO : TemaAhorro.TEXTO_SECUNDARIO);
    }

    private void limpiar() {
        aviso.setIcon(null);
        aviso.setText(" ");
    }
}
