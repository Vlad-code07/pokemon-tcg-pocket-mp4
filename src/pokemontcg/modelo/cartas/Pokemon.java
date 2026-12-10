package pokemontcg.modelo.cartas;

import java.util.ArrayList;
import java.util.List;

public abstract class Pokemon extends Carta {

    public static final String BASICO = "Básico";
    public static final String FASE1 = "Fase1";
    public static final String FASE2 = "Fase2";

    private String tipo;
    private int puntosSalud;
    private int puntosSaludMaximos;
    private int costoRetirada;
    private String debilidad;
    private List<Ataque> ataques;
    private List<String> energiasAdjuntas;
    private List<Pokemon> cartasDebajo;
    private boolean esEx;
    private int turnoEnJuego;

    public Pokemon(String nombre, String tipo, int puntosSalud,
                   int costoRetirada, boolean esEx) {
        this(nombre, tipo, puntosSalud, costoRetirada, "", esEx);
    }

    public Pokemon(String nombre, String tipo, int puntosSalud,
                   int costoRetirada, String debilidad, boolean esEx) {
        super(nombre, "Pokemon");
        this.tipo = tipo;
        this.puntosSalud = puntosSalud;
        this.puntosSaludMaximos = puntosSalud;
        this.costoRetirada = costoRetirada;
        this.debilidad = debilidad;
        this.esEx = esEx;
        this.ataques = new ArrayList<>();
        this.energiasAdjuntas = new ArrayList<>();
        this.cartasDebajo = new ArrayList<>();
    }

    public abstract String getEtapa();

    public abstract boolean puedeEvolucionarDe(Pokemon anterior);

    public boolean esBasico() {
        return false;
    }

    public String getTipo() {
        return tipo;
    }

    @Override
    public String getCategoria() {
        return tipo;
    }

    public int getPuntosSalud() {
        return puntosSalud;
    }

    public int getPuntosSaludMaximos() {
        return puntosSaludMaximos;
    }

    public int getCostoRetirada() {
        return costoRetirada;
    }

    public String getDebilidad() {
        return debilidad;
    }

    public List<Ataque> getAtaques() {
        return new ArrayList<>(ataques);
    }

    public List<String> getEnergiasAdjuntas() {
        return new ArrayList<>(energiasAdjuntas);
    }

    public boolean esEx() {
        return esEx;
    }

    public int getPuntosPremio() {
        return esEx ? 2 : 1;
    }

    public void agregarAtaque(Ataque ataque) {
        if (ataque != null) {
            ataques.add(ataque);
        }
    }

    public void recibirDanio(int danio) {
        if (danio > 0) {
            puntosSalud -= danio;
            if (puntosSalud < 0) {
                puntosSalud = 0;
            }
        }
    }

    public void curar(int cantidad) {
        if (cantidad > 0) {
            puntosSalud += cantidad;
            if (puntosSalud > puntosSaludMaximos) {
                puntosSalud = puntosSaludMaximos;
            }
        }
    }

    public void adjuntarEnergia(String tipoEnergia) {
        if (tipoEnergia != null && !tipoEnergia.isBlank()) {
            energiasAdjuntas.add(tipoEnergia);
        }
    }

    public String getTextoEnergiasAdjuntas() {
        int cantidad = energiasAdjuntas.size();
        return "Energías adjuntas: " + cantidad + " (" + getTipo() + ")";
    }

    public boolean descartarEnergia(String tipoEnergia) {
        return energiasAdjuntas.remove(tipoEnergia);
    }

    public boolean estaDebilitado() {
        return getPuntosSalud() <= 0;
    }

    public List<Pokemon> getCartasDebajo() {
        return new ArrayList<>(cartasDebajo);
    }

    public void heredarEstado(Pokemon anterior) {
        int danio = anterior.getPuntosSaludMaximos() - anterior.getPuntosSalud();
        this.puntosSalud = Math.max(0, this.puntosSaludMaximos - danio);
        this.energiasAdjuntas = new ArrayList<>(anterior.getEnergiasAdjuntas());
        this.cartasDebajo = new ArrayList<>(anterior.getCartasDebajo());
        this.cartasDebajo.add(anterior);
    }

    public int getTurnoEnJuego() {
        return turnoEnJuego;
    }

    public void setTurnoEnJuego(int turnoEnJuego) {
        this.turnoEnJuego = turnoEnJuego;
    }
}