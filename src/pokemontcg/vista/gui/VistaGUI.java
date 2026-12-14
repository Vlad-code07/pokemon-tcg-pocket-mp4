package pokemontcg.vista.gui;

import java.awt.SecondaryLoop;
import java.awt.Toolkit;
import java.awt.event.ActionListener;
import java.io.File;
import java.io.IOException;
import java.util.List;
import javax.swing.JOptionPane;


import pokemontcg.modelo.cartas.Ataque;
import pokemontcg.modelo.cartas.Carta;
import pokemontcg.modelo.cartas.Entrenador;
import pokemontcg.modelo.cartas.Pokemon;
import pokemontcg.modelo.cartas.PokemonEvolucion;
import pokemontcg.modelo.combate.Jugador;
import pokemontcg.modelo.excepciones.AccionNoPermitidaException;
import pokemontcg.modelo.excepciones.PersistenciaException;
import pokemontcg.modelo.persistencia.CarpetaPartidas;
import pokemontcg.modelo.persistencia.GestorPartidaArchivo;
import pokemontcg.vista.VistaJuego;

public class VistaGUI implements VistaJuego {
    private TableroJuego tablero;

    // Espera de la acción del turno (botones de abajo y clic en la mano)
    private SecondaryLoop bucleAccion;
    private int accionElegida;
    private int cartaManoPendiente = -1;

    public VistaGUI() {
        this.tablero = null;
    }

    public VistaGUI(TableroJuego tablero) {
        this.tablero = tablero;
        configurarBotonesPersistencia();
    }

    public void setTablero(TableroJuego tablero) {
        this.tablero = tablero;
        configurarBotonesPersistencia();
    }

    private void configurarBotonesPersistencia() {
        if (tablero == null) {
            return;
        }
        tablero.setAccionGuardarPartida(e -> gestionarGuardarPartida());

        asignarAccion(tablero.getBtnAdjuntarEnergia(), e -> elegirAccion(1));
        asignarAccion(tablero.getBtnRetirar(), e -> elegirAccion(4));
        asignarAccion(tablero.getBtnAtacar(), e -> elegirAccion(5));
        asignarAccion(tablero.getBtnEvolucionar(), e -> elegirAccion(6));
        asignarAccion(tablero.getBtnPasarTurno(), e -> elegirAccion(7));
        tablero.setAccionClickCarta(this::elegirCartaDeMano);
    }

    private void asignarAccion(javax.swing.JButton boton, ActionListener listener) {
        for (ActionListener al : boton.getActionListeners()) {
            boton.removeActionListener(al);
        }
        boton.addActionListener(listener);
    }

    // Termina la espera de pedirAccion con la acción elegida
    private void elegirAccion(int accion) {
        if (bucleAccion == null) {
            return;
        }
        accionElegida = accion;
        bucleAccion.exit();
    }

    // Clic en una carta de la mano: decide la acción según el tipo de carta
    private void elegirCartaDeMano(int indice) {
        if (bucleAccion == null || tablero.getJugadorActual() == null) {
            return;
        }

        List<Carta> mano = tablero.getJugadorActual().getMano().getCartas();
        if (indice < 0 || indice >= mano.size()) {
            return;
        }

        Carta carta = mano.get(indice);

        if (carta instanceof Entrenador) {
            cartaManoPendiente = indice;
            elegirAccion(2);
        } else if (carta instanceof PokemonEvolucion) {
            elegirAccion(6);
        } else if (carta instanceof Pokemon) {
            cartaManoPendiente = indice;
            elegirAccion(3);
        }
    }

    private void gestionarGuardarPartida() {
        if (tablero == null || tablero.getJugadorActual() == null || tablero.getRival() == null) {
            mostrarErrorArchivo("No hay una partida activa disponible para guardar.");
            return;
        }

        // Se guarda solo, en la carpeta de partidas: Partida 1, Partida 2, ...
        try {
            File archivo = new CarpetaPartidas().siguienteArchivo();
            guardarPartidaEnArchivo(archivo);

            String nombre = CarpetaPartidas.nombreVisible(archivo);
            mostrarMensaje("Partida guardada como \"" + nombre + "\".");

            JOptionPane.showMessageDialog(
                    tablero,
                    "Partida guardada como \"" + nombre + "\".\n\nCarpeta:\n"
                            + archivo.getParentFile().getAbsolutePath(),
                    "Partida Guardada",
                    JOptionPane.INFORMATION_MESSAGE);
        } catch (AccionNoPermitidaException ex) {
            mostrarErrorRegla(ex.getMessage());
        } catch (Exception ex) {
            mostrarErrorArchivo("No se pudo guardar la partida:\n" + ex.getMessage());
        }
    }

    private void guardarPartidaEnArchivo(File archivo) throws AccionNoPermitidaException, IOException, PersistenciaException {
        if (archivo.getParentFile() != null && !archivo.getParentFile().exists()) {
            throw new IOException("La carpeta destino no existe.");
        }
        new GestorPartidaArchivo(archivo.getAbsolutePath()).guardarPartida(
                tablero.getJugadorActual(), tablero.getRival(), tablero.getNumeroTurno());
    }

    @Override
    public void mostrarEstadoCampo(Jugador jugadorActual, Jugador rival, int numeroTurno) {
        if (tablero != null) {
            tablero.actualizarTablero(jugadorActual, rival, numeroTurno);
        }
    }

    @Override
    public void mostrarMensaje(String mensaje) {
        if (tablero != null) {
            tablero.registrarEvento(mensaje);
        }
    }

    // Diálogo claro para notificaciones del controlador (reglas de juego o errores de archivo)
    @Override
    public void mostrarError(String mensaje) {
        if (mensaje != null && (mensaje.toLowerCase().contains("archivo")
                || mensaje.toLowerCase().contains("guardar")
                || mensaje.toLowerCase().contains("cargar")
                || mensaje.toLowerCase().contains("lectura")
                || mensaje.toLowerCase().contains("escritura"))) {
            mostrarErrorArchivo(mensaje);
        } else {
            mostrarErrorRegla(mensaje);
        }
    }

    public void mostrarErrorRegla(String mensaje) {
        JOptionPane.showMessageDialog(
                tablero,
                mensaje,
                "Regla de Juego - Acción No Permitida",
                JOptionPane.WARNING_MESSAGE);
    }

    public void mostrarErrorArchivo(String mensaje) {
        JOptionPane.showMessageDialog(
                tablero,
                mensaje,
                "Error de Archivo",
                JOptionPane.ERROR_MESSAGE);
    }


    @Override
    public Pokemon pedirPokemonActivoInicial(Jugador jugador, List<Pokemon> disponibles) {
        String[] opciones = new String[disponibles.size()];
        for (int i = 0; i < disponibles.size(); i++) {
            opciones[i] = disponibles.get(i).getNombre() + " - " + disponibles.get(i).getPuntosSalud() + " PS";
        }
        String seleccion = (String) JOptionPane.showInputDialog(
                tablero,
                jugador.getNombre() + ", elige tu Pokémon Activo:",
                "Elegir Pokémon Activo",
                JOptionPane.QUESTION_MESSAGE,
                null,
                opciones,
                opciones[0]);

        if (seleccion != null) {
            for (int i = 0; i < opciones.length; i++) {
                if (opciones[i].equals(seleccion)) {
                    return disponibles.get(i);
                }
            }
        }
        return disponibles.get(0);
    }

    @Override
    public int pedirAccion(Jugador jugadorActual) {
        // Sin diálogo: se espera un clic en los botones de abajo o en una carta de la mano.
        // La ventana sigue activa (se puede guardar o cerrar con la X).
        accionElegida = 0;
        cartaManoPendiente = -1;

        bucleAccion = Toolkit.getDefaultToolkit().getSystemEventQueue().createSecondaryLoop();
        bucleAccion.enter();
        bucleAccion = null;

        return accionElegida;
    }

    @Override
    public int pedirIndiceCartaMano(Jugador jugadorActual, List<Carta> cartas) {
        // Si la carta se eligió con un clic en la mano, no se vuelve a preguntar
        if (cartaManoPendiente >= 0 && cartaManoPendiente < cartas.size()) {
            int indice = cartaManoPendiente;
            cartaManoPendiente = -1;
            return indice;
        }
        cartaManoPendiente = -1;

        String[] opciones = new String[cartas.size()];
        for (int i = 0; i < cartas.size(); i++) {
            opciones[i] = cartas.get(i).getNombre();
        }
        String sel = (String) JOptionPane.showInputDialog(tablero, "Selecciona una carta:", "Mano",
                JOptionPane.QUESTION_MESSAGE, null, opciones, opciones[0]);
        if (sel != null) {
            for (int i = 0; i < opciones.length; i++) {
                if (opciones[i].equals(sel)) {
                    return i;
                }
            }
        }
        return -1;
    }

    @Override
    public Pokemon pedirObjetivoEnergia(Jugador jugadorActual, List<Pokemon> disponibles) {
        return seleccionarPokemonDialogo("Selecciona el Pokémon que recibirá la energía:", "Adjuntar energía", disponibles);
    }

    @Override
    public Ataque pedirAtaque(Pokemon atacante, List<Ataque> ataques) {
        String[] opciones = new String[ataques.size()];
        for (int i = 0; i < ataques.size(); i++) {
            Ataque a = ataques.get(i);
            opciones[i] = a.getNombre() + " - Daño: " + a.getDanioBase() + " - Energía: " + a.getCostoEnergia();
        }
        String sel = (String) JOptionPane.showInputDialog(tablero, "Selecciona el ataque:", "Elegir ataque",
                JOptionPane.QUESTION_MESSAGE, null, opciones, opciones[0]);
        if (sel != null) {
            for (int i = 0; i < opciones.length; i++) {
                if (opciones[i].equals(sel)) {
                    return ataques.get(i);
                }
            }
        }
        return null;
    }

    @Override
    public PokemonEvolucion pedirCartaEvolucion(List<PokemonEvolucion> evoluciones) {
        String[] opciones = new String[evoluciones.size()];
        for (int i = 0; i < evoluciones.size(); i++) {
            opciones[i] = evoluciones.get(i).getNombre() + " - Evoluciona de " + evoluciones.get(i).getNombrePreEvolucion();
        }
        String sel = (String) JOptionPane.showInputDialog(tablero, "Selecciona la carta de evolución:", "Elegir evolución",
                JOptionPane.QUESTION_MESSAGE, null, opciones, opciones[0]);
        if (sel != null) {
            for (int i = 0; i < opciones.length; i++) {
                if (opciones[i].equals(sel)) {
                    return evoluciones.get(i);
                }
            }
        }
        return null;
    }

    @Override
    public Pokemon pedirPokemonAEvolucionar(Jugador jugadorActual, List<Pokemon> objetivos) {
        return seleccionarPokemonDialogo("Selecciona el Pokémon que deseas evolucionar:", "Elegir Pokémon", objetivos);
    }

    @Override
    public int pedirIndiceBancoRetirada(List<Pokemon> banco) {
        Pokemon elegido = seleccionarPokemonDialogo("Selecciona el Pokémon que entrará al campo:", "Retirar Pokémon", banco);
        for (int i = 0; i < banco.size(); i++) {
            if (banco.get(i) == elegido) {
                return i;
            }
        }
        return -1;
    }

    @Override
    public Pokemon pedirObjetivoEntrenador(String titulo, List<Pokemon> objetivos) {
        return seleccionarPokemonDialogo("Selecciona el objetivo:", titulo, objetivos);
    }

    @Override
    public void notificarCambioTurno(Jugador siguienteJugador) {
        DialogoCambioTurno.mostrar(tablero, siguienteJugador.getNombre());
    }

    @Override
    public boolean anunciarGanador(Jugador ganador, String condicionVictoria) {
        return DialogoFinPartida.mostrar(tablero, ganador.getNombre(), condicionVictoria);
    }

    private Pokemon seleccionarPokemonDialogo(String mensaje, String titulo, List<Pokemon> lista) {
        String[] opciones = new String[lista.size()];
        for (int i = 0; i < lista.size(); i++) {
            opciones[i] = lista.get(i).getNombre() + " (" + lista.get(i).getPuntosSalud() + " PS)";
        }
        String sel = (String) JOptionPane.showInputDialog(tablero, mensaje, titulo,
                JOptionPane.QUESTION_MESSAGE, null, opciones, opciones[0]);
        if (sel != null) {
            for (int i = 0; i < opciones.length; i++) {
                if (opciones[i].equals(sel)) {
                    return lista.get(i);
                }
            }
        }
        return null;
    }
}
