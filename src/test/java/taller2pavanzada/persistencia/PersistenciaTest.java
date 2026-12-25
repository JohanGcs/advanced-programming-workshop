package taller2pavanzada.persistencia;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.io.StringReader;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Clock;
import java.time.Instant;
import java.time.ZoneId;
import java.util.List;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import taller2pavanzada.dominio.Banco;
import taller2pavanzada.dominio.CuentaAhorro;
import taller2pavanzada.dominio.TasaInteres;

class PersistenciaTest {

    private static final Clock RELOJ = Clock.fixed(Instant.parse("2026-05-12T15:30:00Z"), ZoneId.of("America/Bogota"));

    @TempDir
    Path carpeta;

    @Test
    void csvEscapaComasComillasYSaltosDeLinea() throws IOException {
        String linea = Csv.fila("simple", "con, coma", "con \"comillas\"", "dos\nlíneas", "");

        List<List<String>> filas = Csv.leer(new StringReader(linea + Csv.fila("otra")));

        assertEquals(List.of("simple", "con, coma", "con \"comillas\"", "dos\nlíneas", ""), filas.get(0));
        assertEquals(List.of("otra"), filas.get(1));
    }

    @Test
    void guardaYRecuperaTodoElEstado() throws IOException {
        Banco original = new Banco(TasaInteres.de("4.25"), RELOJ);
        CuentaAhorro cuenta = original.crearCuenta("Fondo, \"especial\"", new BigDecimal("1000"));
        original.depositar(cuenta.getId(), new BigDecimal("250.50"));
        original.aplicarInteresMensualATodas();
        original.retirar(cuenta.getId(), new BigDecimal("100"));

        RepositorioArchivo repositorio = new RepositorioArchivo(carpeta.resolve("sub/datos.csv"));
        repositorio.guardar(original);
        Banco recuperado = repositorio.cargar(RELOJ).orElseThrow();

        assertEquals(original.getTasa(), recuperado.getTasa());
        CuentaAhorro copia = recuperado.buscarCuenta(cuenta.getId()).orElseThrow();
        assertEquals(cuenta.getNombre(), copia.getNombre());
        assertEquals(cuenta.getSaldo(), copia.getSaldo());
        assertEquals(cuenta.getFechaCreacion(), copia.getFechaCreacion());
        assertEquals(original.getMovimientos(), recuperado.getMovimientos());
    }

    @Test
    void sinArchivoDevuelveVacio() throws IOException {
        assertTrue(new RepositorioArchivo(carpeta.resolve("no-existe.csv")).cargar(RELOJ).isEmpty());
    }

    @Test
    void archivoDanadoSeReportaYSePuedeRespaldar() throws IOException {
        Path archivo = carpeta.resolve("datos.csv");
        Files.writeString(archivo, "formato,1\r\ntasa,cuatro\r\n");
        RepositorioArchivo repositorio = new RepositorioArchivo(archivo);

        IOException error = assertThrows(IOException.class, () -> repositorio.cargar(RELOJ));
        assertTrue(error.getMessage().contains("dañado"));

        Path copia = repositorio.respaldar().orElseThrow();
        assertFalse(Files.exists(archivo));
        assertTrue(Files.exists(copia));
    }

    @Test
    void exportaElHistorialConEncabezadoYSignos() throws IOException {
        Banco banco = new Banco(TasaInteres.de("4"), RELOJ);
        CuentaAhorro cuenta = banco.crearCuenta("Ahorrador 1", new BigDecimal("200000"));
        banco.retirar(cuenta.getId(), new BigDecimal("500"));
        Path destino = carpeta.resolve("historial.csv");

        ExportadorCsv.exportar(banco.getMovimientos(), banco::nombreDeCuenta, destino);

        String contenido = Files.readString(destino, StandardCharsets.UTF_8);
        assertTrue(contenido.startsWith("\uFEFFFecha,Cuenta,Tipo,Monto,Saldo resultante\r\n"));
        assertTrue(contenido.contains("2026-05-12 10:30:00,Ahorrador 1,Apertura,200000.00,200000.00"));
        assertTrue(contenido.contains("Retiro,-500.00,199500.00"));
    }
}
