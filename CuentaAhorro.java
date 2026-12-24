package Taller2PAvanzada;

public class CuentaAhorro {

    private static double TasaInteresAnual;
    private double SaldoAhorro;

    public CuentaAhorro(double saldoInicial) {
        this.SaldoAhorro = saldoInicial;
    }

    public double CalculaInteresMensual() {
        double interesMensual = this.SaldoAhorro * (TasaInteresAnual / 1200.0);
        this.SaldoAhorro += interesMensual;
        return interesMensual;
    }

    public static void ModificaTasaInteres(double nuevaTasaAnual) {
        TasaInteresAnual = nuevaTasaAnual;
    }

    public static double ObtenerTasaInteresAnual() {
        return TasaInteresAnual;
    }

    public double ObtenerSaldoAhorro() {
        return SaldoAhorro;
    }

    public void EstablecerSaldoAhorro(double saldoAhorro) {
        this.SaldoAhorro = saldoAhorro;
    }
}

