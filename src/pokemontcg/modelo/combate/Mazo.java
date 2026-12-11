package pokemontcg.modelo.combate;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import pokemontcg.modelo.cartas.Carta;
import pokemontcg.modelo.excepciones.AccionNoPermitidaException;

public class Mazo {
    private List<Carta> cartas;

    // 1. Constructor vacío (Resuelve: The constructor Mazo() is undefined)
    public Mazo() {
        this.cartas = new ArrayList<>();
    }

    // 2. Constructor que recibe una lista inicial
    public Mazo(List<Carta> cartas) {
        this.cartas = (cartas != null) ? cartas : new ArrayList<>();
    }

    public void agregarCarta(Carta carta)
            throws AccionNoPermitidaException {

        if (carta == null) {
            throw new AccionNoPermitidaException(
                    "No se puede agregar una carta nula al mazo.");
        }

        this.cartas.add(carta);
    }

    public Carta robarCarta() throws AccionNoPermitidaException {
        if (estaVacio()) {
            throw new AccionNoPermitidaException(
                    "No puedes robar porque el mazo está vacío.");
        }

        return cartas.remove(0);
    }

    public void barajar() {
        Collections.shuffle(cartas);
    }

    public boolean estaVacio() {
        return cartas.isEmpty();
    }

    public List<Carta> getCartas() {
        return cartas;
    }
}