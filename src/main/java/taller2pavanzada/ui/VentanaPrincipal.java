package taller2pavanzada.ui;

import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.GraphicsEnvironment;
import java.awt.Rectangle;
import java.awt.Toolkit;
import java.awt.event.KeyEvent;
import java.io.IOException;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.UUID;
import java.util.logging.Level;
import java.util.logging.Logger;

import javax.swing.BorderFactory;
import javax.swing.JComponent;
import javax.swing.JFrame;
import javax.swing.JMenu;
import javax.swing.JMenuBar;
import javax.swing.JMenuItem;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTabbedPane;
import javax.swing.KeyStroke;
import javax.swing.SwingConstants;
import javax.swing.WindowConstants;

import com.formdev.flatlaf.FlatClientProperties;

import taller2pavanzada.dominio.Banco;
import taller2pavanzada.persistencia.RepositorioDatos;
import taller2pavanzada.ui.componentes.BarraEstado;
import taller2pavanzada.ui.componentes.Iconos;
import taller2pavanzada.ui.tema.TemaAhorro;

/** Ventana principal: encabezado con indicadores, pestañas de trabajo y barra de estado. */
public final class VentanaPrincipal extends JFrame {

    private static final Logger LOG = Logger.getLogger(VentanaPrincipal.class.getName());
    private static final DateTimeFormatter HORA = DateTimeFormatter.ofPattern("HH:mm");

    private static final int PESTANA_PANEL = 0;
    private static final int PESTANA_SIMULACION = 2;

    private final Banco banco;
    private final RepositorioDatos repositorio;
    private final BarraEstado barra = new BarraEstado();
    private final JTabbedPane pestanas = new JTabbedPane();
    private final PanelEncabezado encabezado;
    private final PanelCuentas panelCuentas;
    private final PanelHistorial panelHistorial;
    private final PanelSimulacion panelSimulacion;
    private final PanelComparacion panelComparacion;

    public VentanaPrincipal(Banco banco, RepositorioDatos repositorio) {
        super(TemaAhorro.NOMBRE);
        this.banco = banco;
        this.repositorio = repositorio;

        Acciones acciones = new Acciones(banco, barra, this);
        encabezado = new PanelEncabezado(banco, barra, acciones);
        panelCuentas = new PanelCuentas(banco, acciones, this::abrirSimulacion);
        panelHistorial = new PanelHistorial(banco, barra);
        panelSimulacion = new PanelSimulacion(banco);
        panelComparacion = new PanelComparacion(banco);
        acciones.setAlCrearCuenta(id -> {
            panelCuentas.seleccionar(id);
            pestanas.setSelectedIndex(PESTANA_PANEL);
        });

        configurarVentana();
        setJMenuBar(crearMenu(acciones));
        setContentPane(crearContenido());

        banco.agregarOyente(this::alCambiarDatos);
        barra.setEstadoGuardado("Datos en " + repositorio.ubicacion(), false);
    }

    private void configurarVentana() {
        setDefaultCloseOperation(WindowConstants.EXIT_ON_CLOSE);
        setIconImages(Iconos.iconosDeVentana());
        setMinimumSize(new Dimension(1100, 760));
        Rectangle pantalla = GraphicsEnvironment.getLocalGraphicsEnvironment().getMaximumWindowBounds();
        int ancho = Math.min(1360, pantalla.width - 40);
        int alto = Math.min(1000, pantalla.height - 40);
        setSize(Math.max(ancho, 1100), Math.max(alto, 760));
        setLocationRelativeTo(null);
    }

    private JPanel crearContenido() {
        agregarPestana("Panel", Iconos.PANEL, panelCuentas);
        agregarPestana("Historial", Iconos.HISTORIAL, panelHistorial);
        agregarPestana("Simulación", Iconos.SIMULAR, panelSimulacion);
        agregarPestana("Comparar escenarios", Iconos.COMPARAR, panelComparacion);
        pestanas.putClientProperty(FlatClientProperties.TABBED_PANE_SHOW_CONTENT_SEPARATOR, true);
        pestanas.putClientProperty(FlatClientProperties.TABBED_PANE_TAB_ICON_PLACEMENT, SwingConstants.LEADING);
        pestanas.putClientProperty(FlatClientProperties.STYLE, "font: $semibold.font");

        JPanel contenido = new JPanel(new BorderLayout(0, 18));
        contenido.setBorder(BorderFactory.createEmptyBorder(20, 28, 20, 28));
        contenido.add(encabezado, BorderLayout.NORTH);
        contenido.add(pestanas, BorderLayout.CENTER);

        JPanel raiz = new JPanel(new BorderLayout());
        raiz.setBackground(TemaAhorro.FONDO);
        raiz.add(contenido, BorderLayout.CENTER);
        raiz.add(barra, BorderLayout.SOUTH);
        return raiz;
    }

    private void agregarPestana(String titulo, String icono, JComponent panel) {
        JPanel contenedor = new JPanel(new BorderLayout());
        contenedor.setOpaque(false);
        contenedor.setBorder(BorderFactory.createEmptyBorder(18, 0, 0, 0));
        contenedor.add(panel);
        pestanas.addTab(titulo, Iconos.de(icono, TemaAhorro.TEXTO_SECUNDARIO), contenedor);
    }

    private JMenuBar crearMenu(Acciones acciones) {
        int modificador = Toolkit.getDefaultToolkit().getMenuShortcutKeyMaskEx();

        JMenuItem nueva = new JMenuItem("Nueva cuenta…", Iconos.de(Iconos.AGREGAR, TemaAhorro.TEXTO));
        nueva.setAccelerator(KeyStroke.getKeyStroke(KeyEvent.VK_N, modificador));
        nueva.addActionListener(e -> acciones.nuevaCuenta());
        JMenuItem interes = new JMenuItem("Aplicar interés del mes a todas", Iconos.de(Iconos.INTERES, TemaAhorro.TEXTO));
        interes.setAccelerator(KeyStroke.getKeyStroke(KeyEvent.VK_I, modificador));
        interes.addActionListener(e -> acciones.aplicarInteresATodas());
        JMenuItem historial = new JMenuItem("Ver historial", Iconos.de(Iconos.HISTORIAL, TemaAhorro.TEXTO));
        historial.setAccelerator(KeyStroke.getKeyStroke(KeyEvent.VK_H, modificador));
        historial.addActionListener(e -> pestanas.setSelectedIndex(1));
        JMenuItem salir = new JMenuItem("Salir");
        salir.addActionListener(e -> dispose());

        JMenu archivo = new JMenu("Archivo");
        archivo.setMnemonic(KeyEvent.VK_A);
        archivo.add(nueva);
        archivo.add(interes);
        archivo.add(historial);
        archivo.addSeparator();
        archivo.add(salir);

        JMenuItem datos = new JMenuItem("Ubicación de los datos");
        datos.addActionListener(e -> JOptionPane.showMessageDialog(this,
                "Los datos se guardan automáticamente después de cada cambio en:\n" + repositorio.ubicacion(),
                "Ubicación de los datos", JOptionPane.INFORMATION_MESSAGE));
        JMenuItem acerca = new JMenuItem("Acerca de " + TemaAhorro.NOMBRE);
        acerca.addActionListener(e -> JOptionPane.showMessageDialog(this,
                TemaAhorro.NOMBRE + "\nTaller 2 · Programación Avanzada\n\n"
                        + "Gestión de cuentas de ahorro con interés mensual,\n"
                        + "historial, proyecciones y comparación de escenarios.",
                "Acerca de", JOptionPane.INFORMATION_MESSAGE, Iconos.logo(48)));
        JMenu ayuda = new JMenu("Ayuda");
        ayuda.setMnemonic(KeyEvent.VK_Y);
        ayuda.add(datos);
        ayuda.add(acerca);

        JMenuBar barraMenu = new JMenuBar();
        barraMenu.add(archivo);
        barraMenu.add(ayuda);
        return barraMenu;
    }

    private void abrirSimulacion(UUID cuentaId) {
        panelSimulacion.mostrarCuenta(cuentaId);
        pestanas.setSelectedIndex(PESTANA_SIMULACION);
    }

    private void alCambiarDatos() {
        encabezado.refrescar();
        panelCuentas.refrescar();
        panelHistorial.refrescar();
        panelSimulacion.refrescar();
        panelComparacion.refrescar();
        guardar();
    }

    private void guardar() {
        try {
            repositorio.guardar(banco);
            barra.setEstadoGuardado("Cambios guardados · " + LocalTime.now().format(HORA), false);
        } catch (IOException e) {
            LOG.log(Level.WARNING, "No se pudieron guardar los datos", e);
            barra.setEstadoGuardado("No se pudieron guardar los cambios", true);
            barra.mostrar(BarraEstado.Tipo.ERROR, "Error al guardar en " + repositorio.ubicacion() + ": " + e.getMessage());
        }
    }
}
