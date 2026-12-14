package pokemontcg.modelo.persistencia;

import pokemontcg.modelo.combate.Jugador;

/**
 * Datos de una partida cargada desde archivo: los dos jugadores
 * (con todo su estado) y el número de turno.
 */
public class EstadoPartida {

    private final Jugador jugadorActual;
    private final Jugador rival;
    private final int numeroTurno;

    public EstadoPartida(Jugador jugadorActual, Jugador rival, int numeroTurno) {
        this.jugadorActual = jugadorActual;
        this.rival = rival;
        this.numeroTurno = numeroTurno;
    }

    public Jugador getJugadorActual() {
        return jugadorActual;
    }

    public Jugador getRival() {
        return rival;
    }

    public int getNumeroTurno() {
        return numeroTurno;
    }
}
