package taller2pavanzada.ui.dialogos;

import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.GridLayout;
import java.math.BigDecimal;
import java.util.Optional;
import java.util.concurrent.atomic.AtomicReference;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTextField;

import com.formdev.flatlaf.FlatClientProperties;

import taller2pavanzada.dominio.Banco;
import taller2pavanzada.dominio.CuentaAhorro;
import taller2pavanzada.dominio.Dinero;
import taller2pavanzada.dominio.LectorNumeros;
import taller2pavanzada.dominio.Movimiento;
import taller2pavanzada.dominio.TipoMovimiento;
import taller2pavanzada.dominio.ValidacionException;
import taller2pavanzada.ui.componentes.Escuchas;
import taller2pavanzada.ui.componentes.Estilos;
import taller2pavanzada.ui.componentes.Iconos;
import taller2pavanzada.ui.componentes.PanelFormulario;
import taller2pavanzada.ui.componentes.Tarjeta;
import taller2pavanzada.ui.tema.TemaAhorro;

/** Diálogos de las operaciones sobre cuentas. Todas las reglas se validan en el dominio. */
public final class Dialogos {

    private Dialogos() {
    }

    public static Optional<CuentaAhorro> nuevaCuenta(Component origen, Banco banco) {
        JTextField nombre = Estilos.campo("Por ejemplo: Fondo de emergencia", 24);
        JTextField saldo = Estilos.campo("0", 24);
        saldo.putClientProperty(FlatClientProperties.TEXT_FIELD_LEADING_COMPONENT,
                Estilos.texto("$", null, TemaAhorro.TEXTO_SECUNDARIO));

        PanelFormulario formulario = new PanelFormulario();
        formulario.agregar("Nombre de la cuenta", nombre, "Máximo " + CuentaAhorro.LONGITUD_MAXIMA_NOMBRE + " caracteres.");
        formulario.agregar("Saldo inicial", saldo, "Puedes empezar en cero. Ejemplo: 200.000 o 150.000,50");

        AtomicReference<CuentaAhorro> creada = new AtomicReference<>();
        boolean ok = DialogoFormulario.mostrar(origen, "Nueva cuenta",
                "Crea una cuenta de ahorro con el saldo que quieras.", formulario, nombre,
                Estilos.botonPrimario("Crear cuenta", Iconos.AGREGAR),
                () -> creada.set(banco.crearCuenta(nombre.getText(), LectorNumeros.leerMontoOpcional(saldo.getText()))));
        return ok ? Optional.of(creada.get()) : Optional.empty();
    }

    public static boolean renombrar(Component origen, Banco banco, CuentaAhorro cuenta) {
        JTextField nombre = Estilos.campo("Nuevo nombre", 24);
        nombre.setText(cuenta.getNombre());
        nombre.selectAll();
        PanelFormulario formulario = new PanelFormulario();
        formulario.agregar("Nombre de la cuenta", nombre, "Máximo " + CuentaAhorro.LONGITUD_MAXIMA_NOMBRE + " caracteres.");
        return DialogoFormulario.mostrar(origen, "Renombrar cuenta", null, formulario, nombre,
                Estilos.botonPrimario("Guardar", null),
                () -> banco.renombrarCuenta(cuenta.getId(), nombre.getText()));
    }

    /** Depósito o retiro con vista previa del saldo resultante. */
    public static Optional<Movimiento> movimiento(Component origen, Banco banco, CuentaAhorro cuenta, TipoMovimiento tipo) {
        if (tipo != TipoMovimiento.DEPOSITO && tipo != TipoMovimiento.RETIRO) {
            throw new IllegalArgumentException("Solo se admiten depósitos y retiros: " + tipo);
        }
        boolean deposito = tipo == TipoMovimiento.DEPOSITO;
        JTextField monto = Estilos.campo("0", 24);
        monto.putClientProperty(FlatClientProperties.TEXT_FIELD_LEADING_COMPONENT,
                Estilos.texto("$", null, TemaAhorro.TEXTO_SECUNDARIO));

        JLabel disponible = Estilos.texto(Dinero.formatear(cuenta.getSaldo()), "h4", TemaAhorro.TEXTO);
        JLabel despues = Estilos.texto(Dinero.formatear(cuenta.getSaldo()), "h4", TemaAhorro.TEXTO);
        Tarjeta resumen = new Tarjeta(new GridLayout(2, 2, 16, 4), 14);
        resumen.setFondo(TemaAhorro.SUPERFICIE_SUAVE);
        resumen.add(Estilos.etiqueta("Saldo disponible"));
        resumen.add(Estilos.etiqueta("Saldo después de la operación"));
        resumen.add(disponible);
        resumen.add(despues);

        Escuchas.alEditar(monto, () -> despues.setText(vistaPrevia(cuenta.getSaldo(), monto.getText(), deposito)));

        PanelFormulario formulario = new PanelFormulario();
        formulario.agregar(deposito ? "Monto a depositar" : "Monto a retirar", monto,
                deposito ? "Debe ser mayor que cero." : "No puede superar el saldo disponible.");
        JPanel contenido = new JPanel(new BorderLayout(0, 16));
        contenido.setOpaque(false);
        contenido.add(resumen, BorderLayout.NORTH);
        contenido.add(formulario, BorderLayout.CENTER);
        contenido.setBorder(BorderFactory.createEmptyBorder(4, 0, 0, 0));

        JButton aceptar = deposito
                ? Estilos.botonPositivo("Depositar", Iconos.DEPOSITAR)
                : Estilos.botonPrimario("Retirar", Iconos.RETIRAR);
        AtomicReference<Movimiento> resultado = new AtomicReference<>();
        boolean ok = DialogoFormulario.mostrar(origen,
                (deposito ? "Depositar en " : "Retirar de ") + cuenta.getNombre(), null, contenido, monto, aceptar,
                () -> {
                    BigDecimal valor = LectorNumeros.leerMonto(monto.getText());
                    resultado.set(deposito ? banco.depositar(cuenta.getId(), valor) : banco.retirar(cuenta.getId(), valor));
                });
        return ok ? Optional.of(resultado.get()) : Optional.empty();
    }

    private static String vistaPrevia(BigDecimal saldo, String texto, boolean deposito) {
        try {
            BigDecimal valor = Dinero.validarMontoPositivo(LectorNumeros.leerMonto(texto));
            BigDecimal resultado = deposito ? saldo.add(valor) : saldo.subtract(valor);
            return resultado.signum() < 0 ? "Fondos insuficientes" : Dinero.formatear(resultado);
        } catch (ValidacionException e) {
            return Dinero.formatear(saldo);
        }
    }

    public static boolean confirmarEliminacion(Component origen, Banco banco, CuentaAhorro cuenta) {
        int movimientos = banco.movimientosDe(cuenta.getId()).size();
        String mensaje = "<html><body style='width: 320px'>"
                + "<b>¿Eliminar la cuenta \"" + escaparHtml(cuenta.getNombre()) + "\"?</b><br><br>"
                + "Se borrarán su saldo de " + Dinero.formatear(cuenta.getSaldo()) + " y sus "
                + movimientos + (movimientos == 1 ? " movimiento" : " movimientos") + " del historial. "
                + "Esta acción no se puede deshacer.</body></html>";
        Object[] opciones = {"Eliminar cuenta", "Cancelar"};
        int eleccion = JOptionPane.showOptionDialog(origen, mensaje, "Eliminar cuenta",
                JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE, null, opciones, opciones[1]);
        return eleccion == 0;
    }

    static String escaparHtml(String texto) {
        return texto.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;").replace("\"", "&quot;");
    }
}
