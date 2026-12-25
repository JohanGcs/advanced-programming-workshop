package taller2pavanzada.dominio;

import java.time.LocalDate;
import java.time.LocalDateTime;

/** Rangos de fechas predefinidos para filtrar el historial. */
public enum Periodo {

    TODO("Todo el historial"),
    HOY("Hoy"),
    ULTIMOS_7_DIAS("Últimos 7 días"),
    ULTIMOS_30_DIAS("Últimos 30 días"),
    ESTE_MES("Este mes"),
    ESTE_ANIO("Este año");

    private final String etiqueta;

    Periodo(String etiqueta) {
        this.etiqueta = etiqueta;
    }

    /** Indica si la fecha cae dentro del período, tomando {@code hoy} como referencia. */
    public boolean incluye(LocalDateTime fecha, LocalDate hoy) {
        LocalDate dia = fecha.toLocalDate();
        return switch (this) {
            case TODO -> true;
            case HOY -> dia.equals(hoy);
            case ULTIMOS_7_DIAS -> !dia.isBefore(hoy.minusDays(6)) && !dia.isAfter(hoy);
            case ULTIMOS_30_DIAS -> !dia.isBefore(hoy.minusDays(29)) && !dia.isAfter(hoy);
            case ESTE_MES -> dia.getYear() == hoy.getYear() && dia.getMonth() == hoy.getMonth();
            case ESTE_ANIO -> dia.getYear() == hoy.getYear();
        };
    }

    @Override
    public String toString() {
        return etiqueta;
    }
}
