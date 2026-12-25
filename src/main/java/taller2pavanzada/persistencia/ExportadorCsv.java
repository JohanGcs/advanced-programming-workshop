package taller2pavanzada.persistencia;

import java.io.IOException;
import java.io.Writer;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.UUID;
import java.util.function.Function;

import taller2pavanzada.dominio.Dinero;
import taller2pavanzada.dominio.Movimiento;

/**
 * Exporta movimientos a CSV (UTF-8 con BOM para que Excel reconozca los acentos).
 * Los montos usan punto decimal y los retiros aparecen con signo negativo.
 */
public final class ExportadorCsv {

    private static final char BOM = '\uFEFF';
    private static final DateTimeFormatter FORMATO_FECHA = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    private ExportadorCsv() {
    }

    public static void exportar(List<Movimiento> movimientos, Function<UUID, String> nombreCuenta, Path destino)
            throws IOException {
        try (Writer escritor = Files.newBufferedWriter(destino, StandardCharsets.UTF_8)) {
            escritor.write(BOM);
            escritor.write(Csv.fila("Fecha", "Cuenta", "Tipo", "Monto", "Saldo resultante"));
            for (Movimiento movimiento : movimientos) {
                escritor.write(Csv.fila(
                        FORMATO_FECHA.format(movimiento.fecha()),
                        nombreCuenta.apply(movimiento.cuentaId()),
                        movimiento.tipo().etiqueta(),
                        Dinero.aTextoPlano(movimiento.montoConSigno()),
                        Dinero.aTextoPlano(movimiento.saldoResultante())));
            }
        }
    }
}
