package taller2pavanzada.ui.componentes;

import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.Rectangle;

import javax.swing.BorderFactory;
import javax.swing.JComponent;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.ScrollPaneConstants;
import javax.swing.Scrollable;

import com.formdev.flatlaf.util.UIScale;

/**
 * Contenedor para usar dentro de un {@link JScrollPane}: ocupa siempre el ancho visible, se estira
 * en altura cuando sobra espacio y solo pide desplazamiento vertical cuando el contenido no cabe.
 */
public final class PanelDesplazable extends JPanel implements Scrollable {

    private PanelDesplazable(JComponent contenido) {
        super(new BorderLayout());
        setOpaque(false);
        add(contenido);
    }

    /** Envuelve el contenido en un panel con desplazamiento vertical y sin bordes. */
    public static JScrollPane envolver(JComponent contenido) {
        JScrollPane desplazamiento = new JScrollPane(new PanelDesplazable(contenido),
                ScrollPaneConstants.VERTICAL_SCROLLBAR_AS_NEEDED, ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);
        desplazamiento.setBorder(BorderFactory.createEmptyBorder());
        desplazamiento.setOpaque(false);
        desplazamiento.getViewport().setOpaque(false);
        desplazamiento.getVerticalScrollBar().setUnitIncrement(UIScale.scale(16));
        return desplazamiento;
    }

    @Override
    public Dimension getPreferredSize() {
        Dimension preferido = super.getPreferredSize();
        Dimension minimo = getMinimumSize();
        return new Dimension(preferido.width, Math.max(preferido.height, minimo.height));
    }

    @Override
    public Dimension getPreferredScrollableViewportSize() {
        return getPreferredSize();
    }

    @Override
    public int getScrollableUnitIncrement(Rectangle visible, int orientacion, int direccion) {
        return UIScale.scale(16);
    }

    @Override
    public int getScrollableBlockIncrement(Rectangle visible, int orientacion, int direccion) {
        return visible.height;
    }

    @Override
    public boolean getScrollableTracksViewportWidth() {
        return true;
    }

    @Override
    public boolean getScrollableTracksViewportHeight() {
        return getParent() != null && getParent().getHeight() > getPreferredSize().height;
    }
}
