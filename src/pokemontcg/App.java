package pokemontcg;

import java.io.File;
import java.util.List;
import java.util.Scanner;

import javax.swing.SwingUtilities;

import pokemontcg.controlador.ControladorJuego;
import pokemontcg.modelo.combate.Jugador;
import pokemontcg.modelo.datos.CatalogoMazos;
import pokemontcg.modelo.persistencia.CarpetaPartidas;
import pokemontcg.vista.VistaJuego;
import pokemontcg.vista.consola.VistaConsola;
import pokemontcg.vista.gui.VentanaInicio;
import pokemontcg.modelo.excepciones.AccionNoPermitidaException;

public class App {

    public static void main(String[] args) {

        Scanner scanner = new Scanner(System.in);

        System.out.println("==================================");
        System.out.println("       POKEMON TCG POCKET");
        System.out.println("==================================");
        System.out.println("1. Modo consola");
        System.out.println("2. Modo gráfico");
        System.out.print("Selecciona el modo de juego: ");

        String opcion = scanner.nextLine();

        if (opcion.equals("1")) {

            iniciarModoConsola(scanner);

        } else if (opcion.equals("2")) {

            SwingUtilities.invokeLater(() -> {
                VentanaInicio ventana = new VentanaInicio();
                ventana.setVisible(true);
            });

        } else {

            System.out.println("Opción no válida.");
        }
    }

    private static void iniciarModoConsola(Scanner scanner) {

        System.out.println("\n1. Nueva partida");
        System.out.println("2. Retomar partida guardada");
        System.out.print("Selecciona una opción: ");

        String modo = scanner.nextLine().trim();

        if (modo.equals("2")) {
            retomarPartidaConsola(scanner);
            return;
        }

        if (!modo.equals("1")) {
            System.out.println("Opción no válida.");
            return;
        }

        System.out.print("Nombre del jugador 1: ");
        String nombre1 = scanner.nextLine();

        System.out.print("Nombre del jugador 2: ");
        String nombre2 = scanner.nextLine();

        System.out.println("\nMazos disponibles:");
        System.out.println("1. Mazo Electrico");
        System.out.println("2. Mazo Fuego");
        System.out.println("3. Mazo Agua");
        System.out.println("4. Mazo Mixto");

        System.out.print("Selecciona el mazo del jugador 1: ");
        String mazo1 = obtenerNombreMazo(scanner.nextLine());

        System.out.print("Selecciona el mazo del jugador 2: ");
        String mazo2 = obtenerNombreMazo(scanner.nextLine());

        if (mazo1 == null || mazo2 == null) {
            System.out.println("Seleccionaste un mazo no válido.");
            return;
        }

        try {

            Jugador jugador1 = new Jugador(
                    nombre1.isBlank() ? "Jugador 1" : nombre1,
                    CatalogoMazos.obtenerMazo(mazo1));

            Jugador jugador2 = new Jugador(
                    nombre2.isBlank() ? "Jugador 2" : nombre2,
                    CatalogoMazos.obtenerMazo(mazo2));

            VistaJuego vista = new VistaConsola();

            ControladorJuego controlador = new ControladorJuego(vista, jugador1, jugador2);

            controlador.jugar();

        } catch (AccionNoPermitidaException e) {

            System.out.println("Error al crear los mazos: " + e.getMessage());
        }
    }

    // Lista las partidas de la carpeta automática (Partida 1, Partida 2, ...)
    private static void retomarPartidaConsola(Scanner scanner) {

        CarpetaPartidas carpeta = new CarpetaPartidas();
        List<File> partidas = carpeta.listarPartidas();

        if (partidas.isEmpty()) {
            System.out.println("Todavía no hay partidas guardadas en: "
                    + carpeta.getCarpeta().getAbsolutePath());
            return;
        }

        System.out.println("\nPartidas guardadas:");
        for (int i = 0; i < partidas.size(); i++) {
            System.out.println((i + 1) + ". "
                    + CarpetaPartidas.nombreVisible(partidas.get(i)));
        }

        System.out.print("Elige la partida que quieres retomar: ");

        int indice;
        try {
            indice = Integer.parseInt(scanner.nextLine().trim()) - 1;
        } catch (NumberFormatException e) {
            indice = -1;
        }

        if (indice < 0 || indice >= partidas.size()) {
            System.out.println("Selección no válida.");
            return;
        }

        VistaJuego vista = new VistaConsola();

        // Los jugadores se reemplazan con los datos del archivo
        ControladorJuego controlador = new ControladorJuego(
                vista, new Jugador("Jugador 1"), new Jugador("Jugador 2"));

        if (controlador.cargarPartida(partidas.get(indice).getPath())) {
            controlador.jugar();
        }
    }

    private static String obtenerNombreMazo(String opcion) {

        switch (opcion) {
            case "1":
                return "Mazo Electrico";
            case "2":
                return "Mazo Fuego";
            case "3":
                return "Mazo Agua";
            case "4":
                return "Mazo Mixto";
            default:
                return null;
        }
    }
}