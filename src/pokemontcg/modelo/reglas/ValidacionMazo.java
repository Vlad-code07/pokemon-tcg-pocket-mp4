package pokemontcg.modelo.reglas;

import pokemontcg.modelo.cartas.Carta;
import pokemontcg.modelo.cartas.Pokemon;
import pokemontcg.modelo.combate.Jugador;
import pokemontcg.modelo.combate.Mazo;
import java.util.List;

import pokemontcg.modelo.excepciones.MazoInvalidoException;
import pokemontcg.modelo.excepciones.AccionNoPermitidaException;

public class ValidacionMazo {

    public static boolean validarMazo(Mazo mazo)
            throws MazoInvalidoException {

        if (mazo == null) {
            throw new MazoInvalidoException(
                    "El mazo no existe.");
        }

        if (mazo.getCartas().size() != 20) {
            throw new MazoInvalidoException(
                    "El mazo debe contener exactamente 20 cartas.");
        }

        int contieneBasico = 0;
        List<Carta> listaCartas = mazo.getCartas();

        for (int i = 0; i < listaCartas.size(); i++) {

            Carta cartaActual = listaCartas.get(i);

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
            int repeticiones = 0;

            for (int j = 0; j < listaCartas.size(); j++) {

                if (listaCartas.get(j) != null
                        && listaCartas.get(j).getNombre()
                                .equals(nombreActual)) {
                    repeticiones++;
                }
            }

            if (repeticiones > 2) {
                throw new MazoInvalidoException(
                        "El mazo tiene más de dos copias de una misma carta.");
            }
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