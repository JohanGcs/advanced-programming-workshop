package taller2pavanzada.ui;

import java.math.BigDecimal;
import java.time.YearMonth;
import java.util.List;

import javax.swing.table.AbstractTableModel;

import taller2pavanzada.dominio.Proyeccion;

/** Tabla mes a mes de una proyección (sin el mes 0). */
final class ModeloTablaProyeccion extends AbstractTableModel {

    private static final String[] COLUMNAS = {"Mes", "Período", "Interés del mes", "Aporte", "Saldo estimado"};
    private static final Class<?>[] TIPOS = {Integer.class, String.class, BigDecimal.class, BigDecimal.class, BigDecimal.class};

    private List<Proyeccion.Punto> puntos = List.of();
    private YearMonth inicio = YearMonth.now();

    void setProyeccion(Proyeccion proyeccion, YearMonth mesActual) {
        this.puntos = proyeccion == null ? List.of() : proyeccion.puntos().subList(1, proyeccion.puntos().size());
        this.inicio = mesActual;
        fireTableDataChanged();
    }

    @Override
    public int getRowCount() {
        return puntos.size();
    }

    @Override
    public int getColumnCount() {
        return COLUMNAS.length;
    }

    @Override
    public String getColumnName(int columna) {
        return COLUMNAS[columna];
    }

    @Override
    public Class<?> getColumnClass(int columna) {
        return TIPOS[columna];
    }

    @Override
    public Object getValueAt(int fila, int columna) {
        Proyeccion.Punto punto = puntos.get(fila);
        return switch (columna) {
            case 0 -> punto.mes();
            case 1 -> Formatos.mesAnio(inicio.plusMonths(punto.mes()));
            case 2 -> punto.interesDelMes();
            case 3 -> punto.aporteDelMes();
            case 4 -> punto.saldo();
            default -> throw new IndexOutOfBoundsException(columna);
        };
    }
}
