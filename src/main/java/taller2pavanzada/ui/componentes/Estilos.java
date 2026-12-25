package taller2pavanzada.ui.componentes;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Cursor;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JTextField;
import javax.swing.SwingConstants;

import com.formdev.flatlaf.FlatClientProperties;

import taller2pavanzada.ui.tema.TemaAhorro;

/**
 * Fábrica de componentes con estilos consistentes. Centraliza tipografía y botones para que
 * toda la interfaz use la misma jerarquía visual.
 */
public final class Estilos {

    private Estilos() {
    }

    // ---------------------------------------------------------------- texto

    /** Texto con una clase tipográfica de FlatLaf: {@code h0}…{@code h4}, {@code large}, {@code small}, etc. */
    public static JLabel texto(String contenido, String claseTipografica, Color color) {
        JLabel etiqueta = new JLabel(contenido);
        if (claseTipografica != null) {
            etiqueta.putClientProperty(FlatClientProperties.STYLE_CLASS, claseTipografica);
        }
        if (color != null) {
            etiqueta.setForeground(color);
        }
        return etiqueta;
    }

    public static JLabel titulo(String contenido) {
        return texto(contenido, "h2", TemaAhorro.TEXTO);
    }

    public static JLabel subtitulo(String contenido) {
        return texto(contenido, "h4", TemaAhorro.TEXTO);
    }

    /** Etiqueta pequeña y tenue, como "Tasa anual" o "Interés del mes". */
    public static JLabel etiqueta(String contenido) {
        return texto(contenido, "small", TemaAhorro.TEXTO_SECUNDARIO);
    }

    public static JLabel descripcion(String contenido) {
        return texto(contenido, null, TemaAhorro.TEXTO_SECUNDARIO);
    }

    /** Cifra destacada (saldo principal). */
    public static JLabel cifra(String contenido, String claseTipografica) {
        JLabel etiqueta = texto(contenido, claseTipografica, TemaAhorro.TEXTO);
        etiqueta.setHorizontalAlignment(SwingConstants.LEADING);
        return etiqueta;
    }

    /** Tarjeta de indicador: título pequeño, cifra destacada y nota opcional. */
    public static Tarjeta indicador(String titulo, JLabel valor, JLabel nota) {
        return indicador(etiqueta(titulo), valor, nota);
    }

    /** Variante con un título que puede cambiar después (usa {@link #etiqueta(String)} para crearlo). */
    public static Tarjeta indicador(JLabel titulo, JLabel valor, JLabel nota) {
        Tarjeta tarjeta = new Tarjeta(new BorderLayout(0, 6), 18);
        tarjeta.add(titulo, BorderLayout.NORTH);
        tarjeta.add(valor, BorderLayout.CENTER);
        if (nota != null) {
            tarjeta.add(nota, BorderLayout.SOUTH);
        }
        return tarjeta;
    }

    /** Recuadro informativo de fondo ámbar suave (por ejemplo, la advertencia de simulación). */
    public static Tarjeta aviso(String titulo, String texto, int anchoTexto) {
        JLabel contenido = new JLabel("<html><body style='width:" + anchoTexto + "px'><b>" + titulo + "</b><br>"
                + texto + "</body></html>");
        contenido.setForeground(new Color(0x7C4A03));
        contenido.putClientProperty(FlatClientProperties.STYLE_CLASS, "small");
        JLabel icono = new JLabel(Iconos.de(Iconos.INFO, 16, TemaAhorro.ADVERTENCIA));
        icono.setVerticalAlignment(JLabel.TOP);
        Tarjeta tarjeta = new Tarjeta(new BorderLayout(10, 0), 12);
        tarjeta.setFondo(TemaAhorro.ADVERTENCIA_SUAVE);
        tarjeta.setBorde(new Color(0xF5D9A8), 1f);
        tarjeta.add(icono, BorderLayout.WEST);
        tarjeta.add(contenido, BorderLayout.CENTER);
        return tarjeta;
    }

    // ---------------------------------------------------------------- botones

    public static JButton botonPrimario(String texto, String icono) {
        return botonRelleno(texto, icono, TemaAhorro.PRIMARIO, TemaAhorro.PRIMARIO_HOVER);
    }

    /** Botón verde para acciones positivas (depositar, aplicar interés). */
    public static JButton botonPositivo(String texto, String icono) {
        return botonRelleno(texto, icono, TemaAhorro.EXITO, TemaAhorro.EXITO_HOVER);
    }

    public static JButton botonSecundario(String texto, String icono) {
        JButton boton = new JButton(texto);
        if (icono != null) {
            boton.setIcon(Iconos.de(icono, TemaAhorro.TEXTO));
        }
        boton.putClientProperty(FlatClientProperties.STYLE, "font: $semibold.font; iconTextGap: 8");
        boton.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return boton;
    }

    /** Botón sin borde, para acciones discretas como "Renombrar". */
    public static JButton botonDiscreto(String texto, String icono, Color color) {
        JButton boton = new JButton(texto);
        if (icono != null) {
            boton.setIcon(Iconos.de(icono, color));
        }
        boton.setForeground(color);
        boton.putClientProperty(FlatClientProperties.BUTTON_TYPE, FlatClientProperties.BUTTON_TYPE_BORDERLESS);
        boton.putClientProperty(FlatClientProperties.STYLE, "font: $semibold.font; iconTextGap: 6; margin: 6,10,6,10");
        boton.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return boton;
    }

    /** Botón de solo icono con texto de ayuda. */
    public static JButton botonIcono(String icono, String ayuda, Color color) {
        JButton boton = new JButton(Iconos.de(icono, color));
        boton.setToolTipText(ayuda);
        boton.getAccessibleContext().setAccessibleName(ayuda);
        boton.putClientProperty(FlatClientProperties.BUTTON_TYPE, FlatClientProperties.BUTTON_TYPE_TOOLBAR_BUTTON);
        boton.putClientProperty(FlatClientProperties.STYLE, "margin: 6,6,6,6");
        boton.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return boton;
    }

    private static JButton botonRelleno(String texto, String icono, Color fondo, Color hover) {
        JButton boton = new JButton(texto);
        if (icono != null) {
            boton.setIcon(Iconos.de(icono, Color.WHITE));
        }
        boton.putClientProperty(FlatClientProperties.STYLE,
                "background: " + TemaAhorro.hex(fondo) + ";"
                        + "foreground: #FFFFFF;"
                        + "hoverBackground: " + TemaAhorro.hex(hover) + ";"
                        + "pressedBackground: " + TemaAhorro.hex(hover.darker()) + ";"
                        + "borderWidth: 0;"
                        + "focusedBorderColor: " + TemaAhorro.hex(fondo) + ";"
                        // Mismos colores cuando es el botón por defecto de un diálogo.
                        + "default.background: " + TemaAhorro.hex(fondo) + ";"
                        + "default.foreground: #FFFFFF;"
                        + "default.hoverBackground: " + TemaAhorro.hex(hover) + ";"
                        + "default.pressedBackground: " + TemaAhorro.hex(hover.darker()) + ";"
                        + "default.focusedBackground: " + TemaAhorro.hex(fondo) + ";"
                        + "default.borderWidth: 0;"
                        + "font: $semibold.font;"
                        + "iconTextGap: 8");
        boton.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return boton;
    }

    // ---------------------------------------------------------------- campos

    public static JTextField campo(String marcador, int columnas) {
        JTextField campo = new JTextField(columnas);
        campo.putClientProperty(FlatClientProperties.PLACEHOLDER_TEXT, marcador);
        return campo;
    }

    /** Resalta el campo en rojo (FlatLaf "outline") o lo devuelve a la normalidad. */
    public static void marcarError(JComponent componente, boolean conError) {
        componente.putClientProperty(FlatClientProperties.OUTLINE, conError ? FlatClientProperties.OUTLINE_ERROR : null);
    }

    /** Etiqueta para mensajes de validación; queda vacía hasta que haya un error. */
    public static JLabel mensajeError() {
        JLabel etiqueta = texto(" ", "small", TemaAhorro.PELIGRO);
        etiqueta.setBorder(BorderFactory.createEmptyBorder(4, 2, 0, 0));
        return etiqueta;
    }

    public static void mostrarError(JLabel etiqueta, String mensaje) {
        boolean hay = mensaje != null && !mensaje.isBlank();
        etiqueta.setText(hay ? mensaje : " ");
        etiqueta.setIcon(hay ? Iconos.de(Iconos.ERROR, 12, TemaAhorro.PELIGRO) : null);
    }
}
