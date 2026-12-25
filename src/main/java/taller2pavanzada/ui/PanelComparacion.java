package taller2pavanzada.ui;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridLayout;
import java.math.BigDecimal;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.Icon;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.table.AbstractTableModel;
import javax.swing.table.DefaultTableCellRenderer;

import com.formdev.flatlaf.FlatClientProperties;
import com.formdev.flatlaf.ui.FlatUIUtils;
import com.formdev.flatlaf.util.UIScale;

import taller2pavanzada.dominio.Banco;
import taller2pavanzada.dominio.Dinero;
import taller2pavanzada.dominio.LectorNumeros;
import taller2pavanzada.dominio.Proyeccion;
import taller2pavanzada.dominio.Simulador;
import taller2pavanzada.dominio.TasaInteres;
import taller2pavanzada.dominio.ValidacionException;
import taller2pavanzada.ui.componentes.Escuchas;
import taller2pavanzada.ui.componentes.Estilos;
import taller2pavanzada.ui.componentes.GraficoLinea;
import taller2pavanzada.ui.componentes.Iconos;
import taller2pavanzada.ui.componentes.PanelFormulario;
import taller2pavanzada.ui.componentes.Tarjeta;
import taller2pavanzada.ui.tema.TemaAhorro;

/** Pestaña de comparación: proyecta el mismo saldo con distintas tasas o aportes mensuales. */
final class PanelComparacion extends JPanel {

    private static final int MAX_ESCENARIOS = TemaAhorro.SERIES.length;
    private static final int MIN_ESCENARIOS = 2;

    private final Banco banco;
    private final SelectorSaldoInicial origen = new SelectorSaldoInicial();
    private final SelectorPlazo plazo = new SelectorPlazo();
    private final List<Escenario> escenarios = new ArrayList<>();
    private final JPanel listaEscenarios = new JPanel();
    private final JButton agregar = Estilos.botonDiscreto("Agregar escenario", Iconos.AGREGAR, TemaAhorro.PRIMARIO);
    private final JLabel errorGeneral = Estilos.mensajeError();

    private final GraficoLinea grafico = new GraficoLinea();
    private final ModeloResultados modeloResultados = new ModeloResultados();
    private final JLabel conclusion = Estilos.texto(" ", "large", TemaAhorro.TEXTO);

    PanelComparacion(Banco banco) {
        super(new BorderLayout(20, 0));
        this.banco = banco;
        setOpaque(false);
        plazo.setMeses(24);
        add(crearFormulario(), BorderLayout.WEST);
        add(crearResultados(), BorderLayout.CENTER);

        TasaInteres actual = banco.getTasa();
        agregarEscenario(actual, Dinero.CERO);
        agregarEscenario(tasaMas(actual, BigDecimal.ONE), Dinero.CERO);
        agregarEscenario(actual, new BigDecimal("50000"));
        refrescar();
    }

    void refrescar() {
        origen.setCuentas(banco.getCuentas());
        recalcular();
    }

    // ---------------------------------------------------------------- construcción

    private JPanel crearFormulario() {
        listaEscenarios.setLayout(new BoxLayout(listaEscenarios, BoxLayout.Y_AXIS));
        listaEscenarios.setOpaque(false);
        agregar.addActionListener(e -> {
            agregarEscenario(banco.getTasa(), Dinero.CERO);
            recalcular();
        });
        JPanel filaAgregar = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        filaAgregar.setOpaque(false);
        filaAgregar.add(agregar);

        PanelFormulario formulario = new PanelFormulario();
        formulario.agregar("Cuenta", origen.getCombo(), null);
        formulario.agregar("Saldo inicial", origen.getCampoSaldo(), null);
        formulario.agregar("Plazo", plazo, null);
        formulario.agregarLibre(Estilos.texto("Escenarios", "semibold", TemaAhorro.TEXTO), 10);
        formulario.agregarLibre(listaEscenarios, 8);
        formulario.agregarLibre(filaAgregar, 2);
        formulario.agregarLibre(errorGeneral, 4);
        formulario.agregarLibre(Estilos.aviso("Esto es una simulación", PanelSimulacion.ADVERTENCIA, 225), 8);
        formulario.cerrar();

        Escuchas.alEditar(origen.getCampoSaldo(), this::recalcular);
        plazo.alCambiar(this::recalcular);

        Tarjeta tarjeta = new Tarjeta(new BorderLayout(0, 16), 22);
        tarjeta.add(Estilos.texto("Comparar escenarios", "h3", TemaAhorro.TEXTO), BorderLayout.NORTH);
        tarjeta.add(formulario, BorderLayout.CENTER);
        return PanelSimulacion.envolverConDesplazamiento(tarjeta, 352);
    }

    private JPanel crearResultados() {
        grafico.setRellenarArea(false);
        grafico.setMensajeVacio("Completa los datos para comparar");
        Tarjeta tarjetaGrafico = new Tarjeta(new BorderLayout(0, 10), 20);
        tarjetaGrafico.add(Estilos.subtitulo("Crecimiento del saldo por escenario"), BorderLayout.NORTH);
        tarjetaGrafico.add(grafico, BorderLayout.CENTER);

        JTable tabla = new JTable(modeloResultados);
        tabla.setFillsViewportHeight(true);
        tabla.getTableHeader().setReorderingAllowed(false);
        tabla.setDefaultRenderer(BigDecimal.class, new RenderizadoresTabla.Moneda(false, false));
        tabla.getColumnModel().getColumn(3).setCellRenderer(new RenderizadoresTabla.Moneda(false, true));
        tabla.getColumnModel().getColumn(5).setCellRenderer(new RenderizadoresTabla.Moneda(true, false));
        tabla.getColumnModel().getColumn(0).setCellRenderer(new RenderizadorEscenario());
        JScrollPane desplazamiento = new JScrollPane(tabla);
        desplazamiento.setBorder(BorderFactory.createEmptyBorder());

        JPanel cabecera = new JPanel(new BorderLayout(0, 6));
        cabecera.setOpaque(false);
        cabecera.setBorder(BorderFactory.createEmptyBorder(0, 19, 0, 19));
        cabecera.add(Estilos.subtitulo("Resultados"), BorderLayout.NORTH);
        cabecera.add(conclusion, BorderLayout.CENTER);

        Tarjeta tarjetaTabla = new Tarjeta(new BorderLayout(0, 12), 0);
        tarjetaTabla.setBorder(BorderFactory.createEmptyBorder(16, 1, 8, 1));
        tarjetaTabla.add(cabecera, BorderLayout.NORTH);
        tarjetaTabla.add(desplazamiento, BorderLayout.CENTER);
        tarjetaTabla.setPreferredSize(new Dimension(0, UIScale.scale(250)));

        JPanel resultados = new JPanel(new BorderLayout(0, 16));
        resultados.setOpaque(false);
        resultados.add(tarjetaGrafico, BorderLayout.CENTER);
        resultados.add(tarjetaTabla, BorderLayout.SOUTH);
        return resultados;
    }

    private void agregarEscenario(TasaInteres tasa, BigDecimal aporte) {
        if (escenarios.size() >= MAX_ESCENARIOS) {
            return;
        }
        Escenario escenario = new Escenario(tasa, aporte);
        escenarios.add(escenario);
        reconstruirLista();
    }

    private void quitarEscenario(Escenario escenario) {
        if (escenarios.size() > MIN_ESCENARIOS) {
            escenarios.remove(escenario);
            reconstruirLista();
            recalcular();
        }
    }

    private void reconstruirLista() {
        listaEscenarios.removeAll();
        for (int i = 0; i < escenarios.size(); i++) {
            Escenario escenario = escenarios.get(i);
            escenario.setIndice(i);
            escenario.quitar.setEnabled(escenarios.size() > MIN_ESCENARIOS);
            if (i > 0) {
                listaEscenarios.add(Box.createVerticalStrut(10));
            }
            listaEscenarios.add(escenario.panel);
        }
        agregar.setEnabled(escenarios.size() < MAX_ESCENARIOS);
        listaEscenarios.revalidate();
        listaEscenarios.repaint();
    }

    // ---------------------------------------------------------------- cálculo

    private void recalcular() {
        Estilos.marcarError(origen.getCampoSaldo(), false);
        Estilos.mostrarError(errorGeneral, null);
        BigDecimal saldo;
        try {
            saldo = origen.leerSaldo();
        } catch (ValidacionException e) {
            Estilos.marcarError(origen.getCampoSaldo(), true);
            Estilos.mostrarError(errorGeneral, "Saldo inicial: " + e.getMessage());
            mostrar(List.of());
            return;
        }

        int meses = plazo.getMeses();
        List<Resultado> resultados = new ArrayList<>();
        boolean hayErrores = false;
        for (Escenario escenario : escenarios) {
            try {
                Proyeccion proyeccion = Simulador.proyectar(saldo, escenario.leerTasa(), meses, escenario.leerAporte());
                escenario.mostrarError(null);
                resultados.add(new Resultado(escenario.nombre(), escenario.color(), proyeccion));
            } catch (ValidacionException e) {
                escenario.mostrarError(e.getMessage());
                hayErrores = true;
            }
        }
        if (hayErrores) {
            Estilos.mostrarError(errorGeneral, "Revisa los escenarios marcados en rojo.");
        }
        mostrar(resultados);
    }

    private void mostrar(List<Resultado> resultados) {
        modeloResultados.setResultados(resultados);
        if (resultados.isEmpty()) {
            grafico.setDatos(List.of(), List.of());
            conclusion.setText(" ");
            return;
        }

        YearMonth mesActual = YearMonth.now();
        int meses = resultados.get(0).proyeccion().meses();
        List<String> etiquetas = new ArrayList<>();
        List<String> detalles = new ArrayList<>();
        for (int mes = 0; mes <= meses; mes++) {
            String periodo = Formatos.mesAnio(mesActual.plusMonths(mes));
            etiquetas.add(mes == 0 ? "Hoy" : periodo);
            detalles.add(mes == 0 ? "Hoy (saldo inicial)" : "Mes " + mes + " · " + periodo);
        }
        List<GraficoLinea.Serie> series = new ArrayList<>();
        for (Resultado resultado : resultados) {
            List<BigDecimal> saldos = resultado.proyeccion().puntos().stream().map(Proyeccion.Punto::saldo).toList();
            series.add(new GraficoLinea.Serie(resultado.nombre(), resultado.color(), saldos));
        }
        grafico.setDatos(etiquetas, detalles, series);

        Resultado base = resultados.get(0);
        Resultado mejor = resultados.stream()
                .max(Comparator.comparing((Resultado r) -> r.proyeccion().saldoFinal()))
                .orElseThrow();
        boolean todosIguales = resultados.stream()
                .allMatch(r -> r.proyeccion().saldoFinal().compareTo(base.proyeccion().saldoFinal()) == 0);
        BigDecimal diferencia = mejor.proyeccion().saldoFinal().subtract(base.proyeccion().saldoFinal());
        if (todosIguales) {
            conclusion.setText("Todos los escenarios terminan con " + Dinero.formatear(base.proyeccion().saldoFinal())
                    + " en " + meses + " meses.");
        } else if (diferencia.signum() == 0) {
            conclusion.setText("El " + minuscula(base.nombre()) + " es el que más crece: termina con "
                    + Dinero.formatear(base.proyeccion().saldoFinal()) + " en " + meses + " meses.");
        } else {
            conclusion.setText("El " + minuscula(mejor.nombre()) + " termina con " + Dinero.formatear(diferencia)
                    + " más que el " + minuscula(base.nombre()) + " en " + meses + " meses.");
        }
        conclusion.setForeground(TemaAhorro.TEXTO);
    }

    private static String minuscula(String texto) {
        return Character.toLowerCase(texto.charAt(0)) + texto.substring(1);
    }

    private static TasaInteres tasaMas(TasaInteres tasa, BigDecimal puntos) {
        BigDecimal valor = tasa.porcentajeAnual().add(puntos);
        return new TasaInteres(valor.min(TasaInteres.MAXIMO));
    }

    // ---------------------------------------------------------------- tipos auxiliares

    private record Resultado(String nombre, Color color, Proyeccion proyeccion) {
    }

    /** Editor de un escenario: tasa y aporte mensual, con su color en la gráfica. */
    private final class Escenario {
        private final Tarjeta panel = new Tarjeta(new BorderLayout(0, 6), 12);
        private final JLabel titulo = Estilos.texto("", "semibold", TemaAhorro.TEXTO);
        private final JButton quitar = Estilos.botonIcono(Iconos.CERRAR, "Quitar escenario", TemaAhorro.TEXTO_SECUNDARIO);
        private final JTextField tasa = Estilos.campo("4,5", 5);
        private final JTextField aporte = Estilos.campo("0", 8);
        private final JLabel error = Estilos.mensajeError();
        private int indice;

        Escenario(TasaInteres tasaInicial, BigDecimal aporteInicial) {
            tasa.setText(tasaInicial.formatearSinSimbolo());
            aporte.setText(aporteInicial.signum() == 0 ? "" : Dinero.formatearSinSimbolo(aporteInicial));
            tasa.putClientProperty(FlatClientProperties.TEXT_FIELD_TRAILING_COMPONENT,
                    Estilos.texto("%", null, TemaAhorro.TEXTO_SECUNDARIO));
            aporte.putClientProperty(FlatClientProperties.TEXT_FIELD_LEADING_COMPONENT,
                    Estilos.texto("$", null, TemaAhorro.TEXTO_SECUNDARIO));
            aporte.putClientProperty(FlatClientProperties.PLACEHOLDER_TEXT, "0");
            quitar.addActionListener(e -> quitarEscenario(this));
            Escuchas.alEditar(tasa, PanelComparacion.this::recalcular);
            Escuchas.alEditar(aporte, PanelComparacion.this::recalcular);

            titulo.setIconTextGap(8);
            JPanel cabecera = new JPanel(new BorderLayout());
            cabecera.setOpaque(false);
            cabecera.add(titulo, BorderLayout.WEST);
            cabecera.add(quitar, BorderLayout.EAST);

            JPanel campos = new JPanel(new GridLayout(1, 2, 10, 0));
            campos.setOpaque(false);
            campos.add(campoConEtiqueta("Tasa anual", tasa));
            campos.add(campoConEtiqueta("Aporte mensual", aporte));

            panel.setFondo(TemaAhorro.SUPERFICIE_SUAVE);
            panel.add(cabecera, BorderLayout.NORTH);
            panel.add(campos, BorderLayout.CENTER);
            panel.add(error, BorderLayout.SOUTH);
        }

        private JPanel campoConEtiqueta(String texto, JTextField campo) {
            JPanel panelCampo = new JPanel(new BorderLayout(0, 4));
            panelCampo.setOpaque(false);
            JLabel etiqueta = Estilos.etiqueta(texto);
            etiqueta.setLabelFor(campo);
            panelCampo.add(etiqueta, BorderLayout.NORTH);
            panelCampo.add(campo, BorderLayout.CENTER);
            return panelCampo;
        }

        void setIndice(int indice) {
            this.indice = indice;
            titulo.setText(nombre());
            titulo.setIcon(new Punto(color()));
            tasa.getAccessibleContext().setAccessibleName("Tasa anual del " + minuscula(nombre()));
            aporte.getAccessibleContext().setAccessibleName("Aporte mensual del " + minuscula(nombre()));
        }

        String nombre() {
            return "Escenario " + (char) ('A' + indice);
        }

        Color color() {
            return TemaAhorro.SERIES[indice % TemaAhorro.SERIES.length];
        }

        TasaInteres leerTasa() {
            try {
                return LectorNumeros.leerTasa(tasa.getText());
            } catch (ValidacionException e) {
                Estilos.marcarError(tasa, true);
                throw e;
            }
        }

        BigDecimal leerAporte() {
            try {
                return Dinero.validarMontoNoNegativo(LectorNumeros.leerMontoOpcional(aporte.getText()));
            } catch (ValidacionException e) {
                Estilos.marcarError(aporte, true);
                throw e;
            }
        }

        void mostrarError(String mensaje) {
            if (mensaje == null) {
                Estilos.marcarError(tasa, false);
                Estilos.marcarError(aporte, false);
            }
            Estilos.mostrarError(error, mensaje);
        }
    }

    /** Círculo de color usado como icono de cada escenario. */
    private static final class Punto implements Icon {
        private final Color color;

        Punto(Color color) {
            this.color = color;
        }

        @Override
        public void paintIcon(Component c, Graphics g, int x, int y) {
            Graphics2D g2 = (Graphics2D) g.create();
            try {
                FlatUIUtils.setRenderingHints(g2);
                g2.setColor(color);
                g2.fillOval(x, y, getIconWidth(), getIconHeight());
            } finally {
                g2.dispose();
            }
        }

        @Override
        public int getIconWidth() {
            return UIScale.scale(10);
        }

        @Override
        public int getIconHeight() {
            return UIScale.scale(10);
        }
    }

    private static final class RenderizadorEscenario extends DefaultTableCellRenderer {
        @Override
        public Component getTableCellRendererComponent(JTable tabla, Object valor, boolean seleccionada,
                                                                boolean foco, int fila, int columna) {
            super.getTableCellRendererComponent(tabla, valor, seleccionada, false, fila, columna);
            Color color = ((ModeloResultados) tabla.getModel()).colorDe(fila);
            setIcon(color == null ? null : new Punto(color));
            setIconTextGap(8);
            putClientProperty(FlatClientProperties.STYLE, "font: $semibold.font");
            return this;
        }
    }

    private static final class ModeloResultados extends AbstractTableModel {
        private static final String[] COLUMNAS = {"Escenario", "Tasa anual", "Aporte mensual", "Saldo final",
                "Interés total", "Diferencia vs. A"};
        private static final Class<?>[] TIPOS = {String.class, String.class, BigDecimal.class, BigDecimal.class,
                BigDecimal.class, BigDecimal.class};

        private List<Resultado> resultados = List.of();

        void setResultados(List<Resultado> resultados) {
            this.resultados = List.copyOf(resultados);
            fireTableDataChanged();
        }

        Color colorDe(int fila) {
            return fila < resultados.size() ? resultados.get(fila).color() : null;
        }

        @Override
        public int getRowCount() {
            return resultados.size();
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
            Resultado r = resultados.get(fila);
            Proyeccion p = r.proyeccion();
            return switch (columna) {
                case 0 -> r.nombre();
                case 1 -> p.tasa().formatear();
                case 2 -> p.aporteMensual();
                case 3 -> p.saldoFinal();
                case 4 -> p.interesTotal();
                case 5 -> fila == 0 ? null : p.saldoFinal().subtract(resultados.get(0).proyeccion().saldoFinal());
                default -> throw new IndexOutOfBoundsException(columna);
            };
        }
    }
}
