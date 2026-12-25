package taller2pavanzada.persistencia;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.Reader;
import java.util.ArrayList;
import java.util.List;

/** Lectura y escritura mínima de CSV según RFC 4180 (comillas dobles, saltos de línea dentro de campos). */
public final class Csv {

    public static final String FIN_DE_LINEA = "\r\n";

    private Csv() {
    }

    /** Une los campos en una línea CSV terminada en CRLF. */
    public static String fila(List<String> campos) {
        StringBuilder linea = new StringBuilder();
        for (int i = 0; i < campos.size(); i++) {
            if (i > 0) {
                linea.append(',');
            }
            linea.append(escapar(campos.get(i)));
        }
        return linea.append(FIN_DE_LINEA).toString();
    }

    public static String fila(String... campos) {
        return fila(List.of(campos));
    }

    static String escapar(String campo) {
        String valor = campo == null ? "" : campo;
        boolean requiereComillas = valor.indexOf(',') >= 0 || valor.indexOf('"') >= 0
                || valor.indexOf('\n') >= 0 || valor.indexOf('\r') >= 0
                || (!valor.isEmpty() && (Character.isWhitespace(valor.charAt(0))
                        || Character.isWhitespace(valor.charAt(valor.length() - 1))));
        return requiereComillas ? '"' + valor.replace("\"", "\"\"") + '"' : valor;
    }

    /** Lee todas las filas; ignora líneas completamente vacías. */
    public static List<List<String>> leer(Reader entrada) throws IOException {
        Reader lector = entrada.markSupported() ? entrada : new BufferedReader(entrada);
        List<List<String>> filas = new ArrayList<>();
        List<String> fila = new ArrayList<>();
        StringBuilder campo = new StringBuilder();
        boolean enComillas = false;
        boolean filaConContenido = false;
        int c;
        while ((c = lector.read()) != -1) {
            char ch = (char) c;
            if (enComillas) {
                if (ch == '"') {
                    lector.mark(1);
                    int siguiente = lector.read();
                    if (siguiente == '"') {
                        campo.append('"');
                    } else {
                        enComillas = false;
                        if (siguiente != -1) {
                            lector.reset();
                        }
                    }
                } else {
                    campo.append(ch);
                }
                continue;
            }
            switch (ch) {
                case '"' -> {
                    enComillas = true;
                    filaConContenido = true;
                }
                case ',' -> {
                    fila.add(campo.toString());
                    campo.setLength(0);
                    filaConContenido = true;
                }
                case '\r' -> {
                    // Se ignora: el fin de fila lo marca '\n'.
                }
                case '\n' -> {
                    if (filaConContenido || campo.length() > 0) {
                        fila.add(campo.toString());
                        filas.add(fila);
                    }
                    fila = new ArrayList<>();
                    campo.setLength(0);
                    filaConContenido = false;
                }
                default -> {
                    campo.append(ch);
                    filaConContenido = true;
                }
            }
        }
        if (enComillas) {
            throw new IOException("CSV inválido: comillas sin cerrar al final del archivo");
        }
        if (filaConContenido || campo.length() > 0) {
            fila.add(campo.toString());
            filas.add(fila);
        }
        return filas;
    }
}
