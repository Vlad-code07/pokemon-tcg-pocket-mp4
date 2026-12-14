package pokemontcg.modelo.datos;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import pokemontcg.modelo.cartas.Ataque;
import pokemontcg.modelo.cartas.PokemonEvolucion;
import pokemontcg.modelo.cartas.PokemonFase1;
import pokemontcg.modelo.cartas.PokemonFase2;

public class CatalogoEvolucion {

    private static Map<String, PokemonEvolucion> inicializarMapa() {
        Map<String, PokemonEvolucion> mapa = new LinkedHashMap<>();

        // 1. Raichu (evolución de Pikachu)
        PokemonEvolucion raichu = new PokemonFase1("Raichu", "Eléctrico", 100, 1, "", false, "Pikachu");
        raichu.agregarAtaque(
                new Ataque("Trueno", "Eléctrico", 2, 60));
        mapa.put("Raichu", raichu);

        // 2. Charmeleon (evolución de Charmander)
        PokemonEvolucion charmeleon = new PokemonFase1("Charmeleon", "Fuego", 90, 2, "Agua", false, "Charmander");
        charmeleon.agregarAtaque(
                new Ataque("Garra Ígnea", "Fuego", 2, 50));
        mapa.put("Charmeleon", charmeleon);

        // 3. Charizard (evolución de Charmeleon)
        PokemonEvolucion charizard = new PokemonFase2("Charizard", "Fuego", 150, 2, "Agua", false, "Charmeleon");
        charizard.agregarAtaque(
                new Ataque("Giro Fuego", "Fuego", 4, 120));
        mapa.put("Charizard", charizard);

        // 4. Wartortle (evolución de Squirtle)
        PokemonEvolucion wartortle = new PokemonFase1("Wartortle", "Agua", 80, 1, "Eléctrico", false, "Squirtle");
        wartortle.agregarAtaque(
                new Ataque("Salpicadura", "Agua", 2, 40));
        mapa.put("Wartortle", wartortle);

        // 5. Blastoise (evolución de Wartortle)
        PokemonEvolucion blastoise = new PokemonFase2("Blastoise", "Agua", 150, 3, "Eléctrico", false, "Wartortle");
        blastoise.agregarAtaque(
                new Ataque("Hidrobomba", "Agua", 3, 100));
        mapa.put("Blastoise", blastoise);

        // 6. Wigglytuff (evolución de Jigglypuff)
        PokemonEvolucion wigglytuff = new PokemonFase1("Wigglytuff", "Incoloro", 110, 2, "Psiquico", false, "Jigglypuff");
        wigglytuff.agregarAtaque(
                new Ataque("Bofetón", "Incoloro", 2, 50));
        mapa.put("Wigglytuff", wigglytuff);

        // 7. Gyarados (evolución de Magikarp)
        PokemonEvolucion gyarados = new PokemonFase1("Gyarados", "Agua", 150, 4, "Eléctrico", false, "Magikarp");
        gyarados.agregarAtaque(
                new Ataque("Hiperrayo", "Agua", 4, 100));
        mapa.put("Gyarados", gyarados);

        return mapa;
    }

        public static HashMap<String, PokemonEvolucion> obtenerMapaEvoluciones() {
                return new HashMap<>(inicializarMapa());
        }

        public static PokemonEvolucion obtenerEvolucionPorNombre(String nombre) {
                return inicializarMapa().get(nombre);
        }

        public static List<PokemonEvolucion> obtenerEvoluciones() {
                return new ArrayList<>(inicializarMapa().values());
        }
}