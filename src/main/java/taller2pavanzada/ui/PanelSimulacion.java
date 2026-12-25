package taller2pavanzada.ui;

import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.GridLayout;
import java.math.BigDecimal;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import javax.swing.BorderFactory;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;

import com.formdev.flatlaf.FlatClientProperties;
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
import taller2pavanzada.ui.componentes.PanelDesplazable;
import taller2pavanzada.ui.componentes.PanelFormulario;
import taller2pavanzada.ui.componentes.Tarjeta;
import taller2pavanzada.ui.tema.TemaAhorro;

/** Pestaña de proyección: estima el saldo y el interés acumulado a un plazo dado. Se recalcula al editar. */
final class PanelSimulacion extends JPanel {

    static final String ADVERTENCIA = "Supone una tasa constante, capitalización mensual y aportes al final de "
            + "cada mes. Los resultados son estimaciones y pueden diferir de los valores reales.";

    private final Banco banco;
    private final SelectorSaldoInicial origen = new SelectorSaldoInicial();
    private final SelectorPlazo plazo = new SelectorPlazo();
    private final JTextField aporte = Estilos.campo("0 (opcional)", 12);
    private final JTextField tasa = Estilos.campo("4,5", 6);
    private JLabel notaTasa;
    private final JLabel error = Estilos.mensajeError();

    private final JLabel tituloSaldo = Estilos.etiqueta("");
    private final JLabel saldoFinal = Estilos.cifra("—", "h1");
    private final JLabel interesTotal = Estilos.cifra("—", "h1");
    private final JLabel aportesTotales = Estilos.cifra("—", "h1");
    private final JLabel notaSaldo = Estilos.etiqueta(" ");
    private final GraficoLinea grafico = new GraficoLinea();
    private final ModeloTablaProyeccion modeloTabla = new ModeloTablaProyeccion();
    private TasaInteres tasaMostrada;

    PanelSimulacion(Banco banco) {
        super(new BorderLayout(20, 0));
        this.banco = banco;
        setOpaque(false);
        add(crearFormulario(), BorderLayout.WEST);
        add(crearResultados(), BorderLayout.CENTER);
        refrescar();
    }

    /** Preselecciona una cuenta (por ejemplo, al pulsar "Simular" en el panel principal). */
    void mostrarCuenta(UUID cuentaId) {
        origen.seleccionar(cuentaId);
        recalcular();
    }

    void refrescar() {
        origen.setCuentas(banco.getCuentas());
        // Si el usuario no cambió la tasa de la simulación, se sincroniza con la tasa actual.
        TasaInteres actual = banco.getTasa();
        if (tasaMostrada == null || tasa.getText().equals(tasaMostrada.formatearSinSimbolo())) {
            tasa.setText(actual.formatearSinSimbolo());
        }
        tasaMostrada = actual;
        notaTasa.setText("Tasa actual de las cuentas: " + actual.formatear());
        recalcular();
    }

    private JPanel crearFormulario() {
        tasa.putClientProperty(FlatClientProperties.TEXT_FIELD_TRAILING_COMPONENT,
                Estilos.texto("%", null, TemaAhorro.TEXTO_SECUNDARIO));
        aporte.putClientProperty(FlatClientProperties.TEXT_FIELD_LEADING_COMPONENT,
                Estilos.texto("$", null, TemaAhorro.TEXTO_SECUNDARIO));

        PanelFormulario formulario = new PanelFormulario();
        formulario.agregar("Cuenta", origen.getCombo(), "Se usa su saldo como punto de partida.");
        formulario.agregar("Saldo inicial", origen.getCampoSaldo(), "Puedes cambiarlo para probar otro monto.");
        formulario.agregar("Plazo", plazo, null);
        formulario.agregar("Aporte mensual", aporte, "Opcional. Se suma al final de cada mes.");
        notaTasa = formulario.agregar("Tasa anual", tasa, " ");
        formulario.agregarLibre(error, 6);
        formulario.agregarLibre(Estilos.aviso("Esto es una simulación", ADVERTENCIA, 225), 12);
        formulario.cerrar();

        Escuchas.alEditar(origen.getCampoSaldo(), this::recalcular);
        Escuchas.alEditar(aporte, this::recalcular);
        Escuchas.alEditar(tasa, this::recalcular);
        plazo.alCambiar(this::recalcular);

        Tarjeta tarjeta = new Tarjeta(new BorderLayout(0, 16), 22);
        tarjeta.add(Estilos.texto("Proyección de ahorro", "h3", TemaAhorro.TEXTO), BorderLayout.NORTH);
        tarjeta.add(formulario, BorderLayout.CENTER);
        return envolverConDesplazamiento(tarjeta, 352);
    }

    private JPanel crearResultados() {
        interesTotal.setForeground(TemaAhorro.EXITO);
        JPanel indicadores = new JPanel(new GridLayout(1, 3, 16, 0));
        indicadores.setOpaque(false);
        indicadores.add(Estilos.indicador(tituloSaldo, saldoFinal, notaSaldo));
        indicadores.add(Estilos.indicador("Interés acumulado", interesTotal, Estilos.etiqueta("Generado durante el plazo")));
        indicadores.add(Estilos.indicador("Total aportado", aportesTotales, Estilos.etiqueta("Suma de aportes mensuales")));

        grafico.setMensajeVacio("Completa los datos para ver la proyección");
        Tarjeta tarjetaGrafico = new Tarjeta(new BorderLayout(0, 10), 20);
        tarjetaGrafico.add(Estilos.subtitulo("Saldo estimado mes a mes"), BorderLayout.NORTH);
        tarjetaGrafico.add(grafico, BorderLayout.CENTER);

        JTable tabla = new JTable(modeloTabla);
        tabla.setFillsViewportHeight(true);
        tabla.setRowSelectionAllowed(true);
        tabla.getTableHeader().setReorderingAllowed(false);
        tabla.setDefaultRenderer(BigDecimal.class, new RenderizadoresTabla.Moneda(false, false));
        tabla.getColumnModel().getColumn(4).setCellRenderer(new RenderizadoresTabla.Moneda(false, true));
        tabla.getColumnModel().getColumn(0).setMaxWidth(UIScale.scale(70));
        JScrollPane desplazamiento = new JScrollPane(tabla);
        desplazamiento.setBorder(BorderFactory.createEmptyBorder());
        Tarjeta tarjetaTabla = new Tarjeta(new BorderLayout(0, 10), 0);
        tarjetaTabla.setBorder(BorderFactory.createEmptyBorder(16, 1, 8, 1));
        JLabel tituloTabla = Estilos.subtitulo("Detalle mensual");
        tituloTabla.setBorder(BorderFactory.createEmptyBorder(0, 19, 0, 0));
        tarjetaTabla.add(tituloTabla, BorderLayout.NORTH);
        tarjetaTabla.add(desplazamiento, BorderLayout.CENTER);

        JPanel cuerpo = new JPanel(new GridLayout(2, 1, 0, 16));
        cuerpo.setOpaque(false);
        cuerpo.add(tarjetaGrafico);
        cuerpo.add(tarjetaTabla);

        JPanel resultados = new JPanel(new BorderLayout(0, 16));
        resultados.setOpaque(false);
        resultados.add(indicadores, BorderLayout.NORTH);
        resultados.add(cuerpo, BorderLayout.CENTER);
        return resultados;
    }

    private void recalcular() {
        Estilos.marcarError(origen.getCampoSaldo(), false);
        Estilos.marcarError(aporte, false);
        Estilos.marcarError(tasa, false);
        int meses = plazo.getMeses();
        tituloSaldo.setText("Saldo estimado en " + meses + (meses == 1 ? " mes" : " meses"));

        JTextField campoActual = origen.getCampoSaldo();
        try {
            BigDecimal saldo = origen.leerSaldo();
            campoActual = aporte;
            BigDecimal aporteMensual = Dinero.validarMontoNoNegativo(LectorNumeros.leerMontoOpcional(aporte.getText()));
            campoActual = tasa;
            TasaInteres tasaSimulada = LectorNumeros.leerTasa(tasa.getText());
            campoActual = null;

            Proyeccion proyeccion = Simulador.proyectar(saldo, tasaSimulada, meses, aporteMensual);
            mostrar(proyeccion);
            Estilos.mostrarError(error, null);
        } catch (ValidacionException e) {
            if (campoActual != null) {
                Estilos.marcarError(campoActual, true);
            }
            Estilos.mostrarError(error, e.getMessage());
            mostrar(null);
        }
    }

    private void mostrar(Proyeccion proyeccion) {
        YearMonth mesActual = YearMonth.now();
        modeloTabla.setProyeccion(proyeccion, mesActual);
        if (proyeccion == null) {
            saldoFinal.setText("—");
            interesTotal.setText("—");
            aportesTotales.setText("—");
            notaSaldo.setText(" ");
            grafico.setDatos(List.of(), List.of());
            return;
        }
        saldoFinal.setText(Dinero.formatear(proyeccion.saldoFinal()));
        interesTotal.setText("+ " + Dinero.formatear(proyeccion.interesTotal()));
        aportesTotales.setText(Dinero.formatear(proyeccion.aportesTotales()));
        notaSaldo.setText("Hacia " + Formatos.mesAnio(mesActual.plusMonths(proyeccion.meses()))
                + " · tasa " + proyeccion.tasa().formatear());

        List<String> etiquetas = new ArrayList<>();
        List<String> detalles = new ArrayList<>();
        List<BigDecimal> saldos = new ArrayList<>();
        for (Proyeccion.Punto punto : proyeccion.puntos()) {
            String periodo = Formatos.mesAnio(mesActual.plusMonths(punto.mes()));
            etiquetas.add(punto.mes() == 0 ? "Hoy" : periodo);
            detalles.add(punto.mes() == 0 ? "Hoy (saldo inicial)" : "Mes " + punto.mes() + " · " + periodo);
            saldos.add(punto.saldo());
        }
        grafico.setDatos(etiquetas, detalles, List.of(new GraficoLinea.Serie("Saldo estimado", TemaAhorro.EXITO, saldos)));
    }

    /** Columna de ancho fijo con desplazamiento vertical cuando el formulario no cabe. */
    static JPanel envolverConDesplazamiento(JPanel contenido, int ancho) {
        JScrollPane desplazamiento = PanelDesplazable.envolver(contenido);
        JPanel envoltorio = new JPanel(new BorderLayout()) {
            @Override
            public Dimension getPreferredSize() {
                return new Dimension(UIScale.scale(ancho), super.getPreferredSize().height);
            }
        };
        envoltorio.setOpaque(false);
        envoltorio.add(desplazamiento);
        return envoltorio;
    }
}
