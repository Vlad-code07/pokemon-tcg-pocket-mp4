package pokemontcg;

import java.util.Scanner;

import javax.swing.SwingUtilities;

import pokemontcg.controlador.ControladorJuego;
import pokemontcg.modelo.combate.Jugador;
import pokemontcg.modelo.datos.CatalogoMazos;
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

        // El menú se repite hasta empezar una partida: un archivo
        // inexistente o dañado solo muestra el aviso y vuelve aquí.
        while (true) {

            System.out.println("\n1. Nueva partida");
            System.out.println("2. Retomar partida guardada");
            System.out.println("3. Salir");
            System.out.print("Selecciona una opción: ");

            String modo = scanner.nextLine().trim();

            if (modo.equals("1")) {
                break;
            }

            if (modo.equals("2")) {
                if (retomarPartidaConsola()) {
                    return;
                }
                continue;
            }

            if (modo.equals("3")) {
                return;
            }

            System.out.println("Opción no válida.");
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

    // Deja elegir una partida guardada y la juega. Devuelve false si no se
    // pudo cargar (el controlador ya mostró el motivo).
    private static boolean retomarPartidaConsola() {

        VistaJuego vista = new VistaConsola();

        // Los jugadores se reemplazan con los datos del archivo
        ControladorJuego controlador = new ControladorJuego(
                vista, new Jugador("Jugador 1"), new Jugador("Jugador 2"));

        if (!controlador.cargarPartidaDeLista()) {
            return false;
        }

        controlador.jugar();
        return true;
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