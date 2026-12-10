package pokemontcg.modelo.combate;

import java.util.ArrayList;
import java.util.List;

import pokemontcg.modelo.cartas.Carta;

public class Mano {
    private List<Carta> cartas;

    public Mano() {
        this.cartas = new ArrayList<>();
    }

    public void agregarCarta(Carta carta) {
        if (carta != null) {
            this.cartas.add(carta);
        }
    }

    public Carta removerCarta(int indice) {
        if (indice >= 0 && indice < cartas.size()) {
            return cartas.remove(indice);
        }
        return null;
    }

    public String obtenerResumenMano() {
        StringBuilder sb = new StringBuilder();
        sb.append("Tu mano (").append(cartas.size()).append(" cartas):\n");
        for (int i = 0; i < cartas.size(); i++) {
            sb.append(i + 1).append(". ").append(cartas.get(i).getNombre()).append("\n");
        }
        return sb.toString();
    }

    public List<Carta> getCartas() {
        return cartas;
    }

    public int getCantidadCartas() {
        return cartas.size();
    }
}