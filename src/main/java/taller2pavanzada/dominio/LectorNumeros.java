package taller2pavanzada.dominio;

import java.math.BigDecimal;
import java.util.regex.Pattern;

/**
 * Convierte texto escrito por el usuario en números, aceptando las convenciones colombianas
 * ({@code 200.000,50}) y también el punto decimal ({@code 4.5}). Ignora {@code $}, {@code %} y espacios.
 *
 * <p>Reglas para un único tipo de separador: la coma siempre es decimal; el punto es separador de
 * miles cuando va seguido de exactamente tres dígitos ({@code 1.500} = 1500) y decimal en otro caso.
 */
public final class LectorNumeros {

    private static final Pattern RUIDO = Pattern.compile("[\\s\\u00A0$%]");
    private static final Pattern NUMERO = Pattern.compile("\\d+(\\.\\d+)?");

    private LectorNumeros() {
    }

    public static BigDecimal leerMonto(String texto) {
        return leer(texto, "Ingresa un monto.");
    }

    public static TasaInteres leerTasa(String texto) {
        return new TasaInteres(leer(texto, "Ingresa una tasa anual."));
    }

    /** Monto opcional: un campo vacío equivale a cero. */
    public static BigDecimal leerMontoOpcional(String texto) {
        return texto == null || texto.isBlank() ? Dinero.CERO : leerMonto(texto);
    }

    static BigDecimal leer(String texto, String mensajeVacio) {
        if (texto == null || texto.isBlank()) {
            throw new ValidacionException(mensajeVacio);
        }
        String limpio = RUIDO.matcher(texto).replaceAll("");
        boolean negativo = limpio.startsWith("-");
        if (negativo) {
            limpio = limpio.substring(1);
        }
        String normalizado = normalizarSeparadores(limpio);
        if (normalizado == null || !NUMERO.matcher(normalizado).matches()) {
            throw new ValidacionException("\"" + texto.strip() + "\" no es un número válido.");
        }
        BigDecimal valor = new BigDecimal(normalizado);
        return negativo ? valor.negate() : valor;
    }

    /** Devuelve el número con punto decimal y sin separadores de miles, o {@code null} si es ambiguo. */
    private static String normalizarSeparadores(String s) {
        int ultimaComa = s.lastIndexOf(',');
        int ultimoPunto = s.lastIndexOf('.');
        if (ultimaComa < 0 && ultimoPunto < 0) {
            return s;
        }

        char decimal;
        if (ultimaComa >= 0 && ultimoPunto >= 0) {
            decimal = ultimaComa > ultimoPunto ? ',' : '.';
        } else if (ultimaComa >= 0) {
            decimal = contar(s, ',') == 1 ? ',' : 0;
        } else {
            boolean tresDigitos = s.length() - ultimoPunto - 1 == 3;
            boolean empiezaEnCero = s.startsWith("0.");
            decimal = contar(s, '.') == 1 && (!tresDigitos || empiezaEnCero) ? '.' : 0;
        }
        char miles = switch (decimal) {
            case ',' -> '.';
            case '.' -> ',';
            default -> ultimaComa >= 0 ? ',' : '.';
        };

        String entera = s;
        String fraccion = null;
        if (decimal != 0) {
            int posicion = s.lastIndexOf(decimal);
            entera = s.substring(0, posicion);
            fraccion = s.substring(posicion + 1);
            if (entera.indexOf(decimal) >= 0 || fraccion.indexOf(miles) >= 0) {
                return null;
            }
        }
        if (entera.indexOf(miles) >= 0) {
            String grupo = Pattern.quote(String.valueOf(miles));
            if (!entera.matches("\\d{1,3}(" + grupo + "\\d{3})+")) {
                return null;
            }
            entera = entera.replace(String.valueOf(miles), "");
        }
        return fraccion == null ? entera : entera + "." + fraccion;
    }

    private static int contar(String s, char c) {
        return (int) s.chars().filter(ch -> ch == c).count();
    }
}
