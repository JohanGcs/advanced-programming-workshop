package taller2pavanzada.persistencia;

import java.io.IOException;
import java.time.Clock;
import java.util.Optional;

import taller2pavanzada.dominio.Banco;

/** Guarda y recupera el estado completo de la aplicación. */
public interface RepositorioDatos {

    /** Devuelve vacío si todavía no hay datos guardados. */
    Optional<Banco> cargar(Clock reloj) throws IOException;

    void guardar(Banco banco) throws IOException;

    /** Descripción legible de dónde se guardan los datos. */
    String ubicacion();
}
