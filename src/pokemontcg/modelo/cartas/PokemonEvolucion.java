package pokemontcg.modelo.cartas;

public abstract class PokemonEvolucion extends Pokemon {

    private String nombrePreEvolucion;

    public PokemonEvolucion(String nombre, String tipo, int puntosSalud,
                            int costoRetirada, String debilidad,
                            boolean esEx, String nombrePreEvolucion) {
        super(nombre, tipo, puntosSalud, costoRetirada, debilidad, esEx);
        this.nombrePreEvolucion = nombrePreEvolucion;
    }

    public String getNombrePreEvolucion() {
        return nombrePreEvolucion;
    }
}