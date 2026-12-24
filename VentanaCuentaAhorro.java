package Taller2PAvanzada;

import java.awt.BorderLayout;
import java.awt.GridLayout;
import java.text.NumberFormat;
import java.util.Locale;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.SwingConstants;
import javax.swing.border.EmptyBorder;

@SuppressWarnings("serial")
public class VentanaCuentaAhorro extends JFrame {

    private static final double SALDO_INICIAL_AHORRADOR1 = 200000.00;
    private static final double SALDO_INICIAL_AHORRADOR2 = 300000.00;

    private final NumberFormat formatoMoneda = NumberFormat.getCurrencyInstance(Locale.forLanguageTag("es-CO"));

    private CuentaAhorro ahorrador1;
    private CuentaAhorro ahorrador2;

    private final JTextArea txtResultados = new JTextArea();
    private final JLabel lblTasa = new JLabel();
    private final JLabel lblSaldo1 = new JLabel();
    private final JLabel lblSaldo2 = new JLabel();

    public VentanaCuentaAhorro() {
        setTitle("Cuenta Ahorro - Taller 2 POO");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setBounds(100, 100, 760, 520);
        setLocationRelativeTo(null);

        JPanel contentPane = new JPanel(new BorderLayout(10, 10));
        contentPane.setBorder(new EmptyBorder(12, 12, 12, 12));
        setContentPane(contentPane);

        contentPane.add(crearPanelSuperior(), BorderLayout.NORTH);
        contentPane.add(crearPanelCentral(), BorderLayout.CENTER);
        contentPane.add(crearPanelInferior(), BorderLayout.SOUTH);

        reiniciarEjemplo();
        actualizarVistaInicial();
    }

    private JPanel crearPanelSuperior() {
        JPanel panelSuperior = new JPanel(new BorderLayout(10, 10));

        JLabel lblTitulo = new JLabel("TDA CuentaAhorro", SwingConstants.CENTER);
        lblTitulo.setBorder(BorderFactory.createEmptyBorder(4, 4, 8, 4));
        panelSuperior.add(lblTitulo, BorderLayout.NORTH);

        JPanel panelDatos = new JPanel(new GridLayout(1, 3, 10, 10));
        panelDatos.add(lblTasa);
        panelDatos.add(lblSaldo1);
        panelDatos.add(lblSaldo2);
        panelSuperior.add(panelDatos, BorderLayout.CENTER);

        return panelSuperior;
    }

    private JPanel crearPanelCentral() {
        JPanel panelCentral = new JPanel(new BorderLayout());
        txtResultados.setEditable(false);
        txtResultados.setLineWrap(true);
        txtResultados.setWrapStyleWord(true);
        txtResultados.setText("Presione \"Reiniciar ejemplo\" para iniciar la demostración.");
        panelCentral.add(new JScrollPane(txtResultados), BorderLayout.CENTER);
        return panelCentral;
    }

    private JPanel crearPanelInferior() {
        JPanel panelInferior = new JPanel(new GridLayout(1, 4, 10, 10));

        JButton btnReiniciar = new JButton("Reiniciar ejemplo");
        btnReiniciar.addActionListener(e -> {
            reiniciarEjemplo();
            actualizarVistaInicial();
        });

        JButton btnAplicar4 = new JButton("Aplicar 4% y calcular");
        btnAplicar4.addActionListener(e -> {
            asegurarCuentas();
            CuentaAhorro.ModificaTasaInteres(4.0);
            registrarCalculo("4%", "Primer mes");
            actualizarResumen();
        });

        JButton btnAplicar5 = new JButton("Aplicar 5% y calcular");
        btnAplicar5.addActionListener(e -> {
            asegurarCuentas();
            CuentaAhorro.ModificaTasaInteres(5.0);
            registrarCalculo("5%", "Segundo mes");
            actualizarResumen();
        });

        JButton btnSalir = new JButton("Salir");
        btnSalir.addActionListener(e -> dispose());

        panelInferior.add(btnReiniciar);
        panelInferior.add(btnAplicar4);
        panelInferior.add(btnAplicar5);
        panelInferior.add(btnSalir);

        return panelInferior;
    }

    private void reiniciarEjemplo() {
        ahorrador1 = new CuentaAhorro(SALDO_INICIAL_AHORRADOR1);
        ahorrador2 = new CuentaAhorro(SALDO_INICIAL_AHORRADOR2);
        CuentaAhorro.ModificaTasaInteres(4.0);
    }

    private void asegurarCuentas() {
        if (ahorrador1 == null || ahorrador2 == null) {
            reiniciarEjemplo();
        }
    }

    private void actualizarVistaInicial() {
        txtResultados.setText("Demostración inicial preparada.\n\n"
                + "1. Se crean dos cuentas con saldos de $200000.00 y $300000.00.\n"
                + "2. Se establece la tasa anual en 4%.\n"
                + "3. Use los botones para calcular el interés mensual y luego cambiar a 5%.\n");
        actualizarResumen();
    }

    private void registrarCalculo(String tasaTexto, String periodo) {
        double interes1 = ahorrador1.CalculaInteresMensual();
        double interes2 = ahorrador2.CalculaInteresMensual();

        txtResultados.append("\n" + periodo + " con tasa anual de " + tasaTexto + ":\n");
        txtResultados.append("- Ahorrador 1 genera " + formatoMoneda.format(interes1)
                + " y queda con " + formatoMoneda.format(ahorrador1.ObtenerSaldoAhorro()) + ".\n");
        txtResultados.append("- Ahorrador 2 genera " + formatoMoneda.format(interes2)
                + " y queda con " + formatoMoneda.format(ahorrador2.ObtenerSaldoAhorro()) + ".\n");
    }

    private void actualizarResumen() {
        lblTasa.setHorizontalAlignment(SwingConstants.CENTER);
        lblSaldo1.setHorizontalAlignment(SwingConstants.CENTER);
        lblSaldo2.setHorizontalAlignment(SwingConstants.CENTER);

        lblTasa.setText("Tasa anual actual: " + formatoTasa(CuentaAhorro.ObtenerTasaInteresAnual()));
        lblSaldo1.setText("Ahorrador 1: " + formatoMoneda.format(ahorrador1.ObtenerSaldoAhorro()));
        lblSaldo2.setText("Ahorrador 2: " + formatoMoneda.format(ahorrador2.ObtenerSaldoAhorro()));
    }

    private String formatoTasa(double tasa) {
        return String.format(Locale.US, "%.2f%%", tasa);
    }
}

