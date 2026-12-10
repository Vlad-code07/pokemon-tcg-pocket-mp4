package pokemontcg.modelo.reglas;

import pokemontcg.modelo.cartas.Carta;
import pokemontcg.modelo.cartas.Pokemon;
import pokemontcg.modelo.combate.Jugador;
import pokemontcg.modelo.combate.Mazo;
import java.util.List;

public class ValidacionMazo {

    public static boolean validarMazo(Mazo mazo) {
        if (mazo.getCartas().size() != 20) {
            return false;
        }

        int contieneBasico = 0;
        List<Carta> listaCartas = mazo.getCartas();

        for (int i = 0; i < listaCartas.size(); i++) {
            Carta cartaActual = listaCartas.get(i);

            if (cartaActual instanceof Pokemon) {
                Pokemon p = (Pokemon) cartaActual;
                if (p.esBasico()) {
                    contieneBasico++;
                }
            }

            String nombreActual = cartaActual.getNombre();
            int repeticiones = 0;

            for (int j = 0; j < listaCartas.size(); j++) {
                if (listaCartas.get(j).getNombre().equals(nombreActual)) {
                    repeticiones++;
                }
            }

            if (repeticiones > 2) {
                return false;
            }
        }

        return contieneBasico >= 6;
    }

    public static void repartirManoInicial(Jugador jugador) {
        if (jugador == null || jugador.getMazo() == null) {
            return;
        }

        boolean tieneBasicoValido = false;

        while (!tieneBasicoValido) {
            // 1. Devolver mano al mazo si no hay un básico seleccionable
            while (!jugador.getMano().getCartas().isEmpty()) {
                Carta cartaDevuelta = jugador.getMano().getCartas().remove(0);
                jugador.getMazo().agregarCarta(cartaDevuelta);
            }

            // 2. Mezclar y robar 5 cartas
            jugador.getMazo().barajar();
            for (int i = 0; i < 5; i++) {
                if (!jugador.getMazo().estaVacio()) {
                    jugador.getMano().agregarCarta(jugador.getMazo().robarCarta());
                }
            }

            // 3. Garantizar al menos 1 Pokémon básico
            for (Carta carta : jugador.getMano().getCartas()) {
                if (carta instanceof Pokemon) {
                    Pokemon p = (Pokemon) carta;
                    if (p.esBasico()) {
                        tieneBasicoValido = true;
                        break;
                    }
                }
            }
        }
    }
}