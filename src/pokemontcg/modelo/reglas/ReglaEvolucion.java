package pokemontcg.modelo.reglas;

import java.util.List;

import pokemontcg.modelo.cartas.Pokemon;
import pokemontcg.modelo.cartas.PokemonEvolucion;
import pokemontcg.modelo.combate.Jugador;
import pokemontcg.modelo.excepciones.AccionNoPermitidaException;
import pokemontcg.modelo.excepciones.CartaNoEncontradaException;

public class ReglaEvolucion {

    public String validarEvolucion(Jugador jugador, Pokemon pokemonObjetivo, PokemonEvolucion carta, int turno) {

        if (turno <= 2) {
            return "No puedes evolucionar en tu primer turno";
        }

        boolean enJuego = pokemonObjetivo == jugador.getPokemonActivo()
                || jugador.getBanco().getPokemones().contains(pokemonObjetivo);

        if (!enJuego) {
            return "El Pokémon objetivo no está en juego";
        }

        if (!carta.getNombrePreEvolucion().equals(pokemonObjetivo.getNombre())) {
            return carta.getNombre() + " no evoluciona de " + pokemonObjetivo.getNombre();
        }

        if (!carta.puedeEvolucionarDe(pokemonObjetivo)) {
            return "No puede evolucionar de " + pokemonObjetivo.getNombre() + " a " + carta.getEtapa();
        }

        if (turno <= pokemonObjetivo.getTurnoEnJuego()) {
            return pokemonObjetivo.getNombre() + " no puede evolucionar en el mismo turno que fue jugado";
        }

        return null;
    }

    public String evolucionarPokemon(
            Jugador jugador,
            Pokemon pokemonObjetivo,
            PokemonEvolucion carta,
            int turno)
            throws AccionNoPermitidaException, CartaNoEncontradaException {

        if (jugador == null || pokemonObjetivo == null || carta == null) {
            throw new AccionNoPermitidaException(
                    "No se puede realizar la evolución porque faltan datos.");
        }

        int indiceMano = jugador.getMano().getCartas().indexOf(carta);

        if (indiceMano == -1) {
            throw new CartaNoEncontradaException(
                    "La carta de evolución no está en tu mano.");
        }

        String error = validarEvolucion(
                jugador, pokemonObjetivo, carta, turno);

        if (error != null) {
            throw new AccionNoPermitidaException(error);
        }

        carta.heredarEstado(pokemonObjetivo);

        if (pokemonObjetivo == jugador.getPokemonActivo()) {
            jugador.setPokemonActivo(carta);
        } else {
            List<Pokemon> banco = jugador.getBanco().getPokemones();
            banco.set(banco.indexOf(pokemonObjetivo), carta);
        }

        jugador.getMano().removerCarta(indiceMano);

        carta.setTurnoEnJuego(turno);

        return null;
    }

}