package pokemontcg.modelo.cartas;

public class PokemonBasico extends Pokemon {

    public PokemonBasico(String nombre, String tipo, int puntosSalud,
                         int costoRetirada, boolean esEx) {
        this(nombre, tipo, puntosSalud, costoRetirada, "", esEx);
    }

    public PokemonBasico(String nombre, String tipo, int puntosSalud,
                         int costoRetirada, String debilidad, boolean esEx) {
        super(nombre, tipo, puntosSalud, costoRetirada, debilidad, esEx);
    }

    @Override
    public String getEtapa() {
        return BASICO;
    }

    @Override
    public boolean esBasico() {
        return true;
    }

    @Override
    public boolean puedeEvolucionarDe(Pokemon anterior) {
        return false;
    }
}