package pokemontcg.modelo.reglas;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import pokemontcg.modelo.cartas.Carta;
import pokemontcg.modelo.cartas.Pokemon;
import pokemontcg.modelo.combate.Jugador;
import pokemontcg.modelo.combate.Mazo;

import pokemontcg.modelo.excepciones.MazoInvalidoException;
import pokemontcg.modelo.excepciones.AccionNoPermitidaException;

public class ValidacionMazo {

    public static boolean validarMazo(Mazo mazo)
            throws MazoInvalidoException {

        if (mazo == null) {
            throw new MazoInvalidoException(
                    "El mazo no existe.");
        }

        List<Carta> listaCartas = mazo.getCartas();

        if (listaCartas.size() != 20) {
            throw new MazoInvalidoException(
                    "El mazo debe contener exactamente 20 cartas.");
        }

        int contieneBasico = 0;
        Map<String, Integer> conteoCopias = new HashMap<>();

        for (Carta cartaActual : listaCartas) {
            if (cartaActual == null) {
                throw new MazoInvalidoException(
                        "El mazo contiene una carta inválida.");
            }

            if (cartaActual instanceof Pokemon) {
                Pokemon p = (Pokemon) cartaActual;

                if (p.esBasico()) {
                    contieneBasico++;
                }
            }

            String nombreActual = cartaActual.getNombre();
            int copias = conteoCopias.getOrDefault(nombreActual, 0) + 1;

            if (copias > 2) {
                throw new MazoInvalidoException(
                        "El mazo tiene más de dos copias de una misma carta.");
            }

            conteoCopias.put(nombreActual, copias);
        }

        if (contieneBasico < 6) {
            throw new MazoInvalidoException(
                    "El mazo debe contener al menos 6 Pokémon básicos.");
        }

        return true;

    }

    public static void repartirManoInicial(Jugador jugador)
            throws AccionNoPermitidaException {

        if (jugador == null || jugador.getMazo() == null
                || jugador.getMano() == null) {

            throw new AccionNoPermitidaException(
                    "No se puede repartir la mano inicial porque faltan datos del jugador.");
        }

        boolean tieneBasicoValido = false;

        while (!tieneBasicoValido) {

            // Devolver las cartas de la mano al mazo
            while (!jugador.getMano().getCartas().isEmpty()) {
                Carta cartaDevuelta = jugador.getMano().getCartas().remove(0);

                jugador.getMazo().agregarCarta(cartaDevuelta);
            }

            // Comprobar que el mazo tenga suficientes cartas
            if (jugador.getMazo().getCartas().size() < 5) {
                throw new AccionNoPermitidaException(
                        "No hay suficientes cartas para repartir la mano inicial.");
            }

            // Mezclar y robar cinco cartas
            jugador.getMazo().barajar();

            for (int i = 0; i < 5; i++) {
                jugador.getMano().agregarCarta(
                        jugador.getMazo().robarCarta());
            }

            // Comprobar que exista al menos un Pokémon básico
            for (Carta carta : jugador.getMano().getCartas()) {

                if (carta instanceof Pokemon) {
                    Pokemon pokemon = (Pokemon) carta;

                    if (pokemon.esBasico()) {
                        tieneBasicoValido = true;
                        break;
                    }
                }
            }
        }
    }

}