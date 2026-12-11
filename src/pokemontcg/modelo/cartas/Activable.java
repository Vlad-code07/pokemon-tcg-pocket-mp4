package pokemontcg.modelo.cartas;

import pokemontcg.modelo.combate.Jugador;
import pokemontcg.modelo.excepciones.AccionNoPermitidaException;

public interface Activable {
    void activarEfecto(Jugador jugador, Pokemon objetivo)
            throws AccionNoPermitidaException;
}
