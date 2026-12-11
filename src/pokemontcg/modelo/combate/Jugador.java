package pokemontcg.modelo.combate;

import pokemontcg.modelo.cartas.Carta;
import pokemontcg.modelo.cartas.Objeto;
import pokemontcg.modelo.cartas.Pokemon;
import pokemontcg.modelo.excepciones.AccionNoPermitidaException;

public class Jugador {
    private String nombre;
    private Mano mano;
    private Mazo mazo;
    private Banco banco;
    private Pokemon pokemonActivo;
    private int zonaEnergia;
    private int puntosPremio;

    // Estado de reglas por turno (movido desde la GUI)
    private boolean soporteUsadoEsteTurno;
    private boolean energiaAdjuntadaEsteTurno;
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
        this.soporteUsadoEsteTurno = false;
        this.energiaAdjuntadaEsteTurno = false;
        this.turboVelocidadUsada = null;
    }

    public void iniciarNuevoTurno() {
        this.soporteUsadoEsteTurno = false;
        this.energiaAdjuntadaEsteTurno = false;
        this.turboVelocidadUsada = null;
        agregarEnergiaZona();
    }

    public boolean isSoporteUsadoEsteTurno() {
        return soporteUsadoEsteTurno;
    }

    public void setSoporteUsadoEsteTurno(boolean soporteUsadoEsteTurno) {
        this.soporteUsadoEsteTurno = soporteUsadoEsteTurno;
    }

    public boolean isEnergiaAdjuntadaEsteTurno() {
        return energiaAdjuntadaEsteTurno;
    }

    public void setEnergiaAdjuntadaEsteTurno(boolean energiaAdjuntadaEsteTurno) {
        this.energiaAdjuntadaEsteTurno = energiaAdjuntadaEsteTurno;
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