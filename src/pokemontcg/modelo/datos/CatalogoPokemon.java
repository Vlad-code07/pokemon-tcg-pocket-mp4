package pokemontcg.modelo.datos;

import java.util.ArrayList;
import java.util.List;

import pokemontcg.modelo.cartas.Ataque;
import pokemontcg.modelo.cartas.Pokemon;
import pokemontcg.modelo.cartas.PokemonBasico;

public class CatalogoPokemon {

    public static List<Pokemon> obtenerPokemon() {

        List<Pokemon> pokemon = new ArrayList<>();

        // 1. Pikachu
        Pokemon pikachu = new PokemonBasico(
                "Pikachu", "Eléctrico", 60, 1, false);
        pikachu.agregarAtaque(
                new Ataque("Mordisco", "Eléctrico", 1, 20));
        pokemon.add(pikachu);

        // 2. Charmander
        Pokemon charmander = new PokemonBasico(
                "Charmander", "Fuego", 60, 1, false);
        charmander.agregarAtaque(
                new Ataque("Ascuas", "Fuego", 1, 30));
        pokemon.add(charmander);

        // 3. Squirtle
        Pokemon squirtle = new PokemonBasico(
                "Squirtle", "Agua", 60, 1, false);
        squirtle.agregarAtaque(
                new Ataque("Placaje", "Agua", 1, 20));
        pokemon.add(squirtle);

        // 4. Jigglypuff
        Pokemon jigglypuff = new PokemonBasico(
                "Jigglypuff", "Incoloro", 70, 1, false);
        jigglypuff.agregarAtaque(
                new Ataque("Golpe", "Incoloro", 1, 20));
        pokemon.add(jigglypuff);

        // 5. Magikarp
        Pokemon magikarp = new PokemonBasico(
                "Magikarp", "Agua", 30, 1, false);
        magikarp.agregarAtaque(
                new Ataque("Chapoteo", "Agua", 1, 10));
        pokemon.add(magikarp);

        // 6. Snorlax
        Pokemon snorlax = new PokemonBasico(
                "Snorlax", "Incoloro", 150, 4, false);
        snorlax.agregarAtaque(
                new Ataque("Golpe Cuerpo", "Incoloro", 3, 100));
        pokemon.add(snorlax);

        // 7. Mewtwo ex
        Pokemon mewtwo = new PokemonBasico(
                "Mewtwo ex", "Psíquico", 150, 2, true);
        mewtwo.agregarAtaque(
                new Ataque("Ataque Psíquico", "Psíquico", 2, 50));
        mewtwo.agregarAtaque(
                new Ataque("Psicorrayo", "Psíquico", 3, 150));
        pokemon.add(mewtwo);

        // 8. Zapdos ex
        Pokemon zapdos = new PokemonBasico(
                "Zapdos ex", "Eléctrico", 130, 1, true);
        zapdos.agregarAtaque(
                new Ataque("Picotazo", "Incoloro", 1, 30));
        zapdos.agregarAtaque(
                new Ataque("Tormenta Eléctrica", "Eléctrico", 3, 100));
        pokemon.add(zapdos);

        // 9. Moltres ex
        Pokemon moltres = new PokemonBasico(
                "Moltres ex", "Fuego", 130, 2, true);
        moltres.agregarAtaque(
                new Ataque("Aleteo", "Incoloro", 1, 30));
        moltres.agregarAtaque(
                new Ataque("Danza Infernal", "Fuego", 3, 70));
        pokemon.add(moltres);

        // 10. Articuno ex
        Pokemon articuno = new PokemonBasico(
                "Articuno ex", "Agua", 130, 2, true);
        articuno.agregarAtaque(
                new Ataque("Viento Helado", "Incoloro", 1, 30));
        articuno.agregarAtaque(
                new Ataque("Ventisca", "Agua", 3, 100));
        pokemon.add(articuno);

        return pokemon;
    }
}