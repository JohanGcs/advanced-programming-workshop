package taller2pavanzada.ui.componentes;

import java.awt.Color;
import java.awt.Image;
import java.util.List;

import javax.swing.Icon;

import com.formdev.flatlaf.extras.FlatSVGIcon;
import com.formdev.flatlaf.extras.FlatSVGUtils;

/** Iconos vectoriales de la aplicación (archivos SVG en {@code taller2pavanzada/ui/iconos}). */
public final class Iconos {

    public static final String AGREGAR = "agregar";
    public static final String CERRAR = "cerrar";
    public static final String DEPOSITAR = "depositar";
    public static final String RETIRAR = "retirar";
    public static final String INTERES = "interes";
    public static final String EDITAR = "editar";
    public static final String ELIMINAR = "eliminar";
    public static final String EXPORTAR = "exportar";
    public static final String PANEL = "panel";
    public static final String HISTORIAL = "historial";
    public static final String SIMULAR = "simular";
    public static final String COMPARAR = "comparar";
    public static final String INFO = "info";
    public static final String EXITO = "exito";
    public static final String ERROR = "error";
    public static final String CUENTA = "cuenta";
    public static final String CALENDARIO = "calendario";
    public static final String FILTRO = "filtro";

    private static final String RUTA = "taller2pavanzada/ui/iconos/";

    private Iconos() {
    }

    public static Icon de(String nombre, int tamano, Color color) {
        FlatSVGIcon icono = new FlatSVGIcon(RUTA + nombre + ".svg", tamano, tamano);
        icono.setColorFilter(new FlatSVGIcon.ColorFilter(original -> color));
        return icono;
    }

    public static Icon de(String nombre, Color color) {
        return de(nombre, 16, color);
    }

    /** Logotipo a color de la aplicación. */
    public static Icon logo(int tamano) {
        return new FlatSVGIcon(RUTA + "app.svg", tamano, tamano);
    }

    public static List<Image> iconosDeVentana() {
        return FlatSVGUtils.createWindowIconImages("/" + RUTA + "app.svg");
    }
}
