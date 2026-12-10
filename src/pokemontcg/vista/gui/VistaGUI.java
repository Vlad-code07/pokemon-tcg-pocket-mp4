package pokemontcg.vista.gui;

import java.util.List;
import javax.swing.JOptionPane;
import pokemontcg.modelo.cartas.Ataque;
import pokemontcg.modelo.cartas.Carta;
import pokemontcg.modelo.cartas.Pokemon;
import pokemontcg.modelo.cartas.PokemonEvolucion;
import pokemontcg.modelo.combate.Jugador;
import pokemontcg.vista.VistaJuego;

public class VistaGUI implements VistaJuego {
    private TableroJuego tablero;

    public VistaGUI() {
        this.tablero = null;
    }

    public VistaGUI(TableroJuego tablero) {
        this.tablero = tablero;
    }

    public void setTablero(TableroJuego tablero) {
        this.tablero = tablero;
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

    @Override
    public void mostrarError(String mensaje) {
        JOptionPane.showMessageDialog(tablero, mensaje, "Aviso", JOptionPane.WARNING_MESSAGE);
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
        String[] opciones = {
            "1. Adjuntar energía de zona",
            "2. Jugar carta de entrenador",
            "3. Colocar Pokémon en banco",
            "4. Retirar Pokémon activo",
            "5. Atacar",
            "6. Evolucionar",
            "7. Pasar turno"
        };
        int seleccion = JOptionPane.showOptionDialog(
                tablero,
                "Turno de " + jugadorActual.getNombre() + ". Elige una acción:",
                "Acción de Turno",
                JOptionPane.DEFAULT_OPTION,
                JOptionPane.QUESTION_MESSAGE,
                null,
                opciones,
                opciones[0]);
        return (seleccion >= 0) ? seleccion + 1 : 7;
    }

    @Override
    public int pedirIndiceCartaMano(Jugador jugadorActual, List<Carta> cartas) {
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