package taller2pavanzada.ui;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;
import java.util.function.Function;

import javax.swing.table.AbstractTableModel;

import taller2pavanzada.dominio.Movimiento;
import taller2pavanzada.dominio.TipoMovimiento;

/** Modelo de solo lectura para la tabla del historial. */
final class ModeloTablaMovimientos extends AbstractTableModel {

    static final int FECHA = 0;
    static final int CUENTA = 1;
    static final int TIPO = 2;
    static final int MONTO = 3;
    static final int SALDO = 4;

    private static final String[] COLUMNAS = {"Fecha", "Cuenta", "Tipo", "Monto", "Saldo resultante"};
    private static final Class<?>[] TIPOS = {LocalDateTime.class, String.class, TipoMovimiento.class, BigDecimal.class, BigDecimal.class};

    private List<Movimiento> movimientos = List.of();
    private Function<UUID, String> nombreCuenta = id -> "";

    void setMovimientos(List<Movimiento> movimientos, Function<UUID, String> nombreCuenta) {
        this.movimientos = List.copyOf(movimientos);
        this.nombreCuenta = nombreCuenta;
        fireTableDataChanged();
    }

    List<Movimiento> getMovimientos() {
        return movimientos;
    }

    @Override
    public int getRowCount() {
        return movimientos.size();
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
        Movimiento m = movimientos.get(fila);
        return switch (columna) {
            case FECHA -> m.fecha();
            case CUENTA -> nombreCuenta.apply(m.cuentaId());
            case TIPO -> m.tipo();
            case MONTO -> m.montoConSigno();
            case SALDO -> m.saldoResultante();
            default -> throw new IndexOutOfBoundsException(columna);
        };
    }
}
