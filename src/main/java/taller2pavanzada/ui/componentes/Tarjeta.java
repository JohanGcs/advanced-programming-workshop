package taller2pavanzada.ui.componentes;

import java.awt.BasicStroke;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.LayoutManager;
import java.awt.RenderingHints;
import java.awt.geom.RoundRectangle2D;

import javax.swing.BorderFactory;
import javax.swing.JPanel;

import com.formdev.flatlaf.ui.FlatUIUtils;
import com.formdev.flatlaf.util.UIScale;

import taller2pavanzada.ui.tema.TemaAhorro;

/** Panel blanco con esquinas redondeadas y borde sutil; base visual de todo el panel financiero. */
public final class Tarjeta extends JPanel {

    private static final long serialVersionUID = 1L;
    private static final int RADIO = 14;

    private Color fondo = TemaAhorro.SUPERFICIE;
    private Color borde = TemaAhorro.BORDE;
    private float grosorBorde = 1f;

    public Tarjeta() {
        this(new BorderLayout(), 20);
    }

    public Tarjeta(LayoutManager layout, int relleno) {
        super(layout);
        setOpaque(false);
        setRelleno(relleno);
    }

    public final void setRelleno(int relleno) {
        setBorder(BorderFactory.createEmptyBorder(relleno, relleno, relleno, relleno));
    }

    public void setFondo(Color fondo) {
        this.fondo = fondo;
        repaint();
    }

    public void setBorde(Color borde, float grosor) {
        this.borde = borde;
        this.grosorBorde = grosor;
        repaint();
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        try {
            FlatUIUtils.setRenderingHints(g2);
            g2.setRenderingHint(RenderingHints.KEY_STROKE_CONTROL, RenderingHints.VALUE_STROKE_PURE);
            float radio = UIScale.scale((float) RADIO);
            float grosor = UIScale.scale(grosorBorde);
            float mitad = grosor / 2f;
            RoundRectangle2D forma = new RoundRectangle2D.Float(mitad, mitad,
                    getWidth() - grosor, getHeight() - grosor, radio, radio);
            g2.setColor(fondo);
            g2.fill(forma);
            if (borde != null && grosor > 0) {
                g2.setColor(borde);
                g2.setStroke(new BasicStroke(grosor));
                g2.draw(forma);
            }
        } finally {
            g2.dispose();
        }
        super.paintComponent(g);
    }
}
