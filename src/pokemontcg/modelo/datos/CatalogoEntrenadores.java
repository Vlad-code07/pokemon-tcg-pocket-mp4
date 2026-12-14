package pokemontcg.modelo.datos;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import pokemontcg.modelo.cartas.Entrenador;
import pokemontcg.modelo.cartas.Objeto;
import pokemontcg.modelo.cartas.Soporte;

public class CatalogoEntrenadores {

    private static Map<String, Entrenador> inicializarMapa() {

        Map<String, Entrenador> mapa = new LinkedHashMap<>();

        // Cartas de objeto
        mapa.put("Poción", new Objeto("Poción"));
        mapa.put("Poké Ball", new Objeto("Poké Ball"));
        mapa.put("Turbo Velocidad", new Objeto("Turbo Velocidad"));

        // Cartas de soporte
        mapa.put("Investigación del Profesor", new Soporte("Investigación del Profesor"));
        mapa.put("Misty", new Soporte("Misty"));

        return mapa;
    }

    public static HashMap<String, Entrenador> obtenerMapaEntrenadores() {
        return new HashMap<>(inicializarMapa());
    }

    public static Entrenador obtenerEntrenadorPorNombre(String nombre) {
        return inicializarMapa().get(nombre);
    }

    public static List<Entrenador> obtenerEntrenadores() {
        return new ArrayList<>(inicializarMapa().values());
    }
}
