package taller2pavanzada.ui.tema;

import java.awt.Color;

import com.formdev.flatlaf.FlatLaf;
import com.formdev.flatlaf.FlatLightLaf;
import com.formdev.flatlaf.fonts.inter.FlatInterFont;

/**
 * Tema visual de la aplicación basado en FlatLaf. Los valores de los componentes se definen en
 * {@code TemaAhorro.properties} (mismo paquete), que FlatLaf carga automáticamente.
 */
public final class TemaAhorro extends FlatLightLaf {

    private static final long serialVersionUID = 1L;

    public static final String NOMBRE = "Panel de Ahorro";

    // Paleta sobria: fondo gris claro, tarjetas blancas, texto azul oscuro y verde para lo positivo.
    public static final Color FONDO = new Color(0xF3F5F9);
    public static final Color SUPERFICIE = Color.WHITE;
    public static final Color SUPERFICIE_SUAVE = new Color(0xF8FAFC);
    public static final Color BORDE = new Color(0xE3E8EF);
    public static final Color TEXTO = new Color(0x13294B);
    public static final Color TEXTO_SECUNDARIO = new Color(0x64748B);
    public static final Color TEXTO_TENUE = new Color(0x94A3B8);
    public static final Color PRIMARIO = new Color(0x1E40AF);
    public static final Color PRIMARIO_HOVER = new Color(0x1E3A8A);
    public static final Color PRIMARIO_SUAVE = new Color(0xE8EEFC);
    public static final Color EXITO = new Color(0x15803D);
    public static final Color EXITO_HOVER = new Color(0x166534);
    public static final Color EXITO_SUAVE = new Color(0xE7F6EC);
    public static final Color PELIGRO = new Color(0xB91C1C);
    public static final Color PELIGRO_SUAVE = new Color(0xFDECEC);
    public static final Color ADVERTENCIA = new Color(0xB45309);
    public static final Color ADVERTENCIA_SUAVE = new Color(0xFEF3E2);

    /** Colores para distinguir series en las gráficas comparativas. */
    public static final Color[] SERIES = {
            PRIMARIO, EXITO, new Color(0xC2410C), new Color(0x7C3AED)
    };

    /** Instala la fuente Inter y el tema. Debe llamarse antes de crear cualquier componente Swing. */
    public static void instalar() {
        FlatInterFont.install();
        FlatLaf.setPreferredFontFamily(FlatInterFont.FAMILY);
        FlatLaf.setPreferredLightFontFamily(FlatInterFont.FAMILY_LIGHT);
        FlatLaf.setPreferredSemiboldFontFamily(FlatInterFont.FAMILY_SEMIBOLD);
        FlatLaf.setup(new TemaAhorro());
    }

    @Override
    public String getName() {
        return NOMBRE;
    }

    /** Representación {@code #RRGGBB} para usar en estilos de FlatLaf. */
    public static String hex(Color color) {
        return String.format("#%06X", color.getRGB() & 0xFFFFFF);
    }
}
