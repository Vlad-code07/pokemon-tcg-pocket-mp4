package pokemontcg.modelo.datos;

import java.util.List;

import pokemontcg.modelo.cartas.Ataque;
import pokemontcg.modelo.cartas.Entrenador;
import pokemontcg.modelo.cartas.Objeto;
import pokemontcg.modelo.cartas.Pokemon;
import pokemontcg.modelo.cartas.PokemonBasico;
import pokemontcg.modelo.cartas.PokemonEvolucion;
import pokemontcg.modelo.cartas.PokemonFase1;
import pokemontcg.modelo.cartas.PokemonFase2;
import pokemontcg.modelo.cartas.Soporte;
import pokemontcg.modelo.combate.Mazo;
import pokemontcg.modelo.cartas.Carta;
import pokemontcg.modelo.excepciones.AccionNoPermitidaException;

public class CatalogoMazos {

    // Crear el mazo electrico
    public static Mazo crearMazoElectrico()
            throws AccionNoPermitidaException {

        Mazo mazo = new Mazo();

        agregarPokemon(mazo, "Pikachu");
        agregarPokemon(mazo, "Zapdos ex");
        agregarPokemon(mazo, "Mewtwo ex");
        agregarPokemon(mazo, "Snorlax");
        agregarPokemon(mazo, "Jigglypuff");

        agregarEvolucion(mazo, "Raichu");

        agregarEntrenadores(mazo, 9);

        return mazo;
    }

    // Crear el mazo de fuego
    public static Mazo crearMazoFuego()
            throws AccionNoPermitidaException {

        Mazo mazo = new Mazo();

        agregarPokemon(mazo, "Charmander");
        agregarPokemon(mazo, "Moltres ex");
        agregarPokemon(mazo, "Mewtwo ex");
        agregarPokemon(mazo, "Snorlax");
        agregarPokemon(mazo, "Jigglypuff");

        agregarEvolucion(mazo, "Charmeleon");
        agregarEvolucion(mazo, "Charizard");

        agregarEntrenadores(mazo, 8);

        return mazo;
    }

    // Crear el mazo de agua
    public static Mazo crearMazoAgua()
            throws AccionNoPermitidaException {

        Mazo mazo = new Mazo();

        agregarPokemon(mazo, "Squirtle");
        agregarPokemon(mazo, "Magikarp");
        agregarPokemon(mazo, "Articuno ex");
        agregarPokemon(mazo, "Snorlax");
        agregarPokemon(mazo, "Jigglypuff");

        agregarEvolucion(mazo, "Wartortle");
        agregarEvolucion(mazo, "Blastoise");
        agregarEvolucion(mazo, "Gyarados");

        agregarEntrenadores(mazo, 7);

        return mazo;
    }

    // Crear el mazo mixto
    public static Mazo crearMazoMixto()
            throws AccionNoPermitidaException {

        Mazo mazo = new Mazo();

        agregarPokemon(mazo, "Pikachu");
        agregarPokemon(mazo, "Charmander");
        agregarPokemon(mazo, "Squirtle");
        agregarPokemon(mazo, "Jigglypuff");
        agregarPokemon(mazo, "Magikarp");

        agregarEvolucion(mazo, "Raichu");
        agregarEvolucion(mazo, "Charmeleon");
        agregarEvolucion(mazo, "Wartortle");
        agregarEvolucion(mazo, "Gyarados");

        agregarEntrenadores(mazo, 6);

        return mazo;
    }

    // Agregar dos copias independientes de cada Pokemon seleccionado
    private static void agregarPokemon(Mazo mazo, String nombre)
            throws AccionNoPermitidaException {

        List<Pokemon> pokemonDisponibles = CatalogoPokemon.obtenerPokemon();

        for (Pokemon pokemon : pokemonDisponibles) {

            if (pokemon.getNombre().equals(nombre)) {

                for (int copia = 0; copia < 2; copia++) {

                    Pokemon nuevoPokemon = new PokemonBasico(
                            pokemon.getNombre(),
                            pokemon.getTipo(),
                            pokemon.getPuntosSaludMaximos(),
                            pokemon.getCostoRetirada(),
                            pokemon.getDebilidad(),
                            pokemon.esEx());

                    for (Ataque ataque : pokemon.getAtaques()) {

                        Ataque nuevoAtaque = new Ataque(
                                ataque.getNombre(),
                                ataque.getTipoEnergia(),
                                ataque.getCostoEnergia(),
                                ataque.getDanioBase());

                        nuevoPokemon.agregarAtaque(nuevoAtaque);
                    }

                    agregarCartaAlMazo(mazo, nuevoPokemon);
                }

                break;
            }
        }
    }

    // Agregar cartas de evolución al mazo
    private static void agregarEvolucion(Mazo mazo, String nombre)
            throws AccionNoPermitidaException {

        List<PokemonEvolucion> evoluciones = CatalogoEvolucion.obtenerEvoluciones();

        for (PokemonEvolucion evolucion : evoluciones) {

            if (evolucion.getNombre().equals(nombre)) {

                PokemonEvolucion nuevaEvolucion;

                if (evolucion instanceof PokemonFase2) {
                    nuevaEvolucion = new PokemonFase2(
                            evolucion.getNombre(),
                            evolucion.getTipo(),
                            evolucion.getPuntosSaludMaximos(),
                            evolucion.getCostoRetirada(),
                            evolucion.getDebilidad(),
                            evolucion.esEx(),
                            evolucion.getNombrePreEvolucion());
                } else {
                    nuevaEvolucion = new PokemonFase1(
                            evolucion.getNombre(),
                            evolucion.getTipo(),
                            evolucion.getPuntosSaludMaximos(),
                            evolucion.getCostoRetirada(),
                            evolucion.getDebilidad(),
                            evolucion.esEx(),
                            evolucion.getNombrePreEvolucion());
                }

                for (Ataque ataque : evolucion.getAtaques()) {

                    Ataque nuevoAtaque = new Ataque(
                            ataque.getNombre(),
                            ataque.getTipoEnergia(),
                            ataque.getCostoEnergia(),
                            ataque.getDanioBase());

                    nuevaEvolucion.agregarAtaque(nuevoAtaque);
                }

                agregarCartaAlMazo(mazo, nuevaEvolucion);
                break;
            }
        }
    }

    // Agregar una cantidad específica de entrenadores
    private static void agregarEntrenadores(Mazo mazo, int cantidad)
            throws AccionNoPermitidaException {

        List<Entrenador> entrenadores = CatalogoEntrenadores.obtenerEntrenadores();

        for (int i = 0; i < cantidad; i++) {

            Entrenador entrenador = entrenadores.get(i % entrenadores.size());

            Entrenador nuevaCarta;

            if (entrenador instanceof Objeto) {
                nuevaCarta = new Objeto(entrenador.getNombre());
            } else {
                nuevaCarta = new Soporte(entrenador.getNombre());
            }

            agregarCartaAlMazo(mazo, nuevaCarta);
        }
    }

    // Obtener un mazo según el nombre seleccionado
    public static Mazo obtenerMazo(String nombreMazo)
            throws AccionNoPermitidaException {

        switch (nombreMazo) {

            case "Mazo Electrico":
                return crearMazoElectrico();

            case "Mazo Fuego":
                return crearMazoFuego();

            case "Mazo Agua":
                return crearMazoAgua();

            case "Mazo Mixto":
                return crearMazoMixto();

            default:
                return null;
        }
    }

    private static void agregarCartaAlMazo(Mazo mazo, Carta carta)
            throws AccionNoPermitidaException {

        mazo.agregarCarta(carta);
    }
}