package pokemontcg.modelo.combate;

import java.util.ArrayList;
import java.util.List;

import pokemontcg.modelo.cartas.Carta;
import pokemontcg.modelo.excepciones.AccionNoPermitidaException;

public class Mano {
    private List<Carta> cartas;

    public Mano() {
        this.cartas = new ArrayList<>();
    }

    public void agregarCarta(Carta carta)
            throws AccionNoPermitidaException {

        if (carta == null) {
            throw new AccionNoPermitidaException(
                    "No se puede agregar una carta nula a la mano.");
        }

        this.cartas.add(carta);
    }

    public Carta removerCarta(int indice) throws AccionNoPermitidaException {
        if (indice < 0 || indice >= cartas.size()) {
            throw new AccionNoPermitidaException(
                    "No se puede retirar la carta: la posición seleccionada no es válida.");
        }

        return cartas.remove(indice);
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