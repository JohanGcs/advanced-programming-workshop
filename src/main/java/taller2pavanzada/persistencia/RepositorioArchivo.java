package taller2pavanzada.persistencia;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.Writer;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.time.Clock;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;

import taller2pavanzada.dominio.Banco;
import taller2pavanzada.dominio.CuentaAhorro;
import taller2pavanzada.dominio.Dinero;
import taller2pavanzada.dominio.Movimiento;
import taller2pavanzada.dominio.TasaInteres;
import taller2pavanzada.dominio.TipoMovimiento;

/**
 * Persiste los datos en un único archivo CSV con un registro por línea:
 *
 * <pre>
 * formato,1
 * tasa,4.00
 * cuenta,&lt;id&gt;,&lt;nombre&gt;,&lt;saldo&gt;,&lt;fecha de creación&gt;
 * movimiento,&lt;id&gt;,&lt;id cuenta&gt;,&lt;fecha&gt;,&lt;tipo&gt;,&lt;monto&gt;,&lt;saldo resultante&gt;
 * </pre>
 *
 * La escritura es atómica: se escribe un archivo temporal y luego se reemplaza el original.
 */
public final class RepositorioArchivo implements RepositorioDatos {

    private static final String VERSION_FORMATO = "1";
    private static final DateTimeFormatter FORMATO_FECHA = DateTimeFormatter.ISO_LOCAL_DATE_TIME;

    private final Path archivo;

    public RepositorioArchivo(Path archivo) {
        this.archivo = Objects.requireNonNull(archivo, "archivo").toAbsolutePath();
    }

    public Path getArchivo() {
        return archivo;
    }

    @Override
    public String ubicacion() {
        return archivo.toString();
    }

    @Override
    public Optional<Banco> cargar(Clock reloj) throws IOException {
        if (!Files.exists(archivo)) {
            return Optional.empty();
        }
        List<List<String>> filas;
        try (BufferedReader lector = Files.newBufferedReader(archivo, StandardCharsets.UTF_8)) {
            filas = Csv.leer(lector);
        }

        TasaInteres tasa = null;
        boolean formatoValido = false;
        List<CuentaAhorro> cuentas = new ArrayList<>();
        List<Movimiento> movimientos = new ArrayList<>();
        int numeroLinea = 0;
        try {
            for (List<String> fila : filas) {
                numeroLinea++;
                switch (fila.get(0)) {
                    case "formato" -> {
                        exigirCampos(fila, 2);
                        if (!VERSION_FORMATO.equals(fila.get(1))) {
                            throw new IOException("versión de formato no soportada: " + fila.get(1));
                        }
                        formatoValido = true;
                    }
                    case "tasa" -> {
                        exigirCampos(fila, 2);
                        tasa = new TasaInteres(new BigDecimal(fila.get(1)));
                    }
                    case "cuenta" -> {
                        exigirCampos(fila, 5);
                        cuentas.add(new CuentaAhorro(
                                UUID.fromString(fila.get(1)),
                                fila.get(2),
                                new BigDecimal(fila.get(3)),
                                LocalDateTime.parse(fila.get(4), FORMATO_FECHA)));
                    }
                    case "movimiento" -> {
                        exigirCampos(fila, 7);
                        movimientos.add(new Movimiento(
                                UUID.fromString(fila.get(1)),
                                UUID.fromString(fila.get(2)),
                                LocalDateTime.parse(fila.get(3), FORMATO_FECHA),
                                TipoMovimiento.valueOf(fila.get(4)),
                                new BigDecimal(fila.get(5)),
                                new BigDecimal(fila.get(6))));
                    }
                    default -> throw new IOException("tipo de registro desconocido: " + fila.get(0));
                }
            }
            if (!formatoValido || tasa == null) {
                throw new IOException("faltan la versión de formato o la tasa");
            }
            return Optional.of(new Banco(tasa, cuentas, movimientos, reloj));
        } catch (IOException e) {
            throw new IOException("El archivo de datos está dañado (registro " + numeroLinea + "): " + e.getMessage(), e);
        } catch (RuntimeException e) {
            throw new IOException("El archivo de datos está dañado (registro " + numeroLinea + "): " + e.getMessage(), e);
        }
    }

    @Override
    public void guardar(Banco banco) throws IOException {
        Path carpeta = archivo.getParent();
        if (carpeta != null) {
            Files.createDirectories(carpeta);
        }
        Path temporal = Files.createTempFile(carpeta, "datos-", ".tmp");
        try {
            try (Writer escritor = Files.newBufferedWriter(temporal, StandardCharsets.UTF_8)) {
                escritor.write(Csv.fila("formato", VERSION_FORMATO));
                escritor.write(Csv.fila("tasa", banco.getTasa().porcentajeAnual().toPlainString()));
                for (CuentaAhorro cuenta : banco.getCuentas()) {
                    escritor.write(Csv.fila(
                            "cuenta",
                            cuenta.getId().toString(),
                            cuenta.getNombre(),
                            Dinero.aTextoPlano(cuenta.getSaldo()),
                            FORMATO_FECHA.format(cuenta.getFechaCreacion())));
                }
                for (Movimiento movimiento : banco.getMovimientos()) {
                    escritor.write(Csv.fila(
                            "movimiento",
                            movimiento.id().toString(),
                            movimiento.cuentaId().toString(),
                            FORMATO_FECHA.format(movimiento.fecha()),
                            movimiento.tipo().name(),
                            Dinero.aTextoPlano(movimiento.monto()),
                            Dinero.aTextoPlano(movimiento.saldoResultante())));
                }
            }
            moverReemplazando(temporal, archivo);
        } finally {
            Files.deleteIfExists(temporal);
        }
    }

    /**
     * Renombra el archivo actual (por ejemplo, si está dañado) para no sobrescribirlo.
     *
     * @return la ruta de la copia, o vacío si no había archivo
     */
    public Optional<Path> respaldar() throws IOException {
        if (!Files.exists(archivo)) {
            return Optional.empty();
        }
        String sufijo = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd-HHmmss"));
        Path copia = archivo.resolveSibling(archivo.getFileName() + ".danado-" + sufijo);
        Files.move(archivo, copia, StandardCopyOption.REPLACE_EXISTING);
        return Optional.of(copia);
    }

    private static void moverReemplazando(Path origen, Path destino) throws IOException {
        try {
            Files.move(origen, destino, StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE);
        } catch (AtomicMoveNotSupportedException e) {
            Files.move(origen, destino, StandardCopyOption.REPLACE_EXISTING);
        }
    }

    private static void exigirCampos(List<String> fila, int cantidad) throws IOException {
        if (fila.size() != cantidad) {
            throw new IOException("se esperaban " + cantidad + " campos y hay " + fila.size());
        }
    }
}
