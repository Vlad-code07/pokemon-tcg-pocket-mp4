package pokemontcg.modelo.combate;

import java.util.HashSet;
import java.util.Set;

import pokemontcg.modelo.cartas.Carta;
import pokemontcg.modelo.cartas.Objeto;
import pokemontcg.modelo.cartas.Pokemon;
import pokemontcg.modelo.excepciones.AccionNoPermitidaException;

public class Jugador {
    public static final String RESTRICCION_SOPORTE = "SOPORTE_USADO";
    public static final String RESTRICCION_ENERGIA = "ENERGIA_ADJUNTADA";

    private String nombre;
    private Mano mano;
    private Mazo mazo;
    private Banco banco;
    private Pokemon pokemonActivo;
    private int zonaEnergia;
    private int puntosPremio;

    // Control de restricciones únicas por turno mediante set (HashSet)
    private Set<String> restriccionesTurno;
    private Objeto turboVelocidadUsada;

    public Jugador(String nombre) {
        this(nombre, new Mazo());
    }

    public Jugador(String nombre, Mazo mazo) {
        this.nombre = nombre;
        this.mano = new Mano();
        this.mazo = mazo;
        this.banco = new Banco();
        this.pokemonActivo = null;
        this.zonaEnergia = 0;
        this.puntosPremio = 0;
        this.restriccionesTurno = new HashSet<>();
        this.turboVelocidadUsada = null;
    }

    public void iniciarNuevoTurno() {
        this.restriccionesTurno.clear();
        this.turboVelocidadUsada = null;
        agregarEnergiaZona();
    }

    public boolean registrarRestriccionTurno(String restriccion) {
        return this.restriccionesTurno.add(restriccion);
    }

    public boolean tieneRestriccionTurno(String restriccion) {
        return this.restriccionesTurno.contains(restriccion);
    }

    public boolean isSoporteUsadoEsteTurno() {
        return tieneRestriccionTurno(RESTRICCION_SOPORTE);
    }

    public void setSoporteUsadoEsteTurno(boolean soporteUsadoEsteTurno) {
        if (soporteUsadoEsteTurno) {
            registrarRestriccionTurno(RESTRICCION_SOPORTE);
        } else {
            this.restriccionesTurno.remove(RESTRICCION_SOPORTE);
        }
    }

    public boolean isEnergiaAdjuntadaEsteTurno() {
        return tieneRestriccionTurno(RESTRICCION_ENERGIA);
    }

    public void setEnergiaAdjuntadaEsteTurno(boolean energiaAdjuntadaEsteTurno) {
        if (energiaAdjuntadaEsteTurno) {
            registrarRestriccionTurno(RESTRICCION_ENERGIA);
        } else {
            this.restriccionesTurno.remove(RESTRICCION_ENERGIA);
        }
    }

    public Objeto getTurboVelocidadUsada() {
        return turboVelocidadUsada;
    }

    public void setTurboVelocidadUsada(Objeto turboVelocidadUsada) {
        this.turboVelocidadUsada = turboVelocidadUsada;
    }

    public Carta robarCarta() throws AccionNoPermitidaException {

        if (mazo == null) {
            throw new AccionNoPermitidaException(
                    "El jugador no tiene un mazo disponible.");
        }

        Carta cartaRobada = mazo.robarCarta();
        mano.agregarCarta(cartaRobada);

        return cartaRobada;
    }

    public String getNombre() {
        return nombre;
    }

    public Mano getMano() {
        return mano;
    }

    public Mazo getMazo() {
        return mazo;
    }

    public Banco getBanco() {
        return banco;
    }

    public Pokemon getPokemonActivo() {
        return pokemonActivo;
    }

    public void setPokemonActivo(Pokemon pokemonActivo) {
        this.pokemonActivo = pokemonActivo;
    }

    public int getZonaEnergia() {
        return zonaEnergia;
    }

    public void agregarEnergiaZona() {
        this.zonaEnergia++;
    }

    public void gastarEnergiaZona() {
        if (this.zonaEnergia > 0) {
            this.zonaEnergia--;
        }
    }

    public int getPuntosPremio() {
        return puntosPremio;
    }

    public void agregarPuntosPremio(int puntos) {
        this.puntosPremio += puntos;
    }

    public boolean ganoJuego() {
        return this.puntosPremio >= 3;
    }
}