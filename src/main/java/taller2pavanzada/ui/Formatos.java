package taller2pavanzada.ui;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.YearMonth;
import java.time.format.DateTimeFormatter;

import taller2pavanzada.dominio.Dinero;

/** Formatos de fecha usados en la interfaz (español de Colombia). */
public final class Formatos {

    public static final DateTimeFormatter FECHA_HORA = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm", Dinero.LOCALE);
    public static final DateTimeFormatter FECHA = DateTimeFormatter.ofPattern("dd/MM/yyyy", Dinero.LOCALE);
    public static final DateTimeFormatter FECHA_LARGA = DateTimeFormatter.ofPattern("EEEE d 'de' MMMM 'de' yyyy", Dinero.LOCALE);
    private static final DateTimeFormatter DIA_MES = DateTimeFormatter.ofPattern("d MMM", Dinero.LOCALE);
    private static final DateTimeFormatter HORA = DateTimeFormatter.ofPattern("HH:mm", Dinero.LOCALE);
    private static final DateTimeFormatter MES_ANIO = DateTimeFormatter.ofPattern("MMM yyyy", Dinero.LOCALE);

    private Formatos() {
    }

    /** "Hoy, 14:32", "Ayer, 09:10" o "12/05/2026". */
    public static String fechaRelativa(LocalDateTime fecha, LocalDate hoy) {
        LocalDate dia = fecha.toLocalDate();
        if (dia.equals(hoy)) {
            return "Hoy, " + HORA.format(fecha);
        }
        if (dia.equals(hoy.minusDays(1))) {
            return "Ayer, " + HORA.format(fecha);
        }
        return FECHA.format(fecha);
    }

    /** "12 may." para etiquetas cortas de gráficas. */
    public static String diaMes(LocalDateTime fecha) {
        return DIA_MES.format(fecha);
    }

    /** "jun. 2026". */
    public static String mesAnio(YearMonth mes) {
        return MES_ANIO.format(mes);
    }

    public static String fechaLarga(LocalDate fecha) {
        String texto = FECHA_LARGA.format(fecha);
        return Character.toUpperCase(texto.charAt(0)) + texto.substring(1);
    }
}
