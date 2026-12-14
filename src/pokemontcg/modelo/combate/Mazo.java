package pokemontcg.modelo.combate;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Deque;
import java.util.List;

import pokemontcg.modelo.cartas.Carta;
import pokemontcg.modelo.excepciones.AccionNoPermitidaException;

public class Mazo {
    private Deque<Carta> cartas;

    // 1. Constructor vacío (Resuelve: The constructor Mazo() is undefined)
    public Mazo() {
        this.cartas = new ArrayDeque<>();
    }

    // 2. Constructor que recibe una lista inicial
    public Mazo(List<Carta> cartas) {
        this.cartas = new ArrayDeque<>();
        if (cartas != null) {
            for (Carta carta : cartas) {
                if (carta != null) {
                    this.cartas.push(carta);
                }
            }
        }
    }

    public void agregarCarta(Carta carta)
            throws AccionNoPermitidaException {

        if (carta == null) {
            throw new AccionNoPermitidaException(
                    "No se puede agregar una carta nula al mazo.");
        }

        // Apilar en la cima (LIFO)
        this.cartas.push(carta);
    }

    public Carta robarCarta() throws AccionNoPermitidaException {
        if (estaVacio()) {
            throw new AccionNoPermitidaException(
                    "No puedes robar porque el mazo está vacío.");
        }

        // Robar carta desde la de la pila (LIFO)
        return cartas.pop();
    }

    public void barajar() {
        List<Carta> listaTemporal = new ArrayList<>(cartas);
        Collections.shuffle(listaTemporal);
        cartas.clear();
        for (Carta carta : listaTemporal) {
            cartas.push(carta);
        }
    }

    public boolean estaVacio() {
        return cartas.isEmpty();
    }

    public int getCantidadCartas() {
        return cartas.size();
    }

    public List<Carta> getCartas() {
        return new ArrayList<>(cartas);
    }
}