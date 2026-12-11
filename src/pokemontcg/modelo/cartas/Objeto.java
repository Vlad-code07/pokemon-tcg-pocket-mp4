package pokemontcg.modelo.cartas;

import java.util.Iterator;

import pokemontcg.modelo.combate.Jugador;
import pokemontcg.modelo.excepciones.AccionNoPermitidaException;

public class Objeto extends Entrenador {

    private Pokemon pokemonAfectado;
    private boolean turboActivo;

    public Objeto(String nombre) {
        super(nombre, "Objeto");
        this.pokemonAfectado = null;
        this.turboActivo = false;
    }

    @Override
    public void activarEfecto(Jugador jugador, Pokemon objetivo)
            throws AccionNoPermitidaException {

        if (jugador == null) {
            throw new AccionNoPermitidaException(
                    "No se puede activar el efecto del objeto porque el jugador no existe.");
        }

        switch (getNombre()) {

            case "Poción":
                Pokemon pokemonActivo = jugador.getPokemonActivo();

                if (pokemonActivo != null) {
                    pokemonActivo.curar(20);
                }
                break;

            case "Poké Ball":
                Iterator<Carta> iterador = jugador.getMazo().getCartas().iterator();

                while (iterador.hasNext()) {
                    Carta carta = iterador.next();

                    if (carta instanceof Pokemon && ((Pokemon) carta).esBasico()) {
                        iterador.remove();
                        jugador.getMano().agregarCarta(carta);
                        return;
                    }
                }
                break;

            case "Turbo Velocidad":
                Pokemon activoTurbo = jugador.getPokemonActivo();
                if (activoTurbo != null) {
                    this.pokemonAfectado = activoTurbo;
                    this.turboActivo = true;
                }
                break;

            default:
                break;
        }
    }

    public boolean isTurboActivo() {
        return turboActivo;
    }

    public Pokemon getPokemonAfectado() {
        return pokemonAfectado;
    }
}