package pokemontcg.modelo.cartas;

import pokemontcg.modelo.combate.Jugador;

public interface Activable {

    void activarEfecto(Jugador jugador, Pokemon objetivo);
}
