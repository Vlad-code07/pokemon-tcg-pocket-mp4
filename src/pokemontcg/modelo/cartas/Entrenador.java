package pokemontcg.modelo.cartas;

import pokemontcg.modelo.combate.Jugador;
import pokemontcg.modelo.excepciones.AccionNoPermitidaException;

public abstract class Entrenador extends Carta implements Activable {

    public Entrenador(String nombre, String categoria) {
        super(nombre, categoria);
    }

    @Override
    public abstract void activarEfecto(Jugador jugador, Pokemon objetivo)
            throws AccionNoPermitidaException;
}