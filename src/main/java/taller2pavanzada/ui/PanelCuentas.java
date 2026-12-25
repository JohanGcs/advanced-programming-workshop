package taller2pavanzada.ui;

import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.Insets;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.function.Consumer;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.ScrollPaneConstants;
import javax.swing.SwingConstants;

import com.formdev.flatlaf.util.UIScale;

import taller2pavanzada.dominio.Banco;
import taller2pavanzada.dominio.CuentaAhorro;
import taller2pavanzada.dominio.Dinero;
import taller2pavanzada.dominio.Movimiento;
import taller2pavanzada.ui.componentes.Estilos;
import taller2pavanzada.ui.componentes.GraficoLinea;
import taller2pavanzada.ui.componentes.Iconos;
import taller2pavanzada.ui.componentes.PanelDesplazable;
import taller2pavanzada.ui.componentes.Tarjeta;
import taller2pavanzada.ui.tema.TemaAhorro;

/**
 * Pestaña principal: fila de tarjetas con cada cuenta y, debajo, el detalle de la cuenta
 * seleccionada con sus acciones y la gráfica de evolución del saldo.
 */
final class PanelCuentas extends JPanel {

    private static final String VISTA_VACIA = "vacia";
    private static final String VISTA_CUENTAS = "cuentas";

    private final Banco banco;
    private final Acciones acciones;
    private final Consumer<UUID> abrirSimulacion;
    private final CardLayout vistas = new CardLayout();

    private final JPanel filaTarjetas = new JPanel();
    private final JLabel conteo = Estilos.etiqueta("");
    private final JLabel nombre = Estilos.texto("", "h3", TemaAhorro.TEXTO);
    private final JLabel creada = Estilos.etiqueta("");
    private final JLabel saldo = Estilos.cifra("", "h0");
    private final JLabel tasa = Estilos.subtitulo("");
    private final JLabel interesMes = Estilos.subtitulo("");
    private final JLabel interesesGanados = Estilos.subtitulo("");
    private final JLabel movimientos = Estilos.subtitulo("");
    private final GraficoLinea grafico = new GraficoLinea();

    private UUID seleccionada;

    PanelCuentas(Banco banco, Acciones acciones, Consumer<UUID> abrirSimulacion) {
        this.banco = banco;
        this.acciones = acciones;
        this.abrirSimulacion = abrirSimulacion;
        setLayout(vistas);
        setOpaque(false);
        add(crearVistaVacia(), VISTA_VACIA);
        add(crearVistaCuentas(), VISTA_CUENTAS);
        refrescar();
    }

    void seleccionar(UUID cuentaId) {
        seleccionada = cuentaId;
        refrescar();
    }

    void refrescar() {
        List<CuentaAhorro> cuentas = banco.getCuentas();
        if (cuentas.isEmpty()) {
            seleccionada = null;
            vistas.show(this, VISTA_VACIA);
            return;
        }
        vistas.show(this, VISTA_CUENTAS);
        if (seleccionada == null || banco.buscarCuenta(seleccionada).isEmpty()) {
            seleccionada = cuentas.get(0).getId();
        }
        refrescarTarjetas(cuentas);
        refrescarDetalle(banco.buscarCuenta(seleccionada).orElseThrow());
    }

    // ---------------------------------------------------------------- construcción

    private JPanel crearVistaVacia() {
        Tarjeta tarjeta = new Tarjeta(new BorderLayout(0, 12), 40);
        JLabel icono = new JLabel(Iconos.de(Iconos.CUENTA, 40, TemaAhorro.PRIMARIO));
        icono.setHorizontalAlignment(SwingConstants.CENTER);
        JLabel titulo = Estilos.texto("Aún no tienes cuentas", "h3", TemaAhorro.TEXTO);
        titulo.setHorizontalAlignment(SwingConstants.CENTER);
        JLabel texto = Estilos.descripcion("Crea tu primera cuenta para registrar depósitos, retiros e intereses.");
        texto.setHorizontalAlignment(SwingConstants.CENTER);
        JButton crear = Estilos.botonPrimario("Crear cuenta", Iconos.AGREGAR);
        crear.addActionListener(e -> acciones.nuevaCuenta());
        JPanel boton = new JPanel(new FlowLayout(FlowLayout.CENTER));
        boton.setOpaque(false);
        boton.add(crear);

        JPanel textos = new JPanel(new GridLayout(2, 1, 0, 6));
        textos.setOpaque(false);
        textos.add(titulo);
        textos.add(texto);
        tarjeta.add(icono, BorderLayout.NORTH);
        tarjeta.add(textos, BorderLayout.CENTER);
        tarjeta.add(boton, BorderLayout.SOUTH);

        JPanel centro = new JPanel(new GridBagLayout());
        centro.setOpaque(false);
        centro.add(tarjeta);
        return centro;
    }

    private JPanel crearVistaCuentas() {
        JPanel cabecera = new JPanel(new BorderLayout());
        cabecera.setOpaque(false);
        JPanel titulos = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        titulos.setOpaque(false);
        titulos.add(Estilos.texto("Mis cuentas", "h3", TemaAhorro.TEXTO));
        titulos.add(Box.createHorizontalStrut(10));
        titulos.add(conteo);
        cabecera.add(titulos, BorderLayout.WEST);

        filaTarjetas.setLayout(new BoxLayout(filaTarjetas, BoxLayout.X_AXIS));
        filaTarjetas.setOpaque(false);
        JScrollPane desplazamiento = new JScrollPane(filaTarjetas,
                ScrollPaneConstants.VERTICAL_SCROLLBAR_NEVER, ScrollPaneConstants.HORIZONTAL_SCROLLBAR_AS_NEEDED);
        desplazamiento.setBorder(BorderFactory.createEmptyBorder());
        desplazamiento.setOpaque(false);
        desplazamiento.getViewport().setOpaque(false);
        desplazamiento.getHorizontalScrollBar().setUnitIncrement(24);

        JPanel superior = new JPanel(new BorderLayout(0, 12));
        superior.setOpaque(false);
        superior.add(cabecera, BorderLayout.NORTH);
        superior.add(desplazamiento, BorderLayout.CENTER);

        Tarjeta detalle = crearDetalle();
        detalle.setMinimumSize(new Dimension(0, UIScale.scale(340)));
        JPanel vista = new JPanel(new BorderLayout(0, 20));
        vista.setOpaque(false);
        vista.add(superior, BorderLayout.NORTH);
        vista.add(detalle, BorderLayout.CENTER);

        // En pantallas bajas la pestaña se desplaza en vertical en lugar de recortar el detalle.
        JPanel envoltorio = new JPanel(new BorderLayout());
        envoltorio.setOpaque(false);
        envoltorio.add(PanelDesplazable.envolver(vista));
        return envoltorio;
    }

    private Tarjeta crearDetalle() {
        JPanel identidad = new JPanel(new BorderLayout(0, 2));
        identidad.setOpaque(false);
        identidad.add(nombre, BorderLayout.CENTER);
        identidad.add(creada, BorderLayout.SOUTH);

        JButton renombrar = Estilos.botonIcono(Iconos.EDITAR, "Renombrar cuenta", TemaAhorro.TEXTO_SECUNDARIO);
        renombrar.addActionListener(e -> conSeleccionada(acciones::renombrar));
        JButton eliminar = Estilos.botonIcono(Iconos.ELIMINAR, "Eliminar cuenta", TemaAhorro.PELIGRO);
        eliminar.addActionListener(e -> conSeleccionada(acciones::eliminar));
        JPanel gestion = new JPanel(new FlowLayout(FlowLayout.RIGHT, 2, 0));
        gestion.setOpaque(false);
        gestion.add(renombrar);
        gestion.add(eliminar);
        JPanel cabecera = new JPanel(new BorderLayout(8, 0));
        cabecera.setOpaque(false);
        cabecera.add(identidad, BorderLayout.CENTER);
        cabecera.add(gestion, BorderLayout.EAST);

        JPanel indicadores = new JPanel(new GridLayout(2, 2, 24, 14));
        indicadores.setOpaque(false);
        indicadores.add(bloque("Tasa anual", tasa));
        indicadores.add(bloque("Interés del mes", interesMes));
        indicadores.add(bloque("Intereses ganados", interesesGanados));
        indicadores.add(bloque("Movimientos", movimientos));
        interesMes.setForeground(TemaAhorro.EXITO);
        interesesGanados.setForeground(TemaAhorro.EXITO);

        JButton depositar = Estilos.botonPositivo("Depositar", Iconos.DEPOSITAR);
        depositar.addActionListener(e -> conSeleccionada(acciones::depositar));
        JButton retirar = Estilos.botonSecundario("Retirar", Iconos.RETIRAR);
        retirar.addActionListener(e -> conSeleccionada(acciones::retirar));
        JButton interes = Estilos.botonSecundario("Aplicar interés", Iconos.INTERES);
        interes.setToolTipText("Abona a esta cuenta el interés de un mes con la tasa actual");
        interes.addActionListener(e -> conSeleccionada(acciones::aplicarInteres));
        JButton simular = Estilos.botonSecundario("Simular", Iconos.SIMULAR);
        simular.setToolTipText("Proyecta el saldo de esta cuenta a varios meses");
        simular.addActionListener(e -> conSeleccionada(c -> abrirSimulacion.accept(c.getId())));
        JPanel botones = new JPanel(new GridLayout(2, 2, 10, 10));
        botones.setOpaque(false);
        for (JButton boton : List.of(depositar, retirar, interes, simular)) {
            botones.add(boton);
        }

        // Columna izquierda: identidad, saldo destacado, indicadores y acciones.
        JPanel columna = new JPanel(new GridBagLayout());
        columna.setOpaque(false);
        GridBagConstraints c = new GridBagConstraints();
        c.gridx = 0;
        c.weightx = 1;
        c.fill = GridBagConstraints.HORIZONTAL;
        c.anchor = GridBagConstraints.NORTHWEST;
        c.insets = new Insets(0, 0, 18, 0);
        columna.add(cabecera, c);
        columna.add(bloque("Saldo actual", saldo), c);
        columna.add(indicadores, c);
        c.weighty = 1;
        c.anchor = GridBagConstraints.SOUTHWEST;
        c.insets = new Insets(0, 0, 0, 0);
        columna.add(botones, c);
        columna.setPreferredSize(new Dimension(UIScale.scale(380),
                columna.getPreferredSize().height));

        // Columna derecha: gráfica.
        JPanel tituloGrafico = new JPanel(new BorderLayout(0, 2));
        tituloGrafico.setOpaque(false);
        tituloGrafico.add(Estilos.subtitulo("Evolución del saldo"), BorderLayout.NORTH);
        tituloGrafico.add(Estilos.etiqueta("Saldo después de cada movimiento. Pasa el mouse sobre la línea para ver el detalle."),
                BorderLayout.SOUTH);
        JPanel seccionGrafico = new JPanel(new BorderLayout(0, 14));
        seccionGrafico.setOpaque(false);
        seccionGrafico.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 1, 0, 0, TemaAhorro.BORDE),
                BorderFactory.createEmptyBorder(0, 28, 0, 0)));
        seccionGrafico.add(tituloGrafico, BorderLayout.NORTH);
        seccionGrafico.add(grafico, BorderLayout.CENTER);
        grafico.setMensajeVacio("Aún no hay movimientos en esta cuenta");
        grafico.setPreferredSize(new Dimension(10, 10));

        Tarjeta detalle = new Tarjeta(new BorderLayout(28, 0), 24);
        detalle.add(columna, BorderLayout.WEST);
        detalle.add(seccionGrafico, BorderLayout.CENTER);
        return detalle;
    }

    private static JPanel bloque(String etiqueta, JLabel valor) {
        JPanel panel = new JPanel(new BorderLayout(0, 4));
        panel.setOpaque(false);
        panel.add(Estilos.etiqueta(etiqueta), BorderLayout.NORTH);
        panel.add(valor, BorderLayout.CENTER);
        return panel;
    }

    // ---------------------------------------------------------------- actualización

    private void refrescarTarjetas(List<CuentaAhorro> cuentas) {
        conteo.setText(cuentas.size() == 1 ? "1 cuenta" : cuentas.size() + " cuentas");
        filaTarjetas.removeAll();
        LocalDate hoy = LocalDate.now();
        for (int i = 0; i < cuentas.size(); i++) {
            CuentaAhorro cuenta = cuentas.get(i);
            TarjetaCuenta tarjeta = new TarjetaCuenta(() -> seleccionar(cuenta.getId()));
            tarjeta.actualizar(cuenta, banco.getTasa(), banco.ultimoMovimiento(cuenta.getId()),
                    cuenta.getId().equals(seleccionada), hoy);
            if (i > 0) {
                filaTarjetas.add(Box.createHorizontalStrut(16));
            }
            tarjeta.componente().setAlignmentY(Component.TOP_ALIGNMENT);
            filaTarjetas.add(tarjeta.componente());
        }
        // Margen para que el borde de selección no quede pegado a la barra de desplazamiento.
        filaTarjetas.setBorder(BorderFactory.createEmptyBorder(2, 2, 10, 2));
        filaTarjetas.revalidate();
        filaTarjetas.repaint();
    }

    private void refrescarDetalle(CuentaAhorro cuenta) {
        nombre.setText(cuenta.getNombre());
        creada.setText("Creada el " + Formatos.FECHA.format(cuenta.getFechaCreacion()));
        saldo.setText(Dinero.formatear(cuenta.getSaldo()));
        tasa.setText(banco.getTasa().formatear());
        interesMes.setText("+ " + Dinero.formatear(cuenta.calcularInteresMensual(banco.getTasa())));
        BigDecimal ganados = banco.interesesAbonados(cuenta.getId());
        interesesGanados.setText(Dinero.formatear(ganados));

        List<Movimiento> historial = banco.movimientosDe(cuenta.getId());
        movimientos.setText(String.valueOf(historial.size()));
        List<String> etiquetas = new ArrayList<>();
        List<String> detalles = new ArrayList<>();
        List<BigDecimal> saldos = new ArrayList<>();
        for (Movimiento m : historial) {
            etiquetas.add(Formatos.diaMes(m.fecha()));
            detalles.add(m.tipo().etiqueta() + " · " + Formatos.FECHA_HORA.format(m.fecha()));
            saldos.add(m.saldoResultante());
        }
        grafico.setDatos(etiquetas, detalles,
                historial.isEmpty() ? List.of() : List.of(new GraficoLinea.Serie("Saldo", TemaAhorro.PRIMARIO, saldos)));
    }

    private void conSeleccionada(Consumer<CuentaAhorro> accion) {
        Optional.ofNullable(seleccionada).flatMap(banco::buscarCuenta).ifPresent(accion);
    }
}
