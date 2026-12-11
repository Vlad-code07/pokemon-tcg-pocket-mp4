package pokemontcg.modelo.reglas;

import java.util.function.Consumer;

import pokemontcg.modelo.cartas.Ataque;
import pokemontcg.modelo.cartas.Carta;
import pokemontcg.modelo.cartas.Entrenador;
import pokemontcg.modelo.cartas.Objeto;
import pokemontcg.modelo.cartas.Pokemon;
import pokemontcg.modelo.cartas.Soporte;
import pokemontcg.modelo.combate.Jugador;
import pokemontcg.modelo.excepciones.AccionNoPermitidaException;

public class ReglaCombate {

    /**
     * Valida si el Pokémon activo posee las energías necesarias para ejecutar el
     * ataque.
     */
    public boolean puedeAtacar(Pokemon atacante, Ataque ataque) {
        if (atacante == null || ataque == null) {
            return false;
        }

        int energiasDisponibles = 0;

        for (String energia : atacante.getEnergiasAdjuntas()) {
            if (ataque.getTipoEnergia().equalsIgnoreCase("Incoloro")
                    || energia.equalsIgnoreCase(ataque.getTipoEnergia())) {
                energiasDisponibles++;
            }
        }

        return energiasDisponibles >= ataque.getCostoEnergia();
    }

    public void atacar(
            Jugador atacante,
            Pokemon defensor,
            Ataque ataque,
            Jugador rival,
            Consumer<String> registrarEvento)
            throws AccionNoPermitidaException {

        if (atacante == null || defensor == null || ataque == null
                || registrarEvento == null) {

            throw new AccionNoPermitidaException(
                    "No se puede realizar el ataque porque faltan datos.");
        }

        Pokemon pkAtacante = atacante.getPokemonActivo();

        if (pkAtacante == null) {
            throw new AccionNoPermitidaException(
                    "No tienes un Pokémon activo para atacar.");
        }

        if (!puedeAtacar(pkAtacante, ataque)) {
            throw new AccionNoPermitidaException(
                    "No hay suficientes energías para realizar este ataque.");
        }

        int danioFinal = ataque.getDanioBase();

        if (esDebil(pkAtacante.getTipo(), defensor.getTipo())) {
            danioFinal += 20;
            registrarEvento.accept(
                    "¡Debilidad! Se agregan 20 puntos de daño.");
        }

        defensor.recibirDanio(danioFinal);

        registrarEvento.accept(
                pkAtacante.getNombre() + " usó " + ataque.getNombre()
                        + " e hizo " + danioFinal + " de daño.");

        if (defensor.getPuntosSalud() <= 0) {

            registrarEvento.accept(
                    "¡El Pokémon " + defensor.getNombre()
                            + " ha sido derrotado!");

            int puntosPremio = defensor.esEx() ? 2 : 1;
            atacante.agregarPuntosPremio(puntosPremio);

            registrarEvento.accept(
                    "[PREMIO] ¡" + atacante.getNombre()
                            + " gana " + puntosPremio + " punto(s) de premio!");
        }
    }

    /**
     * Valida y ejecuta una carta de Entrenador desde la mano del jugador.
     * Retorna null si se jugó correctamente, o un mensaje de error si incumple una
     * regla.
     */
    public String jugarEntrenador(Jugador jugador, int indiceCarta, Pokemon objetivo)
            throws AccionNoPermitidaException {
        if (jugador == null || indiceCarta < 0 || indiceCarta >= jugador.getMano().getCartas().size()) {
            return "Carta inválida.";
        }

        Carta carta = jugador.getMano().getCartas().get(indiceCarta);
        if (!(carta instanceof Entrenador)) {
            return "La carta seleccionada no es de Entrenador.";
        }

        Entrenador entrenador = (Entrenador) carta;

        // Regla: máximo 1 carta de Soporte por turno
        if (entrenador instanceof Soporte && jugador.isSoporteUsadoEsteTurno()) {
            return "Ya utilizaste una carta de soporte en este turno.";
        }

        jugador.getMano().removerCarta(indiceCarta);
        entrenador.activarEfecto(jugador, objetivo);

        // Regla: registrar Turbo Velocidad si quedó activa en este turno
        if (entrenador instanceof Objeto && entrenador.getNombre().equals("Turbo Velocidad")) {
            Objeto turbo = (Objeto) entrenador;
            if (turbo.isTurboActivo()) {
                jugador.setTurboVelocidadUsada(turbo);
            }
        }

        if (entrenador instanceof Soporte) {
            jugador.setSoporteUsadoEsteTurno(true);
        }

        return null;
    }

    /**
     * Calcula el costo efectivo de retirada considerando Turbo Velocidad.
     */
    public int calcularCostoRetirada(Jugador jugador, Pokemon activo) {
        if (activo == null) {
            return 0;
        }
        int costoRetirada = activo.getCostoRetirada();
        Objeto turbo = (jugador != null) ? jugador.getTurboVelocidadUsada() : null;

        if (turbo != null && turbo.isTurboActivo() && turbo.getPokemonAfectado() == activo) {
            costoRetirada = Math.max(0, costoRetirada - 1);
        }
        return costoRetirada;
    }

    /**
     * Valida si el Pokémon activo puede retirarse y realiza el intercambio con el
     * banco.
     * Retorna null si la retirada fue exitosa, o un mensaje de error en caso
     * contrario.
     */
    public String retirarPokemon(
            Jugador jugador,
            int indiceBanco,
            Consumer<String> registrarEvento)
            throws AccionNoPermitidaException {

        if (jugador == null) {
            throw new AccionNoPermitidaException(
                    "Jugador inválido.");
        }

        Pokemon activo = jugador.getPokemonActivo();

        if (activo == null) {
            throw new AccionNoPermitidaException(
                    "No tienes un Pokémon activo para retirar.");
        }

        if (jugador.getBanco().estaVacio()) {
            throw new AccionNoPermitidaException(
                    "No tienes Pokémon en el banco para reemplazar al activo.");
        }

        int costoRetirada = calcularCostoRetirada(jugador, activo);
        int energiasDisponibles = activo.getEnergiasAdjuntas().size();

        if (energiasDisponibles < costoRetirada) {
            throw new AccionNoPermitidaException(
                    activo.getNombre() + " necesita " + costoRetirada
                            + " energía(s) para retirarse, pero solo tiene "
                            + energiasDisponibles + ".");
        }

        if (indiceBanco < 0
                || indiceBanco >= jugador.getBanco().getPokemones().size()) {
            throw new AccionNoPermitidaException(
                    "Selección de banco inválida.");
        }

        for (int i = 0; i < costoRetirada; i++) {
            String energia = activo.getEnergiasAdjuntas().get(0);
            activo.descartarEnergia(energia);
        }

        Pokemon nuevoActivo = jugador.getBanco().retirarPokemon(indiceBanco);

        jugador.getBanco().agregarPokemon(activo);
        jugador.setPokemonActivo(nuevoActivo);

        if (registrarEvento != null) {
            registrarEvento.accept(
                    jugador.getNombre() + " retiró a " + activo.getNombre()
                            + " pagando " + costoRetirada + " energía(s). "
                            + nuevoActivo.getNombre()
                            + " es ahora su Pokémon activo.");
        }

        return null;
    }

    /**
     * Tabla de debilidades del documento
     * - Fuego ataca a Agua (Agua es débil a Fuego)
     * - Agua ataca a Fuego (Fuego es débil a Agua)
     * - Eléctrico ataca a Agua (Agua es débil a Eléctrico)
     * - Psíquico ataca a Incoloro (Incoloro es débil a Psíquico)
     */
    private boolean esDebil(String tipoAtacante, String tipoDefensor) {
        if (tipoAtacante.equalsIgnoreCase("Fuego") && tipoDefensor.equalsIgnoreCase("Agua")) {
            return true;
        } else if (tipoAtacante.equalsIgnoreCase("Agua") && tipoDefensor.equalsIgnoreCase("Fuego")) {
            return true;
        } else if (tipoAtacante.equalsIgnoreCase("Eléctrico") && tipoDefensor.equalsIgnoreCase("Agua")) {
            return true;
        } else if (tipoAtacante.equalsIgnoreCase("Psíquico") && tipoDefensor.equalsIgnoreCase("Incoloro")) {
            return true;
        }
        return false;
    }

    public boolean verificarGanador(Jugador jugadorActual, Jugador rival) {
        if (jugadorActual.getPuntosPremio() >= 3) {
            return true;
        }

        if (rival.getMazo().estaVacio()) {
            return true;
        }

        if (rival.getPokemonActivo() == null && rival.getBanco().estaVacio()) {
            return true;
        }

        return false;
    }
}