# Panel de Ahorro · Advanced Programming Workshop

Aplicación de escritorio en Java (Swing + [FlatLaf](https://www.formdev.com/flatlaf/)) que parte del TDA
`CuentaAhorro` del taller: cuentas de ahorro que calculan el interés mensual a partir de una tasa anual común
(`saldo × tasa / 1200`). El código y los identificadores están en español.

## Funcionalidades

- **Cuentas configurables**: crear, renombrar y eliminar cuentas (con confirmación), con saldo inicial libre.
  La primera vez se crean las cuentas del taller: Ahorrador 1 ($ 200.000) y Ahorrador 2 ($ 300.000) al 4 %.
- **Depósitos y retiros**: los montos deben ser positivos, con máximo dos decimales, y no se puede retirar más
  del saldo disponible. El diálogo muestra el saldo resultante antes de confirmar.
- **Tasa editable**: campo para la tasa anual (0 % a 30 %, hasta dos decimales) con mensajes de validación.
- **Interés mensual**: se aplica a una cuenta o a todas a la vez.
- **Historial de movimientos**: fecha, cuenta, tipo, monto y saldo resultante; filtros por cuenta, período y tipo.
- **Proyección de ahorro**: plazo de 6, 12, 24 o 36 meses (o cualquier otro hasta 600), aporte mensual opcional,
  saldo estimado, interés acumulado, gráfica y detalle mes a mes. Se aclara que es una simulación.
- **Comparación de escenarios**: hasta 4 escenarios con distinta tasa o aporte, en una gráfica y una tabla.
- **Guardado automático y exportación**: los datos se guardan después de cada cambio y el historial filtrado
  se exporta a CSV.

Los montos usan `BigDecimal` con dos decimales y redondeo bancario (`HALF_EVEN`) para evitar errores de redondeo.

## Requisitos

- JDK 17 o superior. No hace falta instalar Maven: el proyecto incluye Maven Wrapper (`mvnw`).

## Ejecutar

```bash
# Windows
mvnw.cmd compile exec:java
# Linux / macOS
./mvnw compile exec:java
```

En IntelliJ IDEA: abrir `pom.xml` como proyecto Maven y ejecutar `taller2pavanzada.Main`.

Para generar un JAR ejecutable con todas las dependencias:

```bash
mvnw.cmd package
java -jar target/cuenta-ahorro-1.0.0-app.jar
```

## Pruebas

```bash
mvnw.cmd test
```

Cubren las reglas del dominio (interés, depósitos, retiros, validaciones, filtros, simulación), la lectura de
números en formato colombiano (`200.000,50`) y la persistencia en CSV.

## Datos

Se guardan en `~/.panel-de-ahorro/datos.csv` (en Windows, `C:\Users\<usuario>\.panel-de-ahorro\datos.csv`).
La ruta se puede cambiar con `-Dcuentaahorro.datos=<ruta>`. La escritura es atómica (archivo temporal y
reemplazo). Si el archivo está dañado, la aplicación lo conserva con el sufijo `.danado-<fecha>` y arranca con
los datos de ejemplo.

El CSV exportado usa UTF-8 con BOM, coma como separador y punto decimal; los retiros aparecen con signo negativo.

## Estructura

```
src/main/java/taller2pavanzada/
├── Main.java              Punto de entrada: tema, carga de datos y ventana
├── dominio/               Reglas del negocio, sin dependencias de Swing
│   ├── Banco              Cuentas, tasa común, historial y avisos de cambio
│   ├── CuentaAhorro       TDA de la cuenta (saldo en BigDecimal)
│   ├── TasaInteres        Tasa anual validada; calcula el interés mensual
│   ├── Movimiento, TipoMovimiento, Periodo, FiltroMovimientos
│   ├── Simulador, Proyeccion
│   └── Dinero, LectorNumeros, ValidacionException
├── persistencia/          Archivo de datos y exportación CSV
└── ui/                    Ventana, pestañas, diálogos, componentes y tema FlatLaf
```
