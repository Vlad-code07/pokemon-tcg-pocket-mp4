package pokemontcg.modelo.persistencia;

import pokemontcg.modelo.cartas.Carta;
import pokemontcg.modelo.cartas.Entrenador;
import pokemontcg.modelo.cartas.Objeto;
import pokemontcg.modelo.cartas.Pokemon;
import pokemontcg.modelo.cartas.PokemonBasico;
import pokemontcg.modelo.cartas.PokemonEvolucion;
import pokemontcg.modelo.cartas.Soporte;
import pokemontcg.modelo.datos.CatalogoEntrenadores;
import pokemontcg.modelo.datos.CatalogoEvolucion;
import pokemontcg.modelo.datos.CatalogoPokemon;
import pokemontcg.modelo.excepciones.PersistenciaException;

/**
 * Reconstruye cartas nuevas a partir de su nombre usando los catálogos.
 * Los catálogos crean objetos nuevos en cada llamada, así que dos copias de
 * la misma carta nunca comparten estado.
 */
class FabricaCartas {

    static final String TIPO_POKEMON = "POKEMON";
    static final String TIPO_EVOLUCION = "EVOLUCION";
    static final String TIPO_ENTRENADOR = "ENTRENADOR";

    private FabricaCartas() {
    }

    static String tipoDe(Carta carta) throws PersistenciaException {
        if (carta instanceof PokemonBasico) {
            return TIPO_POKEMON;
        }
        if (carta instanceof PokemonEvolucion) {
            return TIPO_EVOLUCION;
        }
        if (carta instanceof Entrenador) {
            return TIPO_ENTRENADOR;
        }
        throw new PersistenciaException(
                "Tipo de carta no soportado: "
                        + (carta == null ? "null" : carta.getNombre()));
    }

    static Pokemon crearPokemon(String nombre) throws PersistenciaException {

        for (Pokemon pokemon : CatalogoPokemon.obtenerPokemon()) {
            if (pokemon.getNombre().equals(nombre)) {
                return pokemon;
            }
        }

        for (PokemonEvolucion evolucion : CatalogoEvolucion.obtenerEvoluciones()) {
            if (evolucion.getNombre().equals(nombre)) {
                return evolucion;
            }
        }

        throw new PersistenciaException(
                "El Pokémon \"" + nombre + "\" no existe en el catálogo.");
    }

    static Entrenador crearEntrenador(String nombre)
            throws PersistenciaException {

        for (Entrenador entrenador : CatalogoEntrenadores.obtenerEntrenadores()) {
            if (entrenador.getNombre().equals(nombre)) {
                return (entrenador instanceof Objeto)
                        ? new Objeto(nombre)
                        : new Soporte(nombre);
            }
        }

        throw new PersistenciaException(
                "La carta de entrenador \"" + nombre
                        + "\" no existe en el catálogo.");
    }

    /** Crea una carta del tipo indicado (POKEMON, EVOLUCION o ENTRENADOR). */
    static Carta crearCarta(String tipo, String nombre)
            throws PersistenciaException {

        switch (tipo) {
            case TIPO_POKEMON:
                Pokemon basico = crearPokemon(nombre);
                if (!basico.esBasico()) {
                    throw new PersistenciaException(
                            "\"" + nombre + "\" no es un Pokémon básico.");
                }
                return basico;

            case TIPO_EVOLUCION:
                Pokemon evolucion = crearPokemon(nombre);
                if (!(evolucion instanceof PokemonEvolucion)) {
                    throw new PersistenciaException(
                            "\"" + nombre + "\" no es una evolución.");
                }
                return evolucion;

            case TIPO_ENTRENADOR:
                return crearEntrenador(nombre);

            default:
                throw new PersistenciaException(
                        "Tipo de carta desconocido: " + tipo);
        }
    }

    /** Crea una carta buscando su tipo por el nombre. */
    static Carta crearCarta(String nombre) throws PersistenciaException {
        try {
            return crearPokemon(nombre);
        } catch (PersistenciaException noEsPokemon) {
            return crearEntrenador(nombre);
        }
    }
}
