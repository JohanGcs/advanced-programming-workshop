package taller2pavanzada.ui;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.awt.event.FocusAdapter;
import java.awt.event.FocusEvent;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.time.LocalDate;
import java.util.Optional;

import javax.swing.BorderFactory;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JSeparator;
import javax.swing.SwingConstants;

import com.formdev.flatlaf.FlatClientProperties;
import com.formdev.flatlaf.util.UIScale;

import taller2pavanzada.dominio.CuentaAhorro;
import taller2pavanzada.dominio.Dinero;
import taller2pavanzada.dominio.Movimiento;
import taller2pavanzada.dominio.TasaInteres;
import taller2pavanzada.ui.componentes.Estilos;
import taller2pavanzada.ui.componentes.Iconos;
import taller2pavanzada.ui.componentes.Tarjeta;
import taller2pavanzada.ui.tema.TemaAhorro;

/** Tarjeta resumida de una cuenta en la fila superior del panel. Se selecciona con clic, Enter o espacio. */
final class TarjetaCuenta {

    private static final int ANCHO = 280;

    private final Tarjeta panel = new Tarjeta(new BorderLayout(0, 12), 18);
    private final JLabel nombre = Estilos.texto("", "large", TemaAhorro.TEXTO);
    private final JLabel saldo = Estilos.cifra("", "h2");
    private final JLabel tasa = valor();
    private final JLabel interes = valor();
    private final JLabel ultimo = valor();
    private boolean seleccionada;
    private boolean encima;

    TarjetaCuenta(Runnable alSeleccionar) {
        nombre.putClientProperty(FlatClientProperties.STYLE, "font: $semibold.font +1");
        JLabel icono = new JLabel(Iconos.de(Iconos.CUENTA, 18, TemaAhorro.PRIMARIO));
        Tarjeta fondoIcono = new Tarjeta(new BorderLayout(), 7);
        fondoIcono.setFondo(TemaAhorro.PRIMARIO_SUAVE);
        fondoIcono.setBorde(null, 0);
        fondoIcono.add(icono);

        JPanel cabecera = new JPanel(new BorderLayout(10, 0));
        cabecera.setOpaque(false);
        cabecera.add(fondoIcono, BorderLayout.WEST);
        cabecera.add(nombre, BorderLayout.CENTER);

        JPanel cuerpo = new JPanel(new BorderLayout(0, 4));
        cuerpo.setOpaque(false);
        cuerpo.add(Estilos.etiqueta("Saldo actual"), BorderLayout.NORTH);
        cuerpo.add(saldo, BorderLayout.CENTER);

        JPanel datos = new JPanel(new GridBagLayout());
        datos.setOpaque(false);
        agregarFila(datos, 0, "Tasa anual", tasa);
        agregarFila(datos, 1, "Interés del mes", interes);
        agregarFila(datos, 2, "Último movimiento", ultimo);

        JPanel pie = new JPanel(new BorderLayout(0, 10));
        pie.setOpaque(false);
        JSeparator separador = new JSeparator();
        pie.add(separador, BorderLayout.NORTH);
        pie.add(datos, BorderLayout.CENTER);

        panel.add(cabecera, BorderLayout.NORTH);
        panel.add(cuerpo, BorderLayout.CENTER);
        panel.add(pie, BorderLayout.SOUTH);

        panel.setFocusable(true);
        panel.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));

        panel.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                panel.requestFocusInWindow();
                alSeleccionar.run();
            }

            @Override
            public void mouseEntered(MouseEvent e) {
                encima = true;
                pintarBorde();
            }

            @Override
            public void mouseExited(MouseEvent e) {
                encima = false;
                pintarBorde();
            }
        });
        panel.addKeyListener(new KeyAdapter() {
            @Override
            public void keyPressed(KeyEvent e) {
                if (e.getKeyCode() == KeyEvent.VK_ENTER || e.getKeyCode() == KeyEvent.VK_SPACE) {
                    alSeleccionar.run();
                }
            }
        });
        panel.addFocusListener(new FocusAdapter() {
            @Override
            public void focusGained(FocusEvent e) {
                pintarBorde();
            }

            @Override
            public void focusLost(FocusEvent e) {
                pintarBorde();
            }
        });
    }

    JComponent componente() {
        return panel;
    }

    void actualizar(CuentaAhorro cuenta, TasaInteres tasaActual, Optional<Movimiento> ultimoMovimiento,
                    boolean estaSeleccionada, LocalDate hoy) {
        nombre.setText(cuenta.getNombre());
        nombre.setToolTipText(cuenta.getNombre());
        saldo.setText(Dinero.formatear(cuenta.getSaldo()));
        tasa.setText(tasaActual.formatear());
        interes.setText("+ " + Dinero.formatear(cuenta.calcularInteresMensual(tasaActual)));
        interes.setForeground(TemaAhorro.EXITO);
        ultimo.setText(ultimoMovimiento
                .map(m -> m.tipo().etiqueta() + " · " + Formatos.fechaRelativa(m.fecha(), hoy))
                .orElse("Sin movimientos"));
        panel.getAccessibleContext().setAccessibleName("Cuenta " + cuenta.getNombre() + ", saldo " + saldo.getText());
        seleccionada = estaSeleccionada;
        pintarBorde();
        ajustarTamano();
    }

    /** Ancho fijo para que todas las tarjetas sean iguales; los nombres largos se recortan con "...". */
    private void ajustarTamano() {
        panel.setPreferredSize(null);
        Dimension tamano = new Dimension(UIScale.scale(ANCHO), panel.getPreferredSize().height);
        panel.setPreferredSize(tamano);
        panel.setMaximumSize(tamano);
    }

    private void pintarBorde() {
        if (seleccionada) {
            panel.setBorde(TemaAhorro.PRIMARIO, 2f);
        } else if (encima || panel.isFocusOwner()) {
            panel.setBorde(new Color(0xB8C3D3), 1f);
        } else {
            panel.setBorde(TemaAhorro.BORDE, 1f);
        }
    }

    private static JLabel valor() {
        JLabel etiqueta = Estilos.texto("", "small", TemaAhorro.TEXTO);
        etiqueta.putClientProperty(FlatClientProperties.STYLE, "font: $semibold.font -1");
        etiqueta.setHorizontalAlignment(SwingConstants.TRAILING);
        return etiqueta;
    }

    private static void agregarFila(JPanel panel, int fila, String texto, JLabel valor) {
        GridBagConstraints c = new GridBagConstraints();
        c.gridy = fila;
        c.insets = new Insets(fila == 0 ? 0 : 6, 0, 0, 0);
        c.anchor = GridBagConstraints.WEST;
        c.gridx = 0;
        panel.add(Estilos.etiqueta(texto), c);
        c.gridx = 1;
        c.weightx = 1;
        c.anchor = GridBagConstraints.EAST;
        panel.add(valor, c);
        panel.setBorder(BorderFactory.createEmptyBorder());
    }
}
