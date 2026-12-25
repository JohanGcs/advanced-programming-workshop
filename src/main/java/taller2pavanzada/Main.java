package taller2pavanzada;

import java.io.IOException;
import java.math.BigDecimal;
import java.nio.file.Path;
import java.time.Clock;
import java.util.logging.Level;
import java.util.logging.Logger;

import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;

import taller2pavanzada.dominio.Banco;
import taller2pavanzada.dominio.TasaInteres;
import taller2pavanzada.persistencia.RepositorioArchivo;
import taller2pavanzada.ui.VentanaPrincipal;
import taller2pavanzada.ui.tema.TemaAhorro;

/**
 * Punto de entrada. Carga los datos guardados (o crea las cuentas de ejemplo del taller la primera vez)
 * y abre la ventana principal en el hilo de Swing.
 *
 * <p>La ubicación del archivo de datos se puede cambiar con {@code -Dcuentaahorro.datos=<ruta>}.
 */
public final class Main {

    private static final Logger LOG = Logger.getLogger(Main.class.getName());
    private static final String PROPIEDAD_DATOS = "cuentaahorro.datos";

    private Main() {
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(Main::iniciar);
    }

    private static void iniciar() {
        TemaAhorro.instalar();
        Clock reloj = Clock.systemDefaultZone();
        RepositorioArchivo repositorio = new RepositorioArchivo(rutaDatos());
        Banco banco = cargarOCrear(repositorio, reloj);
        new VentanaPrincipal(banco, repositorio).setVisible(true);
    }

    private static Banco cargarOCrear(RepositorioArchivo repositorio, Clock reloj) {
        try {
            return repositorio.cargar(reloj).orElseGet(() -> crearEjemplo(repositorio, reloj));
        } catch (IOException e) {
            LOG.log(Level.WARNING, "No se pudieron leer los datos guardados", e);
            String respaldo;
            try {
                respaldo = repositorio.respaldar().map(Path::toString).orElse("(sin copia)");
            } catch (IOException errorRespaldo) {
                LOG.log(Level.WARNING, "No se pudo respaldar el archivo dañado", errorRespaldo);
                respaldo = "(no se pudo crear la copia: " + errorRespaldo.getMessage() + ")";
            }
            JOptionPane.showMessageDialog(null,
                    "No se pudieron leer los datos guardados.\n" + e.getMessage()
                            + "\n\nEl archivo se conservó como:\n" + respaldo
                            + "\n\nLa aplicación iniciará con las cuentas de ejemplo.",
                    TemaAhorro.NOMBRE, JOptionPane.WARNING_MESSAGE);
            return crearEjemplo(repositorio, reloj);
        }
    }

    /** Datos iniciales del taller: dos ahorradores con $200.000 y $300.000 y tasa del 4 %. */
    private static Banco crearEjemplo(RepositorioArchivo repositorio, Clock reloj) {
        Banco banco = new Banco(TasaInteres.de("4"), reloj);
        banco.crearCuenta("Ahorrador 1", new BigDecimal("200000"));
        banco.crearCuenta("Ahorrador 2", new BigDecimal("300000"));
        try {
            repositorio.guardar(banco);
        } catch (IOException e) {
            LOG.log(Level.WARNING, "No se pudieron guardar los datos de ejemplo", e);
        }
        return banco;
    }

    private static Path rutaDatos() {
        String personalizada = System.getProperty(PROPIEDAD_DATOS);
        if (personalizada != null && !personalizada.isBlank()) {
            return Path.of(personalizada);
        }
        return Path.of(System.getProperty("user.home"), ".panel-de-ahorro", "datos.csv");
    }
}
