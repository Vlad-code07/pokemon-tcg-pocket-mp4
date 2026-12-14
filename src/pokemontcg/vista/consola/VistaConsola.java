package pokemontcg.vista.consola;

import java.io.File;
import java.util.List;
import java.util.Scanner;
import pokemontcg.modelo.cartas.Ataque;
import pokemontcg.modelo.cartas.Carta;
import pokemontcg.modelo.cartas.Pokemon;
import pokemontcg.modelo.cartas.PokemonEvolucion;
import pokemontcg.modelo.combate.Jugador;
import pokemontcg.vista.VistaJuego;

public class VistaConsola implements VistaJuego {

    private Scanner scanner;

    public VistaConsola() {
        this.scanner = new Scanner(System.in);
    }

    @Override
    public void mostrarEstadoCampo(Jugador actual, Jugador oponente, int turno) {
        System.out.println("\n======================================================================");
        System.out.println("TURNO " + turno + " - " + actual.getNombre());
        System.out.println("======================================================================");

        // --- RIVAL ---
        Pokemon actRival = oponente.getPokemonActivo();
        String infoActRival = (actRival != null)
                ? "[Activo] " + actRival.getNombre() + "   Energía adjunta: " + formatoEnergias(actRival)
                        + " | Costo Retirada: " + actRival.getCostoRetirada()
                : "[Activo] Ninguno";
        String psRival = (actRival != null)
                ? actRival.getPuntosSalud() + "/" + actRival.getPuntosSaludMaximos()
                : "0/0";

        System.out.printf("RIVAL (%s)        PS: %s\n", oponente.getNombre(), psRival);
        System.out.println(infoActRival);

        StringBuilder bancoRival = new StringBuilder("[Banco] ");
        List<Pokemon> pokemonesRival = oponente.getBanco().getPokemones();
        if (pokemonesRival.isEmpty()) {
            bancoRival.append("(vacío)");
        } else {
            for (int i = 0; i < pokemonesRival.size(); i++) {
                Pokemon p = pokemonesRival.get(i);
                bancoRival.append(p.getNombre()).append(" (").append(p.getPuntosSalud()).append(" PS) ");
            }
        }
        System.out.println(bancoRival.toString());
        System.out.println("Puntos de premio rival: " + oponente.getPuntosPremio() + "/3");

        System.out.println("----------------------------------------------------------------------");

        // --- TU CAMPO ---
        Pokemon actPropio = actual.getPokemonActivo();
        String infoActPropio = (actPropio != null)
                ? "[Activo] " + actPropio.getNombre() + "   Energía adjunta: " + formatoEnergias(actPropio)
                        + " | Costo Retirada: " + actPropio.getCostoRetirada()
                : "[Activo] Ninguno";
        String psPropio = (actPropio != null)
                ? actPropio.getPuntosSalud() + "/" + actPropio.getPuntosSaludMaximos()
                : "0/0";

        System.out.printf("TU CAMPO (%s)     PS: %s\n", actual.getNombre(), psPropio);
        System.out.println(infoActPropio);

        StringBuilder bancoPropio = new StringBuilder("[Banco] ");
        List<Pokemon> pokemonesPropios = actual.getBanco().getPokemones();
        if (pokemonesPropios.isEmpty()) {
            bancoPropio.append("(vacío)");
        } else {
            for (int i = 0; i < pokemonesPropios.size(); i++) {
                Pokemon p = pokemonesPropios.get(i);
                bancoPropio.append(p.getNombre()).append(" (").append(p.getPuntosSalud()).append(" PS) ");
            }
        }
        System.out.println(bancoPropio.toString());
        System.out.println("Puntos de premio propios: " + actual.getPuntosPremio() + "/3");
        System.out.println("Zona de energía: (" + (actual.isEnergiaAdjuntadaEsteTurno() ? "usada" : "disponible") + ")");

        // --- TU MANO ---
        List<Carta> cartasMano = actual.getMano().getCartas();
        System.out.println("\nTu mano (" + cartasMano.size() + " cartas):");
        for (int i = 0; i < cartasMano.size(); i++) {
            System.out.println("  " + (i + 1) + ". " + cartasMano.get(i).getNombre()
                    + " [" + cartasMano.get(i).getCategoria() + "]");
        }
        System.out.println("======================================================================");
    }

    @Override
    public void mostrarMensaje(String mensaje) {
        System.out.println(">> " + mensaje);
    }

    @Override
    public void mostrarError(String mensaje) {
        System.out.println("[AVISO] " + mensaje);
    }

    @Override
    public Pokemon pedirPokemonActivoInicial(Jugador jugador, List<Pokemon> disponibles) {
        System.out.println("\n--- " + jugador.getNombre().toUpperCase() + ": ELIGE TU POKÉMON ACTIVO INICIAL ---");
        for (int i = 0; i < disponibles.size(); i++) {
            Pokemon p = disponibles.get(i);
            System.out.println((i + 1) + ". " + p.getNombre() + " (" + p.getPuntosSalud() + " PS)");
        }

        int opcion = -1;
        while (opcion < 0 || opcion >= disponibles.size()) {
            opcion = leerEntero("Selecciona el número del Pokémon que enviarás a combatir: ") - 1;
            if (opcion < 0 || opcion >= disponibles.size()) {
                System.out.println("[ERROR] Opción inválida. Intenta de nuevo.");
            }
        }
        return disponibles.get(opcion);
    }

    @Override
    public int pedirAccion(Jugador jugadorActual) {
        System.out.println("\n¿Qué deseas hacer?");
        System.out.println("1. Adjuntar energía de zona");
        System.out.println("2. Jugar carta de entrenador");
        System.out.println("3. Colocar Pokémon en banco");
        System.out.println("4. Retirar Pokémon activo");
        System.out.println("5. Atacar");
        System.out.println("6. Evolucionar");
        System.out.println("7. Pasar turno");
        System.out.println("8. Guardar / Cargar (partida o mazo)");
        System.out.println("==========================================");
        return leerEntero("Selecciona una opción (1-8): ");
    }

    @Override
    public int pedirIndiceCartaMano(Jugador jugadorActual, List<Carta> cartas) {
        System.out.println("\n--- SELECCIONA UNA CARTA ---");
        for (int i = 0; i < cartas.size(); i++) {
            Carta c = cartas.get(i);
            System.out.println((i + 1) + ". " + c.getNombre() + " [" + c.getCategoria() + "]");
        }
        return leerEntero("Selecciona el número de carta (0 para cancelar): ") - 1;
    }

    @Override
    public Pokemon pedirObjetivoEnergia(Jugador jugadorActual, List<Pokemon> disponibles) {
        System.out.println("\n--- SELECCIONA EL POKÉMON QUE RECIBIRÁ LA ENERGÍA ---");
        for (int i = 0; i < disponibles.size(); i++) {
            Pokemon p = disponibles.get(i);
            String zona = (p == jugadorActual.getPokemonActivo()) ? "Activo" : "Banco";
            System.out.println((i + 1) + ". " + p.getNombre() + " [" + zona + "] (" + p.getTipo() + ")");
        }
        int idx = leerEntero("Selecciona una opción (0 para cancelar): ") - 1;
        if (idx >= 0 && idx < disponibles.size()) {
            return disponibles.get(idx);
        }
        return null;
    }

    @Override
    public Ataque pedirAtaque(Pokemon atacante, List<Ataque> ataques) {
        System.out.println("\n--- ATAQUES DISPONIBLES DE " + atacante.getNombre().toUpperCase() + " ---");
        for (int i = 0; i < ataques.size(); i++) {
            Ataque a = ataques.get(i);
            System.out.println((i + 1) + ". " + a.getNombre()
                    + " | Daño: " + a.getDanioBase()
                    + " | Costo: " + a.getCostoEnergia() + " (" + a.getTipoEnergia() + ")");
        }
        int idx = leerEntero("Selecciona el ataque a utilizar (0 para cancelar): ") - 1;
        if (idx >= 0 && idx < ataques.size()) {
            return ataques.get(idx);
        }
        return null;
    }

    @Override
    public PokemonEvolucion pedirCartaEvolucion(List<PokemonEvolucion> evoluciones) {
        System.out.println("\n--- CARTAS DE EVOLUCIÓN EN MANO ---");
        for (int i = 0; i < evoluciones.size(); i++) {
            PokemonEvolucion e = evoluciones.get(i);
            System.out.println((i + 1) + ". " + e.getNombre()
                    + " [" + e.getEtapa() + "] evoluciona de " + e.getNombrePreEvolucion());
        }
        int idx = leerEntero("Selecciona el número de carta de evolución (0 para cancelar): ") - 1;
        if (idx >= 0 && idx < evoluciones.size()) {
            return evoluciones.get(idx);
        }
        return null;
    }

    @Override
    public Pokemon pedirPokemonAEvolucionar(Jugador jugadorActual, List<Pokemon> objetivos) {
        System.out.println("\n--- POKÉMON DISPONIBLES PARA EVOLUCIONAR ---");
        for (int i = 0; i < objetivos.size(); i++) {
            Pokemon p = objetivos.get(i);
            String estado = (p == jugadorActual.getPokemonActivo()) ? "Activo" : "Banco";
            System.out.println((i + 1) + ". " + p.getNombre() + " [" + estado + "] PS "
                    + p.getPuntosSalud() + "/" + p.getPuntosSaludMaximos());
        }
        int idx = leerEntero("Selecciona el número del Pokémon a evolucionar (0 para cancelar): ") - 1;
        if (idx >= 0 && idx < objetivos.size()) {
            return objetivos.get(idx);
        }
        return null;
    }

    @Override
    public int pedirIndiceBancoRetirada(List<Pokemon> banco) {
        System.out.println("\n--- SELECCIONA EL NUEVO POKÉMON ACTIVO DEL BANCO ---");
        for (int i = 0; i < banco.size(); i++) {
            Pokemon p = banco.get(i);
            System.out.println((i + 1) + ". " + p.getNombre() + " (" + p.getPuntosSalud() + " PS)");
        }
        return leerEntero("Selecciona una opción (0 para cancelar): ") - 1;
    }

    @Override
    public Pokemon pedirObjetivoEntrenador(String titulo, List<Pokemon> objetivos) {
        System.out.println("\n--- " + titulo.toUpperCase() + " ---");
        for (int i = 0; i < objetivos.size(); i++) {
            Pokemon p = objetivos.get(i);
            System.out.println((i + 1) + ". " + p.getNombre() + " (" + p.getPuntosSalud() + " PS)");
        }
        int idx = leerEntero("Selecciona el Pokémon objetivo (0 para cancelar): ") - 1;
        if (idx >= 0 && idx < objetivos.size()) {
            return objetivos.get(idx);
        }
        return null;
    }

    @Override
    public void notificarCambioTurno(Jugador siguienteJugador) {
        System.out.println("\n>>> Cambio de turno. Siguiente jugador: " + siguienteJugador.getNombre());
        System.out.print("Presiona ENTER para continuar...");
        scanner.nextLine();
    }

    @Override
    public boolean anunciarGanador(Jugador ganador, String condicionVictoria) {
        System.out.println("\n**********************************************************************");
        System.out.println("*** ¡" + ganador.getNombre().toUpperCase() + " HA GANADO LA PARTIDA! ***");
        System.out.println(condicionVictoria);
        System.out.println("**********************************************************************");
        return false;
    }

    private String formatoEnergias(Pokemon p) {
        if (p == null) {
            return "0";
        }
        int cantidad = p.getEnergiasAdjuntas().size();
        return cantidad + " (" + p.getTipo() + ")";
    }

    @Override
    public int pedirOpcionArchivos() {
        System.out.println("\n--- Guardar / Cargar ---");
        System.out.println("1. Guardar partida");
        System.out.println("2. Cargar partida");
        System.out.println("3. Guardar mazo (el mazo del jugador actual)");
        System.out.println("4. Cargar mazo (reemplaza el mazo del jugador actual)");
        System.out.println("5. Volver");

        int opcion = leerEntero("Selecciona una opción (1-5): ");

        if (opcion >= 1 && opcion <= 4) {
            return opcion;
        }

        if (opcion != 5) {
            mostrarError("Opción no válida. Volviendo al menú.");
        }
        return 0;
    }

    @Override
    public File elegirArchivo(String titulo, List<File> archivos) {
        System.out.println("\n" + titulo + ":");

        for (int i = 0; i < archivos.size(); i++) {
            String nombre = archivos.get(i).getName().replaceFirst("\\.txt$", "");
            System.out.println((i + 1) + ". " + nombre);
        }
        System.out.println("0. Cancelar");

        int opcion = leerEntero("Elige un archivo: ");

        if (opcion >= 1 && opcion <= archivos.size()) {
            return archivos.get(opcion - 1);
        }

        if (opcion != 0) {
            mostrarError("Selección no válida.");
        }
        return null;
    }

    private int leerEntero(String prompt) {
        System.out.print(prompt);
        String linea = scanner.nextLine();
        try {
            return Integer.parseInt(linea.trim());
        } catch (NumberFormatException e) {
            return -1;
        }
    }
}