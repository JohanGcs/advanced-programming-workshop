package taller2pavanzada.ui;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.time.LocalDate;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTextField;

import com.formdev.flatlaf.FlatClientProperties;

import taller2pavanzada.dominio.Banco;
import taller2pavanzada.dominio.Dinero;
import taller2pavanzada.dominio.LectorNumeros;
import taller2pavanzada.dominio.TasaInteres;
import taller2pavanzada.dominio.ValidacionException;
import taller2pavanzada.ui.componentes.BarraEstado;
import taller2pavanzada.ui.componentes.Escuchas;
import taller2pavanzada.ui.componentes.Estilos;
import taller2pavanzada.ui.componentes.Iconos;
import taller2pavanzada.ui.componentes.Tarjeta;
import taller2pavanzada.ui.tema.TemaAhorro;

/** Encabezado: nombre de la aplicación, acciones globales, indicadores y editor de la tasa anual. */
final class PanelEncabezado extends JPanel {

    private static final String AYUDA_TASA = "Entre 0 % y 30 %, hasta dos decimales.";

    private final Banco banco;
    private final BarraEstado barra;

    private final JLabel saldoTotal = Estilos.cifra("", "h1");
    private final JLabel numeroCuentas = Estilos.etiqueta("");
    private final JLabel interesEstimado = Estilos.cifra("", "h1");
    private final JLabel interesesGanados = Estilos.cifra("", "h1");
    private final JTextField campoTasa = Estilos.campo("4,5", 5);
    private final JButton actualizarTasa = Estilos.botonPrimario("Actualizar", null);
    private final JLabel notaTasa = Estilos.etiqueta(AYUDA_TASA);

    PanelEncabezado(Banco banco, BarraEstado barra, Acciones acciones) {
        super(new BorderLayout(0, 20));
        this.banco = banco;
        this.barra = barra;
        setOpaque(false);

        // Fila 1: identidad y acciones globales.
        JLabel logo = new JLabel(Iconos.logo(40));
        JPanel textos = new JPanel(new BorderLayout(0, 2));
        textos.setOpaque(false);
        textos.add(Estilos.texto(TemaAhorro.NOMBRE, "h1", TemaAhorro.TEXTO), BorderLayout.NORTH);
        textos.add(Estilos.descripcion(Formatos.fechaLarga(LocalDate.now()) + " · Resumen de tus cuentas de ahorro"),
                BorderLayout.SOUTH);
        JPanel identidad = new JPanel(new BorderLayout(14, 0));
        identidad.setOpaque(false);
        identidad.add(logo, BorderLayout.WEST);
        identidad.add(textos, BorderLayout.CENTER);

        JButton nueva = Estilos.botonSecundario("Nueva cuenta", Iconos.AGREGAR);
        nueva.addActionListener(e -> acciones.nuevaCuenta());
        JButton interes = Estilos.botonPositivo("Aplicar interés a todas", Iconos.INTERES);
        interes.setToolTipText("Abona a todas las cuentas el interés de un mes con la tasa actual");
        interes.addActionListener(e -> acciones.aplicarInteresATodas());
        JPanel botones = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        botones.setOpaque(false);
        botones.add(nueva);
        botones.add(interes);

        JPanel fila1 = new JPanel(new BorderLayout());
        fila1.setOpaque(false);
        fila1.add(identidad, BorderLayout.WEST);
        fila1.add(botones, BorderLayout.EAST);

        // Fila 2: indicadores.
        interesEstimado.setForeground(TemaAhorro.EXITO);
        interesesGanados.setForeground(TemaAhorro.EXITO);
        JPanel indicadores = new JPanel(new GridLayout(1, 4, 16, 0));
        indicadores.setOpaque(false);
        indicadores.add(Estilos.indicador("Saldo total", saldoTotal, numeroCuentas));
        indicadores.add(Estilos.indicador("Interés estimado del próximo mes", interesEstimado,
                Estilos.etiqueta("Con la tasa actual sobre todos los saldos")));
        indicadores.add(Estilos.indicador("Intereses ganados", interesesGanados,
                Estilos.etiqueta("Total abonado en el historial")));
        indicadores.add(crearEditorTasa());

        add(fila1, BorderLayout.NORTH);
        add(indicadores, BorderLayout.CENTER);
        refrescar();
    }

    void refrescar() {
        saldoTotal.setText(Dinero.formatear(banco.saldoTotal()));
        int cuentas = banco.getCuentas().size();
        numeroCuentas.setText(cuentas == 1 ? "En 1 cuenta" : "En " + cuentas + " cuentas");
        interesEstimado.setText("+ " + Dinero.formatear(banco.interesMensualEstimado()));
        interesesGanados.setText(Dinero.formatear(banco.interesesAbonados(null)));
        if (!campoTasa.isFocusOwner()) {
            campoTasa.setText(banco.getTasa().formatearSinSimbolo());
        }
        actualizarEstadoBotonTasa();
    }

    private Tarjeta crearEditorTasa() {
        campoTasa.putClientProperty(FlatClientProperties.TEXT_FIELD_TRAILING_COMPONENT,
                Estilos.texto("%", null, TemaAhorro.TEXTO_SECUNDARIO));
        campoTasa.putClientProperty(FlatClientProperties.STYLE, "font: $h3.font");
        campoTasa.getAccessibleContext().setAccessibleName("Tasa anual en porcentaje");
        campoTasa.addActionListener(e -> aplicarTasa());
        Escuchas.alEditar(campoTasa, this::alEditarTasa);
        actualizarTasa.addActionListener(e -> aplicarTasa());

        JPanel fila = new JPanel(new BorderLayout(8, 0));
        fila.setOpaque(false);
        fila.add(campoTasa, BorderLayout.CENTER);
        fila.add(actualizarTasa, BorderLayout.EAST);

        Tarjeta tarjeta = new Tarjeta(new BorderLayout(0, 6), 18);
        tarjeta.add(Estilos.etiqueta("Tasa anual · todas las cuentas"), BorderLayout.NORTH);
        tarjeta.add(fila, BorderLayout.CENTER);
        tarjeta.add(notaTasa, BorderLayout.SOUTH);
        tarjeta.setBorder(BorderFactory.createEmptyBorder(18, 18, 16, 18));
        return tarjeta;
    }

    private void alEditarTasa() {
        Estilos.marcarError(campoTasa, false);
        notaTasa.setForeground(TemaAhorro.TEXTO_SECUNDARIO);
        notaTasa.setIcon(null);
        notaTasa.setText(AYUDA_TASA);
        actualizarEstadoBotonTasa();
    }

    private void actualizarEstadoBotonTasa() {
        boolean distinta;
        try {
            distinta = !LectorNumeros.leerTasa(campoTasa.getText()).equals(banco.getTasa());
        } catch (ValidacionException e) {
            distinta = true;
        }
        actualizarTasa.setEnabled(distinta);
    }

    private void aplicarTasa() {
        try {
            TasaInteres nueva = LectorNumeros.leerTasa(campoTasa.getText());
            TasaInteres anterior = banco.getTasa();
            if (nueva.equals(anterior)) {
                return;
            }
            banco.cambiarTasa(nueva);
            campoTasa.setText(nueva.formatearSinSimbolo());
            barra.mostrar(BarraEstado.Tipo.EXITO, "Tasa anual actualizada de " + anterior.formatear() + " a "
                    + nueva.formatear() + ". Se usará en los próximos cálculos de interés.");
        } catch (ValidacionException e) {
            Estilos.marcarError(campoTasa, true);
            Estilos.mostrarError(notaTasa, e.getMessage());
            notaTasa.setForeground(TemaAhorro.PELIGRO);
            campoTasa.requestFocusInWindow();
        }
    }
}
