package taller2pavanzada.ui;

import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.FlowLayout;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.io.File;
import java.io.IOException;
import java.math.BigDecimal;
import java.nio.file.Path;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Locale;
import java.util.Objects;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.DefaultComboBoxModel;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFileChooser;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.ListSelectionModel;
import javax.swing.RowSorter;
import javax.swing.SortOrder;
import javax.swing.SwingConstants;
import javax.swing.filechooser.FileNameExtensionFilter;
import javax.swing.table.TableRowSorter;

import taller2pavanzada.dominio.Banco;
import taller2pavanzada.dominio.Dinero;
import taller2pavanzada.dominio.FiltroMovimientos;
import taller2pavanzada.dominio.Movimiento;
import taller2pavanzada.dominio.Periodo;
import taller2pavanzada.dominio.TipoMovimiento;
import taller2pavanzada.persistencia.ExportadorCsv;
import taller2pavanzada.ui.componentes.BarraEstado;
import taller2pavanzada.ui.componentes.Estilos;
import taller2pavanzada.ui.componentes.Iconos;
import taller2pavanzada.ui.componentes.Tarjeta;
import taller2pavanzada.ui.tema.TemaAhorro;

/** Pestaña de historial: tabla de movimientos con filtros por cuenta, período y tipo, y exportación a CSV. */
final class PanelHistorial extends JPanel {

    /** Opción del combo de tipos; {@code tipo == null} significa "todos". */
    private record OpcionTipo(TipoMovimiento tipo) {
        @Override
        public String toString() {
            return tipo == null ? "Todos los tipos" : tipo.etiqueta();
        }
    }

    private static final String VISTA_TABLA = "tabla";
    private static final String VISTA_VACIA = "vacia";

    private final Banco banco;
    private final BarraEstado barra;

    private final DefaultComboBoxModel<OpcionCuenta> modeloCuentas = new DefaultComboBoxModel<>();
    private final JComboBox<OpcionCuenta> filtroCuenta = new JComboBox<>(modeloCuentas);
    private final JComboBox<Periodo> filtroPeriodo = new JComboBox<>(Periodo.values());
    private final JComboBox<OpcionTipo> filtroTipo = new JComboBox<>();
    private final ModeloTablaMovimientos modelo = new ModeloTablaMovimientos();
    private final JTable tabla = new JTable(modelo);
    private final CardLayout vistas = new CardLayout();
    private final JPanel contenedorTabla = new JPanel(vistas);
    private final JLabel resumen = Estilos.etiqueta("");
    private final JLabel totales = Estilos.etiqueta("");
    private final JButton exportar = Estilos.botonSecundario("Exportar CSV", Iconos.EXPORTAR);
    private boolean actualizandoCombos;

    PanelHistorial(Banco banco, BarraEstado barra) {
        super(new BorderLayout(0, 16));
        this.banco = banco;
        this.barra = barra;
        setOpaque(false);

        filtroTipo.addItem(new OpcionTipo(null));
        for (TipoMovimiento tipo : TipoMovimiento.values()) {
            filtroTipo.addItem(new OpcionTipo(tipo));
        }

        add(crearFiltros(), BorderLayout.NORTH);
        add(crearTabla(), BorderLayout.CENTER);
        refrescar();
    }

    void refrescar() {
        actualizarComboCuentas();
        aplicarFiltros();
    }

    // ---------------------------------------------------------------- construcción

    private Tarjeta crearFiltros() {
        filtroCuenta.addActionListener(e -> {
            if (!actualizandoCombos) {
                aplicarFiltros();
            }
        });
        filtroPeriodo.addActionListener(e -> aplicarFiltros());
        filtroTipo.addActionListener(e -> aplicarFiltros());
        filtroCuenta.getAccessibleContext().setAccessibleName("Filtrar por cuenta");
        filtroPeriodo.getAccessibleContext().setAccessibleName("Filtrar por período");
        filtroTipo.getAccessibleContext().setAccessibleName("Filtrar por tipo");

        JButton limpiar = Estilos.botonDiscreto("Limpiar filtros", Iconos.CERRAR, TemaAhorro.TEXTO_SECUNDARIO);
        limpiar.addActionListener(e -> {
            filtroCuenta.setSelectedIndex(0);
            filtroPeriodo.setSelectedItem(Periodo.TODO);
            filtroTipo.setSelectedIndex(0);
        });
        exportar.setToolTipText("Guarda los movimientos filtrados en un archivo CSV");
        exportar.addActionListener(e -> exportar());

        JPanel izquierda = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        izquierda.setOpaque(false);
        JLabel icono = new JLabel(Iconos.de(Iconos.FILTRO, TemaAhorro.TEXTO_SECUNDARIO));
        izquierda.add(icono);
        izquierda.add(Box.createHorizontalStrut(12));
        izquierda.add(campoFiltro("Cuenta", filtroCuenta));
        izquierda.add(Box.createHorizontalStrut(12));
        izquierda.add(campoFiltro("Período", filtroPeriodo));
        izquierda.add(Box.createHorizontalStrut(12));
        izquierda.add(campoFiltro("Tipo", filtroTipo));
        izquierda.add(Box.createHorizontalStrut(8));
        izquierda.add(limpiar);

        Tarjeta tarjeta = new Tarjeta(new BorderLayout(), 14);
        tarjeta.add(izquierda, BorderLayout.WEST);
        tarjeta.add(exportar, BorderLayout.EAST);
        return tarjeta;
    }

    private static JPanel campoFiltro(String etiqueta, JComboBox<?> combo) {
        JPanel panel = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        panel.setOpaque(false);
        JLabel texto = Estilos.texto(etiqueta, null, TemaAhorro.TEXTO_SECUNDARIO);
        texto.setLabelFor(combo);
        panel.add(texto);
        panel.add(combo);
        return panel;
    }

    private Tarjeta crearTabla() {
        tabla.setFillsViewportHeight(true);
        tabla.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tabla.setShowVerticalLines(false);
        tabla.getTableHeader().setReorderingAllowed(false);
        tabla.setDefaultRenderer(LocalDateTime.class, new RenderizadoresTabla.Fecha());
        tabla.setDefaultRenderer(TipoMovimiento.class, new RenderizadoresTabla.Tipo());
        tabla.getColumnModel().getColumn(ModeloTablaMovimientos.MONTO).setCellRenderer(new RenderizadoresTabla.Moneda(true, true));
        tabla.getColumnModel().getColumn(ModeloTablaMovimientos.SALDO).setCellRenderer(new RenderizadoresTabla.Moneda(false, false));
        tabla.getColumnModel().getColumn(ModeloTablaMovimientos.FECHA).setPreferredWidth(150);
        tabla.getColumnModel().getColumn(ModeloTablaMovimientos.CUENTA).setPreferredWidth(220);
        tabla.getColumnModel().getColumn(ModeloTablaMovimientos.TIPO).setPreferredWidth(130);
        tabla.getColumnModel().getColumn(ModeloTablaMovimientos.MONTO).setPreferredWidth(170);
        tabla.getColumnModel().getColumn(ModeloTablaMovimientos.SALDO).setPreferredWidth(170);

        TableRowSorter<ModeloTablaMovimientos> ordenador = new TableRowSorter<>(modelo);
        ordenador.setSortKeys(List.of(new RowSorter.SortKey(ModeloTablaMovimientos.FECHA, SortOrder.DESCENDING)));
        tabla.setRowSorter(ordenador);

        JScrollPane desplazamiento = new JScrollPane(tabla);
        desplazamiento.setBorder(BorderFactory.createEmptyBorder());

        JLabel vacioTitulo = Estilos.texto("No hay movimientos para mostrar", "h4", TemaAhorro.TEXTO);
        vacioTitulo.setHorizontalAlignment(SwingConstants.CENTER);
        JLabel vacioTexto = Estilos.descripcion("Prueba con otro período u otra cuenta, o registra un depósito.");
        vacioTexto.setHorizontalAlignment(SwingConstants.CENTER);
        JLabel vacioIcono = new JLabel(Iconos.de(Iconos.HISTORIAL, 36, TemaAhorro.TEXTO_TENUE));
        vacioIcono.setHorizontalAlignment(SwingConstants.CENTER);
        JPanel vacio = new JPanel(new GridBagLayout());
        vacio.setOpaque(false);
        JPanel textosVacio = new JPanel(new GridLayout(3, 1, 0, 8));
        textosVacio.setOpaque(false);
        textosVacio.add(vacioIcono);
        textosVacio.add(vacioTitulo);
        textosVacio.add(vacioTexto);
        vacio.add(textosVacio);

        contenedorTabla.setOpaque(false);
        contenedorTabla.add(desplazamiento, VISTA_TABLA);
        contenedorTabla.add(vacio, VISTA_VACIA);

        JPanel pie = new JPanel(new BorderLayout());
        pie.setOpaque(false);
        pie.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(1, 0, 0, 0, TemaAhorro.BORDE),
                BorderFactory.createEmptyBorder(12, 16, 0, 16)));
        pie.add(resumen, BorderLayout.WEST);
        pie.add(totales, BorderLayout.EAST);

        Tarjeta tarjeta = new Tarjeta(new BorderLayout(), 0);
        tarjeta.setBorder(BorderFactory.createEmptyBorder(6, 1, 12, 1));
        tarjeta.add(contenedorTabla, BorderLayout.CENTER);
        tarjeta.add(pie, BorderLayout.SOUTH);
        return tarjeta;
    }

    // ---------------------------------------------------------------- comportamiento

    private void actualizarComboCuentas() {
        OpcionCuenta anterior = (OpcionCuenta) filtroCuenta.getSelectedItem();
        actualizandoCombos = true;
        try {
            modeloCuentas.removeAllElements();
            modeloCuentas.addElement(OpcionCuenta.TODAS);
            banco.getCuentas().forEach(c -> modeloCuentas.addElement(OpcionCuenta.de(c)));
            OpcionCuenta seleccion = OpcionCuenta.TODAS;
            for (int i = 0; i < modeloCuentas.getSize(); i++) {
                if (anterior != null && Objects.equals(modeloCuentas.getElementAt(i).id(), anterior.id())) {
                    seleccion = modeloCuentas.getElementAt(i);
                }
            }
            filtroCuenta.setSelectedItem(seleccion);
        } finally {
            actualizandoCombos = false;
        }
    }

    private FiltroMovimientos filtroActual() {
        OpcionCuenta cuenta = (OpcionCuenta) filtroCuenta.getSelectedItem();
        OpcionTipo tipo = (OpcionTipo) filtroTipo.getSelectedItem();
        Periodo periodo = (Periodo) filtroPeriodo.getSelectedItem();
        return new FiltroMovimientos(cuenta == null ? null : cuenta.id(),
                periodo == null ? Periodo.TODO : periodo,
                tipo == null ? null : tipo.tipo());
    }

    private void aplicarFiltros() {
        // Más recientes primero; así los movimientos con la misma hora también quedan en orden inverso.
        List<Movimiento> filtrados = new java.util.ArrayList<>(banco.getMovimientos().stream()
                .filter(filtroActual().comoPredicado(LocalDate.now()))
                .toList());
        java.util.Collections.reverse(filtrados);
        modelo.setMovimientos(filtrados, banco::nombreDeCuenta);
        vistas.show(contenedorTabla, filtrados.isEmpty() ? VISTA_VACIA : VISTA_TABLA);
        exportar.setEnabled(!filtrados.isEmpty());

        int total = banco.getMovimientos().size();
        resumen.setText(filtrados.size() == total
                ? total + (total == 1 ? " movimiento" : " movimientos")
                : "Mostrando " + filtrados.size() + " de " + total + " movimientos");
        totales.setText("Depósitos " + Dinero.formatear(sumar(filtrados, TipoMovimiento.DEPOSITO))
                + "   ·   Retiros " + Dinero.formatear(sumar(filtrados, TipoMovimiento.RETIRO))
                + "   ·   Intereses " + Dinero.formatear(sumar(filtrados, TipoMovimiento.INTERES)));
    }

    private static BigDecimal sumar(List<Movimiento> movimientos, TipoMovimiento tipo) {
        return movimientos.stream().filter(m -> m.tipo() == tipo).map(Movimiento::monto).reduce(Dinero.CERO, BigDecimal::add);
    }

    private void exportar() {
        List<Movimiento> movimientos = modelo.getMovimientos();
        if (movimientos.isEmpty()) {
            return;
        }
        JFileChooser selector = new JFileChooser();
        selector.setDialogTitle("Exportar historial");
        selector.setFileFilter(new FileNameExtensionFilter("Archivo CSV (*.csv)", "csv"));
        selector.setSelectedFile(new File("historial-movimientos-" + LocalDate.now() + ".csv"));
        if (selector.showSaveDialog(this) != JFileChooser.APPROVE_OPTION) {
            return;
        }
        File archivo = selector.getSelectedFile();
        if (!archivo.getName().toLowerCase(Locale.ROOT).endsWith(".csv")) {
            archivo = new File(archivo.getParentFile(), archivo.getName() + ".csv");
        }
        if (archivo.exists() && JOptionPane.showConfirmDialog(this,
                "El archivo \"" + archivo.getName() + "\" ya existe. ¿Quieres reemplazarlo?", "Exportar historial",
                JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE) != JOptionPane.YES_OPTION) {
            return;
        }
        Path destino = archivo.toPath();
        try {
            ExportadorCsv.exportar(movimientos, banco::nombreDeCuenta, destino);
            barra.mostrar(BarraEstado.Tipo.EXITO, movimientos.size() + " movimientos exportados a " + destino.getFileName() + ".");
        } catch (IOException e) {
            JOptionPane.showMessageDialog(this, "No se pudo guardar el archivo:\n" + e.getMessage(),
                    "Exportar historial", JOptionPane.ERROR_MESSAGE);
        }
    }
}
