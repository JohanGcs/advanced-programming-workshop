package taller2pavanzada.ui.componentes;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.GradientPaint;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.geom.Ellipse2D;
import java.awt.geom.Line2D;
import java.awt.geom.Path2D;
import java.awt.geom.RoundRectangle2D;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

import javax.swing.JComponent;
import javax.swing.UIManager;

import com.formdev.flatlaf.ui.FlatUIUtils;
import com.formdev.flatlaf.util.UIScale;

import taller2pavanzada.dominio.Dinero;
import taller2pavanzada.ui.tema.TemaAhorro;

/**
 * Gráfica de líneas dibujada con Java2D. Admite varias series, ejes con valores "redondos" y un
 * indicador al pasar el mouse que muestra los valores exactos del punto más cercano.
 */
public final class GraficoLinea extends JComponent {

    private static final long serialVersionUID = 1L;

    /** Una serie de valores; todas las series deben tener tantos valores como etiquetas del eje X. */
    public record Serie(String nombre, Color color, List<BigDecimal> valores) {
        public Serie {
            Objects.requireNonNull(color, "color");
            valores = List.copyOf(valores);
        }
    }

    private static final int MARCAS_Y = 4;
    private static final int MAX_ETIQUETAS_X = 7;
    private static final int MAX_PUNTOS_VISIBLES = 36;

    private List<String> etiquetasX = List.of();
    private List<String> detalles = List.of();
    private List<Serie> series = List.of();
    private String mensajeVacio = "Sin datos para mostrar";
    private boolean rellenarArea = true;
    private int indiceResaltado = -1;

    // Geometría del último dibujo, usada para ubicar el mouse.
    private double areaIzquierda;
    private double areaAncho;

    public GraficoLinea() {
        setOpaque(false);
        setPreferredSize(new Dimension(UIScale.scale(480), UIScale.scale(260)));
        setMinimumSize(new Dimension(UIScale.scale(240), UIScale.scale(160)));
        MouseAdapter raton = new MouseAdapter() {
            @Override
            public void mouseMoved(MouseEvent e) {
                actualizarResaltado(e.getX());
            }

            @Override
            public void mouseExited(MouseEvent e) {
                if (indiceResaltado != -1) {
                    indiceResaltado = -1;
                    repaint();
                }
            }
        };
        addMouseListener(raton);
        addMouseMotionListener(raton);
    }

    public void setDatos(List<String> etiquetasX, List<Serie> series) {
        setDatos(etiquetasX, etiquetasX, series);
    }

    /**
     * @param detalles texto que encabeza el recuadro al pasar el mouse por cada punto
     *                 (puede ser más descriptivo que la etiqueta del eje)
     */
    public void setDatos(List<String> etiquetasX, List<String> detalles, List<Serie> series) {
        if (detalles.size() != etiquetasX.size()) {
            throw new IllegalArgumentException("Los detalles no coinciden con el eje X");
        }
        for (Serie serie : series) {
            if (serie.valores().size() != etiquetasX.size()) {
                throw new IllegalArgumentException("La serie '" + serie.nombre() + "' no coincide con el eje X");
            }
        }
        this.detalles = List.copyOf(detalles);
        this.etiquetasX = List.copyOf(etiquetasX);
        this.series = List.copyOf(series);
        this.indiceResaltado = -1;
        repaint();
    }

    public void setMensajeVacio(String mensajeVacio) {
        this.mensajeVacio = mensajeVacio;
        repaint();
    }

    public void setRellenarArea(boolean rellenarArea) {
        this.rellenarArea = rellenarArea;
        repaint();
    }

    private void actualizarResaltado(int x) {
        int puntos = etiquetasX.size();
        int nuevo = -1;
        if (puntos > 0 && areaAncho > 0) {
            double relativo = (x - areaIzquierda) / areaAncho;
            nuevo = puntos == 1 ? 0 : (int) Math.round(relativo * (puntos - 1));
            nuevo = Math.max(0, Math.min(puntos - 1, nuevo));
        }
        if (nuevo != indiceResaltado) {
            indiceResaltado = nuevo;
            repaint();
        }
    }

    // ---------------------------------------------------------------- dibujo

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        try {
            FlatUIUtils.setRenderingHints(g2);
            g2.setRenderingHint(RenderingHints.KEY_STROKE_CONTROL, RenderingHints.VALUE_STROKE_PURE);
            if (etiquetasX.isEmpty() || series.isEmpty()) {
                dibujarVacio(g2);
            } else {
                dibujarGrafica(g2);
            }
        } finally {
            g2.dispose();
        }
    }

    private void dibujarVacio(Graphics2D g2) {
        g2.setFont(fuenteBase());
        g2.setColor(TemaAhorro.TEXTO_TENUE);
        FontMetrics fm = g2.getFontMetrics();
        int x = (getWidth() - fm.stringWidth(mensajeVacio)) / 2;
        int y = (getHeight() + fm.getAscent()) / 2 - fm.getDescent();
        g2.drawString(mensajeVacio, x, y);
    }

    private void dibujarGrafica(Graphics2D g2) {
        Font fuenteEje = fuenteBase().deriveFont(fuenteBase().getSize2D() - 1f);
        g2.setFont(fuenteEje);
        FontMetrics fm = g2.getFontMetrics();

        Escala escala = Escala.calcular(series);
        List<String> textosY = new ArrayList<>();
        int anchoEtiquetasY = 0;
        for (int i = 0; i <= MARCAS_Y; i++) {
            String texto = Dinero.formatearCompacto(BigDecimal.valueOf(escala.minimo + escala.paso * i));
            textosY.add(texto);
            anchoEtiquetasY = Math.max(anchoEtiquetasY, fm.stringWidth(texto));
        }

        boolean conLeyenda = series.size() > 1;
        double izquierda = anchoEtiquetasY + UIScale.scale(14);
        double derecha = getWidth() - UIScale.scale(16);
        double arriba = UIScale.scale(conLeyenda ? 34 : 12);
        double abajo = getHeight() - fm.getHeight() - UIScale.scale(12);
        double ancho = Math.max(1, derecha - izquierda);
        double alto = Math.max(1, abajo - arriba);
        areaIzquierda = izquierda;
        areaAncho = ancho;

        // Cuadrícula horizontal y etiquetas del eje Y.
        g2.setStroke(new BasicStroke(UIScale.scale(1f)));
        for (int i = 0; i <= MARCAS_Y; i++) {
            double y = abajo - alto * i / MARCAS_Y;
            g2.setColor(i == 0 ? TemaAhorro.BORDE : new Color(0xEEF1F6));
            g2.draw(new Line2D.Double(izquierda, y, derecha, y));
            g2.setColor(TemaAhorro.TEXTO_SECUNDARIO);
            String texto = textosY.get(i);
            g2.drawString(texto, (float) (izquierda - UIScale.scale(10) - fm.stringWidth(texto)),
                    (float) (y + fm.getAscent() / 2.0 - 2));
        }

        // Etiquetas del eje X (un subconjunto equiespaciado para que no se solapen).
        int puntos = etiquetasX.size();
        int salto = Math.max(1, (int) Math.ceil(puntos / (double) MAX_ETIQUETAS_X));
        g2.setColor(TemaAhorro.TEXTO_SECUNDARIO);
        for (int i = 0; i < puntos; i += salto) {
            dibujarEtiquetaX(g2, fm, i, izquierda, ancho, abajo, derecha);
        }
        if ((puntos - 1) % salto != 0 && puntos > 1) {
            dibujarEtiquetaX(g2, fm, puntos - 1, izquierda, ancho, abajo, derecha);
        }

        // Series.
        for (int s = series.size() - 1; s >= 0; s--) {
            dibujarSerie(g2, series.get(s), escala, izquierda, ancho, arriba, alto, abajo, s == 0 && series.size() == 1);
        }

        if (conLeyenda) {
            dibujarLeyenda(g2, izquierda);
        }
        if (indiceResaltado >= 0 && indiceResaltado < puntos) {
            dibujarResaltado(g2, escala, izquierda, ancho, arriba, alto, abajo);
        }
    }

    private void dibujarEtiquetaX(Graphics2D g2, FontMetrics fm, int indice, double izquierda, double ancho,
                                  double abajo, double derecha) {
        String texto = etiquetasX.get(indice);
        double x = xDe(indice, izquierda, ancho);
        float posicion = (float) Math.max(izquierda - UIScale.scale(4),
                Math.min(derecha - fm.stringWidth(texto), x - fm.stringWidth(texto) / 2.0));
        g2.drawString(texto, posicion, (float) (abajo + UIScale.scale(8) + fm.getAscent()));
    }

    private void dibujarSerie(Graphics2D g2, Serie serie, Escala escala, double izquierda, double ancho,
                              double arriba, double alto, double abajo, boolean conArea) {
        int puntos = serie.valores().size();
        Path2D linea = new Path2D.Double();
        for (int i = 0; i < puntos; i++) {
            double x = xDe(i, izquierda, ancho);
            double y = yDe(serie.valores().get(i), escala, arriba, alto);
            if (i == 0) {
                linea.moveTo(x, y);
            } else {
                linea.lineTo(x, y);
            }
        }

        if (conArea && rellenarArea && puntos > 1) {
            Path2D area = new Path2D.Double(linea);
            area.lineTo(xDe(puntos - 1, izquierda, ancho), abajo);
            area.lineTo(xDe(0, izquierda, ancho), abajo);
            area.closePath();
            Color c = serie.color();
            g2.setPaint(new GradientPaint(0, (float) arriba, new Color(c.getRed(), c.getGreen(), c.getBlue(), 56),
                    0, (float) abajo, new Color(c.getRed(), c.getGreen(), c.getBlue(), 0)));
            g2.fill(area);
        }

        g2.setColor(serie.color());
        g2.setStroke(new BasicStroke(UIScale.scale(2.4f), BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g2.draw(linea);

        if (puntos <= MAX_PUNTOS_VISIBLES) {
            double radio = UIScale.scale(puntos == 1 ? 5f : 3.2f);
            for (int i = 0; i < puntos; i++) {
                double x = xDe(i, izquierda, ancho);
                double y = yDe(serie.valores().get(i), escala, arriba, alto);
                Ellipse2D punto = new Ellipse2D.Double(x - radio, y - radio, radio * 2, radio * 2);
                g2.setColor(TemaAhorro.SUPERFICIE);
                g2.fill(punto);
                g2.setColor(serie.color());
                g2.setStroke(new BasicStroke(UIScale.scale(2f)));
                g2.draw(punto);
            }
        }
    }

    private void dibujarLeyenda(Graphics2D g2, double izquierda) {
        g2.setFont(fuenteBase());
        FontMetrics fm = g2.getFontMetrics();
        double x = izquierda;
        double y = UIScale.scale(8);
        double lado = UIScale.scale(10);
        for (Serie serie : series) {
            g2.setColor(serie.color());
            g2.fill(new RoundRectangle2D.Double(x, y + (fm.getHeight() - lado) / 2, lado, lado, lado / 2, lado / 2));
            g2.setColor(TemaAhorro.TEXTO);
            g2.drawString(serie.nombre(), (float) (x + lado + UIScale.scale(6)), (float) (y + fm.getAscent()));
            x += lado + UIScale.scale(6) + fm.stringWidth(serie.nombre()) + UIScale.scale(18);
        }
    }

    private void dibujarResaltado(Graphics2D g2, Escala escala, double izquierda, double ancho,
                                  double arriba, double alto, double abajo) {
        double x = xDe(indiceResaltado, izquierda, ancho);
        g2.setColor(new Color(0x94A3B8));
        g2.setStroke(new BasicStroke(UIScale.scale(1f), BasicStroke.CAP_BUTT, BasicStroke.JOIN_MITER, 10f,
                new float[] {UIScale.scale(4f), UIScale.scale(4f)}, 0f));
        g2.draw(new Line2D.Double(x, arriba, x, abajo));

        double radio = UIScale.scale(5f);
        for (Serie serie : series) {
            double y = yDe(serie.valores().get(indiceResaltado), escala, arriba, alto);
            Ellipse2D punto = new Ellipse2D.Double(x - radio, y - radio, radio * 2, radio * 2);
            g2.setColor(serie.color());
            g2.fill(punto);
            g2.setColor(TemaAhorro.SUPERFICIE);
            g2.setStroke(new BasicStroke(UIScale.scale(2f)));
            g2.draw(punto);
        }

        // Recuadro con los valores exactos.
        Font fuente = fuenteBase();
        Font negrita = fuente.deriveFont(Font.BOLD);
        FontMetrics fm = g2.getFontMetrics(fuente);
        List<String> lineas = new ArrayList<>();
        for (Serie serie : series) {
            String valor = Dinero.formatear(serie.valores().get(indiceResaltado));
            lineas.add(series.size() > 1 ? serie.nombre() + ": " + valor : valor);
        }
        String encabezado = detalles.get(indiceResaltado);
        int anchoTexto = g2.getFontMetrics(negrita).stringWidth(encabezado);
        for (String linea : lineas) {
            anchoTexto = Math.max(anchoTexto, fm.stringWidth(linea) + (series.size() > 1 ? UIScale.scale(14) : 0));
        }
        double relleno = UIScale.scale(10);
        double anchoCaja = anchoTexto + relleno * 2;
        double altoCaja = fm.getHeight() * (lineas.size() + 1) + relleno * 2 - UIScale.scale(2);
        double cajaX = x + UIScale.scale(12);
        if (cajaX + anchoCaja > getWidth() - UIScale.scale(4)) {
            cajaX = x - UIScale.scale(12) - anchoCaja;
        }
        double cajaY = arriba + UIScale.scale(4);

        RoundRectangle2D caja = new RoundRectangle2D.Double(cajaX, cajaY, anchoCaja, altoCaja,
                UIScale.scale(10), UIScale.scale(10));
        g2.setColor(new Color(0x13294B));
        g2.fill(caja);
        float texto = (float) (cajaY + relleno + fm.getAscent());
        g2.setFont(negrita);
        g2.setColor(Color.WHITE);
        g2.drawString(encabezado, (float) (cajaX + relleno), texto);
        g2.setFont(fuente);
        for (int i = 0; i < lineas.size(); i++) {
            texto += fm.getHeight();
            float inicio = (float) (cajaX + relleno);
            if (series.size() > 1) {
                double lado = UIScale.scale(8);
                g2.setColor(series.get(i).color().brighter());
                g2.fill(new Ellipse2D.Double(inicio, texto - fm.getAscent() / 2.0 - lado / 2 + 1, lado, lado));
                inicio += UIScale.scale(14);
            }
            g2.setColor(new Color(0xE2E8F0));
            g2.drawString(lineas.get(i), inicio, texto);
        }
    }

    private double xDe(int indice, double izquierda, double ancho) {
        int puntos = etiquetasX.size();
        return puntos <= 1 ? izquierda + ancho / 2 : izquierda + ancho * indice / (puntos - 1);
    }

    private static double yDe(BigDecimal valor, Escala escala, double arriba, double alto) {
        double rango = escala.paso * MARCAS_Y;
        return arriba + alto - (valor.doubleValue() - escala.minimo) / rango * alto;
    }

    private static Font fuenteBase() {
        Font fuente = UIManager.getFont("Label.font");
        return fuente != null ? fuente : new Font(Font.SANS_SERIF, Font.PLAIN, 12);
    }

    /** Rango del eje Y con un paso "redondo" (1, 2, 2.5 o 5 por potencia de 10). Solo se usa para dibujar. */
    private record Escala(double minimo, double paso) {

        static Escala calcular(List<Serie> series) {
            double min = Double.MAX_VALUE;
            double max = -Double.MAX_VALUE;
            for (Serie serie : series) {
                for (BigDecimal valor : serie.valores()) {
                    min = Math.min(min, valor.doubleValue());
                    max = Math.max(max, valor.doubleValue());
                }
            }
            if (max - min < 1e-9) {
                double margen = Math.max(1, Math.abs(max) * 0.1);
                min -= margen;
                max += margen;
            }
            if (min >= 0 && min - (max - min) * 0.15 < 0) {
                min = 0;
            }
            double paso = pasoRedondo((max - min) / MARCAS_Y);
            double inicio = Math.floor(min / paso) * paso;
            while (inicio + paso * MARCAS_Y < max) {
                paso = pasoRedondo(paso * 1.01);
                inicio = Math.floor(min / paso) * paso;
            }
            return new Escala(inicio, paso);
        }

        private static double pasoRedondo(double bruto) {
            double potencia = Math.pow(10, Math.floor(Math.log10(bruto)));
            double fraccion = bruto / potencia;
            double base;
            if (fraccion <= 1) {
                base = 1;
            } else if (fraccion <= 2) {
                base = 2;
            } else if (fraccion <= 2.5) {
                base = 2.5;
            } else if (fraccion <= 5) {
                base = 5;
            } else {
                base = 10;
            }
            return base * potencia;
        }
    }
}
