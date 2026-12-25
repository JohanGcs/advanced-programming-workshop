package taller2pavanzada.ui;

import java.awt.Color;
import java.awt.Component;
import java.awt.FlowLayout;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.geom.RoundRectangle2D;
import java.math.BigDecimal;
import java.time.LocalDateTime;

import javax.swing.BorderFactory;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTable;
import javax.swing.SwingConstants;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.TableCellRenderer;

import com.formdev.flatlaf.FlatClientProperties;
import com.formdev.flatlaf.ui.FlatUIUtils;
import com.formdev.flatlaf.util.UIScale;

import taller2pavanzada.dominio.Dinero;
import taller2pavanzada.dominio.TipoMovimiento;
import taller2pavanzada.ui.tema.TemaAhorro;

/** Renderizadores de celdas compartidos por las tablas de la aplicación. */
final class RenderizadoresTabla {

    private RenderizadoresTabla() {
    }

    /** Fecha y hora en formato dd/MM/yyyy HH:mm. */
    static final class Fecha extends DefaultTableCellRenderer {
        @Override
        public Component getTableCellRendererComponent(JTable tabla, Object valor, boolean seleccionada,
                                                       boolean foco, int fila, int columna) {
            Object texto = valor instanceof LocalDateTime fecha ? Formatos.FECHA_HORA.format(fecha) : valor;
            super.getTableCellRendererComponent(tabla, texto, seleccionada, false, fila, columna);
            setForeground(TemaAhorro.TEXTO_SECUNDARIO);
            return this;
        }
    }

    /** Dinero alineado a la derecha; opcionalmente con signo y color según sea ingreso o egreso. */
    static final class Moneda extends DefaultTableCellRenderer {
        private final boolean conSigno;
        private final boolean resaltar;

        Moneda(boolean conSigno, boolean resaltar) {
            this.conSigno = conSigno;
            this.resaltar = resaltar;
            setHorizontalAlignment(SwingConstants.TRAILING);
        }

        @Override
        public Component getTableCellRendererComponent(JTable tabla, Object valor, boolean seleccionada,
                                                       boolean foco, int fila, int columna) {
            String texto = "";
            Color color = TemaAhorro.TEXTO;
            if (valor instanceof BigDecimal monto) {
                if (conSigno) {
                    texto = (monto.signum() < 0 ? "− " : "+ ") + Dinero.formatear(monto.abs());
                    color = monto.signum() < 0 ? TemaAhorro.PELIGRO : TemaAhorro.EXITO;
                } else {
                    texto = Dinero.formatear(monto);
                }
            }
            super.getTableCellRendererComponent(tabla, texto, seleccionada, false, fila, columna);
            setForeground(color);
            putClientProperty(FlatClientProperties.STYLE, resaltar ? "font: $semibold.font" : null);
            return this;
        }
    }

    /** Etiqueta tipo "píldora" con el color del tipo de movimiento. */
    static final class Tipo implements TableCellRenderer {
        private final JPanel contenedor = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        private final Pildora pildora = new Pildora();

        Tipo() {
            contenedor.setBorder(BorderFactory.createEmptyBorder(UIScale.scale(7), UIScale.scale(12), 0, 0));
            contenedor.add(pildora);
        }

        @Override
        public Component getTableCellRendererComponent(JTable tabla, Object valor, boolean seleccionada,
                                                       boolean foco, int fila, int columna) {
            TipoMovimiento tipo = (TipoMovimiento) valor;
            contenedor.setBackground(seleccionada ? tabla.getSelectionBackground() : tabla.getBackground());
            pildora.setText(tipo == null ? "" : tipo.etiqueta());
            pildora.colores(tipo);
            return contenedor;
        }
    }

    static Color colorDe(TipoMovimiento tipo) {
        return switch (tipo) {
            case APERTURA -> TemaAhorro.TEXTO_SECUNDARIO;
            case DEPOSITO -> TemaAhorro.PRIMARIO;
            case RETIRO -> TemaAhorro.PELIGRO;
            case INTERES -> TemaAhorro.EXITO;
        };
    }

    static Color fondoDe(TipoMovimiento tipo) {
        return switch (tipo) {
            case APERTURA -> new Color(0xEEF1F6);
            case DEPOSITO -> TemaAhorro.PRIMARIO_SUAVE;
            case RETIRO -> TemaAhorro.PELIGRO_SUAVE;
            case INTERES -> TemaAhorro.EXITO_SUAVE;
        };
    }

    private static final class Pildora extends JLabel {
        private Color fondo = Color.WHITE;

        Pildora() {
            setBorder(BorderFactory.createEmptyBorder(2, 10, 2, 10));
            putClientProperty(FlatClientProperties.STYLE, "font: $semibold.font -1");
            setOpaque(false);
        }

        void colores(TipoMovimiento tipo) {
            if (tipo != null) {
                setForeground(colorDe(tipo));
                fondo = fondoDe(tipo);
            }
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            try {
                FlatUIUtils.setRenderingHints(g2);
                g2.setColor(fondo);
                g2.fill(new RoundRectangle2D.Float(0, 0, getWidth(), getHeight(), getHeight(), getHeight()));
            } finally {
                g2.dispose();
            }
            super.paintComponent(g);
        }
    }
}
