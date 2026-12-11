package pokemontcg.modelo.cartas;

import pokemontcg.modelo.combate.Jugador;
import pokemontcg.modelo.excepciones.AccionNoPermitidaException;

public class Soporte extends Entrenador {

    public Soporte(String nombre) {
        super(nombre, "Soporte");
    }

    @Override
    public void activarEfecto(Jugador jugador, Pokemon objetivo)
            throws AccionNoPermitidaException {

        if (jugador == null) {
            throw new AccionNoPermitidaException(
                    "No se puede activar el efecto del soporte porque el jugador no existe.");
        }

        switch (getNombre()) {

            case "Investigación del Profesor":
                // Descarta todas las cartas de la mano.
                jugador.getMano().getCartas().clear();

                // Roba dos cartas.
                jugador.robarCarta();
                jugador.robarCarta();
                break;

            case "Misty":
                // Si no se especifica un objetivo, utiliza el Pokémon activo.
                if (objetivo == null) {
                    objetivo = jugador.getPokemonActivo();
                }

                if (objetivo != null
                        && objetivo.getTipo().equalsIgnoreCase("Agua")) {

                    // Adjunta hasta tres energías de Agua.
                    for (int i = 0; i < 3; i++) {
                        objetivo.adjuntarEnergia("Agua");
                    }
                }
                break;

            default:
                break;
        }
    }
}