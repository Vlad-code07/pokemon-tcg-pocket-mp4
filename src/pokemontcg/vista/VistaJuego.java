package pokemontcg.vista;

import java.io.File;
import java.util.List;
import pokemontcg.modelo.cartas.Ataque;
import pokemontcg.modelo.cartas.Carta;
import pokemontcg.modelo.cartas.Pokemon;
import pokemontcg.modelo.cartas.PokemonEvolucion;
import pokemontcg.modelo.combate.Jugador;

public interface VistaJuego {
    void mostrarEstadoCampo(Jugador jugadorActual, Jugador rival, int numeroTurno);
    void mostrarMensaje(String mensaje);
    void mostrarError(String mensaje);
    Pokemon pedirPokemonActivoInicial(Jugador jugador, List<Pokemon> disponibles);
    int pedirAccion(Jugador jugadorActual);
    int pedirIndiceCartaMano(Jugador jugadorActual, List<Carta> cartas);
    Pokemon pedirObjetivoEnergia(Jugador jugadorActual, List<Pokemon> disponibles);
    Ataque pedirAtaque(Pokemon atacante, List<Ataque> ataques);
    PokemonEvolucion pedirCartaEvolucion(List<PokemonEvolucion> evoluciones);
    Pokemon pedirPokemonAEvolucionar(Jugador jugadorActual, List<Pokemon> objetivos);
    int pedirIndiceBancoRetirada(List<Pokemon> banco);
    Pokemon pedirObjetivoEntrenador(String titulo, List<Pokemon> objetivos);
    void notificarCambioTurno(Jugador siguienteJugador);
    boolean anunciarGanador(Jugador ganador, String condicionVictoria);

    // Menú de archivos: 1 guardar partida, 2 cargar partida, 3 guardar mazo,
    // 4 cargar mazo, 0 volver. Por defecto no ofrece nada (la GUI usa sus botones).
    default int pedirOpcionArchivos() {
        return 0;
    }

    // Deja elegir un archivo de la lista; devuelve null si se cancela.
    default File elegirArchivo(String titulo, List<File> archivos) {
        return null;
    }
}
