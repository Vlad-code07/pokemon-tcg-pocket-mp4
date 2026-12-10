package pokemontcg.modelo.cartas;

public class PokemonFase2 extends PokemonEvolucion {

    public PokemonFase2(String nombre, String tipo, int puntosSalud,
                        int costoRetirada, String debilidad,
                        boolean esEx, String nombrePreEvolucion) {
        super(nombre, tipo, puntosSalud, costoRetirada, debilidad, esEx, nombrePreEvolucion);
    }

    @Override
    public String getEtapa() {
        return FASE2;
    }

    @Override
    public boolean puedeEvolucionarDe(Pokemon anterior) {
        return anterior instanceof PokemonFase1
                && getNombrePreEvolucion().equals(anterior.getNombre());
    }
}