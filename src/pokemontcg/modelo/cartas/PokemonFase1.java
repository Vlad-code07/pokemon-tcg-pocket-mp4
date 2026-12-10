package pokemontcg.modelo.cartas;

public class PokemonFase1 extends PokemonEvolucion {

    public PokemonFase1(String nombre, String tipo, int puntosSalud,
                        int costoRetirada, String debilidad,
                        boolean esEx, String nombrePreEvolucion) {
        super(nombre, tipo, puntosSalud, costoRetirada, debilidad, esEx, nombrePreEvolucion);
    }

    @Override
    public String getEtapa() {
        return FASE1;
    }

    @Override
    public boolean puedeEvolucionarDe(Pokemon anterior) {
        return anterior instanceof PokemonBasico
                && getNombrePreEvolucion().equals(anterior.getNombre());
    }
}
