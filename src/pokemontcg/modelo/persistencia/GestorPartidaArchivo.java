package pokemontcg.modelo.persistencia;

import java.io.FileNotFoundException;
import java.io.IOException;
import java.io.RandomAccessFile;
import java.util.ArrayList;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.StringTokenizer;

import pokemontcg.modelo.cartas.Carta;
import pokemontcg.modelo.cartas.Objeto;
import pokemontcg.modelo.cartas.Pokemon;
import pokemontcg.modelo.combate.Jugador;
import pokemontcg.modelo.excepciones.AccionNoPermitidaException;
import pokemontcg.modelo.excepciones.PersistenciaException;

/**
 * Guarda y carga el estado completo de una partida en curso.
 *
 * Formato (separado por comas, sin campos vacíos):
 *   PARTIDA
 *   TURNO,6
 *   JUGADOR,ACTUAL,Ash
 *   PREMIO,2
 *   ENERGIA_ZONA,2
 *   SOPORTE_USADO,true
 *   ENERGIA_ADJUNTADA,false
 *   TURBO,true
 *   ACTIVO,Charizard,120,5,2,Fuego,Fuego,2,Charmander,Charmeleon
 *   BANCO,Squirtle,60,0,0,0
 *   MANO,Poción
 *   MAZO,Misty            (primero = cima del mazo)
 *   JUGADOR,RIVAL,Misty
 *   ...
 *
 * Línea de Pokémon: nombre, vida, turnoEnJuego, cantidadEnergias,
 * energías..., cantidadCartasDebajo, cartasDebajo...
 */
public class GestorPartidaArchivo {

    private String nombre; // ruta del archivo

    public GestorPartidaArchivo(String nombre) {
        this.nombre = nombre;
    }

    // ------------------------------------------------------------------
    // Guardar
    // ------------------------------------------------------------------

    public void guardarPartida(Jugador jugadorActual, Jugador rival,
                               int numeroTurno)
            throws PersistenciaException {

        if (jugadorActual == null || rival == null) {
            throw new PersistenciaException(
                    "No hay una partida para guardar.");
        }

        try (RandomAccessFile archivo = new RandomAccessFile(nombre, "rw")) {
            archivo.setLength(0); // empezar el archivo desde cero
            archivo.seek(archivo.length());

            archivo.writeBytes("PARTIDA\n");
            archivo.writeBytes("TURNO," + numeroTurno + "\n");

            escribirJugador(archivo, "ACTUAL", jugadorActual);
            escribirJugador(archivo, "RIVAL", rival);

        } catch (FileNotFoundException e) {
            throw new PersistenciaException(
                    "No se pudo abrir el archivo: " + nombre);
        } catch (IOException e) {
            throw new PersistenciaException(
                    "Error al escribir el archivo: " + nombre);
        }
    }

    private void escribirJugador(RandomAccessFile archivo, String rol,
                                 Jugador jugador)
            throws IOException, PersistenciaException {

        Objeto turbo = jugador.getTurboVelocidadUsada();

        archivo.writeBytes("JUGADOR," + rol + "," + limpiar(jugador.getNombre()) + "\n");
        archivo.writeBytes("PREMIO," + jugador.getPuntosPremio() + "\n");
        archivo.writeBytes("ENERGIA_ZONA," + jugador.getZonaEnergia() + "\n");
        archivo.writeBytes("SOPORTE_USADO," + jugador.isSoporteUsadoEsteTurno() + "\n");
        archivo.writeBytes("ENERGIA_ADJUNTADA," + jugador.isEnergiaAdjuntadaEsteTurno() + "\n");
        archivo.writeBytes("TURBO," + (turbo != null && turbo.isTurboActivo()) + "\n");

        if (jugador.getPokemonActivo() != null) {
            archivo.writeBytes("ACTIVO," + serializarPokemon(jugador.getPokemonActivo()) + "\n");
        }

        for (Pokemon pokemon : jugador.getBanco().getPokemones()) {
            archivo.writeBytes("BANCO," + serializarPokemon(pokemon) + "\n");
        }

        for (Carta carta : jugador.getMano().getCartas()) {
            archivo.writeBytes("MANO," + limpiar(carta.getNombre()) + "\n");
        }

        for (Carta carta : jugador.getMazo().getCartas()) {
            archivo.writeBytes("MAZO," + limpiar(carta.getNombre()) + "\n");
        }
    }

    private String serializarPokemon(Pokemon pokemon) {

        List<String> energias = pokemon.getEnergiasAdjuntas();
        List<Pokemon> debajo = pokemon.getCartasDebajo();

        StringBuilder sb = new StringBuilder();
        sb.append(limpiar(pokemon.getNombre())).append(",");
        sb.append(pokemon.getPuntosSalud()).append(",");
        sb.append(pokemon.getTurnoEnJuego()).append(",");

        sb.append(energias.size());
        for (String energia : energias) {
            sb.append(",").append(energia);
        }

        sb.append(",").append(debajo.size());
        for (Pokemon p : debajo) {
            sb.append(",").append(limpiar(p.getNombre()));
        }

        return sb.toString();
    }

    // ------------------------------------------------------------------
    // Cargar
    // ------------------------------------------------------------------

    private static class Bloque {
        Jugador jugador;
        boolean turbo;
        List<Carta> mazo = new ArrayList<>(); // cima primero
    }

    public EstadoPartida cargarPartida() throws PersistenciaException {

        int turno = -1;
        Bloque actual = null;
        Bloque rival = null;
        Bloque enCurso = null;
        int numeroLinea = 1;

        try (RandomAccessFile archivo = new RandomAccessFile(nombre, "r")) {

            String lineaActual = archivo.readLine();

            if (lineaActual == null || !lineaActual.trim().equals("PARTIDA")) {
                throw new PersistenciaException(
                        "El archivo no es un archivo de partida válido.");
            }

            lineaActual = archivo.readLine();

            while (lineaActual != null) {
                numeroLinea++;

                if (!lineaActual.trim().isEmpty()) {

                    StringTokenizer tokenizer =
                            new StringTokenizer(lineaActual, ",");
                    String clave = tokenizer.nextToken();

                    if (clave.equals("TURNO")) {
                        turno = entero(tokenizer.nextToken());

                    } else if (clave.equals("JUGADOR")) {
                        String rol = tokenizer.nextToken();

                        Bloque nuevo = new Bloque();
                        nuevo.jugador = new Jugador(tokenizer.nextToken());

                        if (rol.equals("ACTUAL")) {
                            actual = nuevo;
                        } else if (rol.equals("RIVAL")) {
                            rival = nuevo;
                        } else {
                            throw new PersistenciaException(
                                    "Rol de jugador desconocido: " + rol);
                        }
                        enCurso = nuevo;

                    } else {
                        if (enCurso == null) {
                            throw new PersistenciaException(
                                    "Dato fuera de un bloque de jugador.");
                        }
                        leerDatoJugador(enCurso, clave, tokenizer);
                    }
                }

                lineaActual = archivo.readLine();
            }

        } catch (FileNotFoundException e) {
            throw new PersistenciaException(
                    "No se encontró el archivo: " + nombre);
        } catch (IOException e) {
            throw new PersistenciaException(
                    "Error al leer el archivo: " + nombre);
        } catch (NoSuchElementException e) {
            throw new PersistenciaException(
                    "Línea " + numeroLinea + " con formato inválido.");
        } catch (AccionNoPermitidaException e) {
            throw new PersistenciaException(
                    "Línea " + numeroLinea + ": " + e.getMessage());
        } catch (RuntimeException e) {
            throw new PersistenciaException(
                    "Línea " + numeroLinea + ": el archivo está dañado.");
        } catch (PersistenciaException e) {
            if (e.getMessage().startsWith("El archivo no es")) {
                throw e;
            }
            throw new PersistenciaException(
                    "Línea " + numeroLinea + ": " + e.getMessage());
        }

        if (turno < 1) {
            throw new PersistenciaException(
                    "El archivo de partida no tiene un turno válido.");
        }

        if (actual == null || rival == null) {
            throw new PersistenciaException(
                    "El archivo de partida está incompleto: faltan jugadores.");
        }

        try {
            armarMazo(actual);
            armarMazo(rival);
            restaurarTurbo(actual);
            restaurarTurbo(rival);
        } catch (AccionNoPermitidaException e) {
            throw new PersistenciaException(e.getMessage());
        }

        return new EstadoPartida(actual.jugador, rival.jugador, turno);
    }

    private void leerDatoJugador(Bloque bloque, String clave,
                                 StringTokenizer tokenizer)
            throws PersistenciaException, AccionNoPermitidaException {

        Jugador jugador = bloque.jugador;

        switch (clave) {

            case "PREMIO":
                jugador.agregarPuntosPremio(entero(tokenizer.nextToken()));
                break;

            case "ENERGIA_ZONA":
                int energia = entero(tokenizer.nextToken());
                for (int i = 0; i < energia; i++) {
                    jugador.agregarEnergiaZona();
                }
                break;

            case "SOPORTE_USADO":
                jugador.setSoporteUsadoEsteTurno(booleano(tokenizer.nextToken()));
                break;

            case "ENERGIA_ADJUNTADA":
                jugador.setEnergiaAdjuntadaEsteTurno(booleano(tokenizer.nextToken()));
                break;

            case "TURBO":
                bloque.turbo = booleano(tokenizer.nextToken());
                break;

            case "ACTIVO":
                jugador.setPokemonActivo(reconstruirPokemon(tokenizer));
                break;

            case "BANCO":
                if (jugador.getBanco().getPokemones().size() >= 3) {
                    throw new PersistenciaException(
                            "La banca no puede tener más de 3 Pokémon.");
                }
                jugador.getBanco().agregarPokemon(reconstruirPokemon(tokenizer));
                break;

            case "MANO":
                jugador.getMano().agregarCarta(
                        FabricaCartas.crearCarta(tokenizer.nextToken()));
                break;

            case "MAZO":
                bloque.mazo.add(
                        FabricaCartas.crearCarta(tokenizer.nextToken()));
                break;

            default:
                throw new PersistenciaException("Dato desconocido: " + clave);
        }
    }

    /**
     * Reconstruye un Pokémon con su estado. Si venía de evolucionar, se
     * recrea la cadena (Básico -> Fase 1 -> ...) con heredarEstado para que
     * cartasDebajo quede igual que en la partida original.
     */
    private Pokemon reconstruirPokemon(StringTokenizer tokenizer)
            throws PersistenciaException {

        String nombrePokemon = tokenizer.nextToken();
        int vida = entero(tokenizer.nextToken());
        int turnoEnJuego = entero(tokenizer.nextToken());

        int cantidadEnergias = entero(tokenizer.nextToken());
        List<String> energias = new ArrayList<>();
        for (int i = 0; i < cantidadEnergias; i++) {
            energias.add(tokenizer.nextToken());
        }

        int cantidadDebajo = entero(tokenizer.nextToken());
        Pokemon anterior = null;
        for (int i = 0; i < cantidadDebajo; i++) {
            Pokemon p = FabricaCartas.crearPokemon(tokenizer.nextToken());
            if (anterior != null) {
                p.heredarEstado(anterior);
            }
            anterior = p;
        }

        Pokemon pokemon = FabricaCartas.crearPokemon(nombrePokemon);
        if (anterior != null) {
            pokemon.heredarEstado(anterior);
        }

        for (String energia : energias) {
            pokemon.adjuntarEnergia(energia);
        }

        if (vida > pokemon.getPuntosSaludMaximos()) {
            throw new PersistenciaException(
                    "Vida inválida para " + nombrePokemon + ": " + vida);
        }

        int diferencia = pokemon.getPuntosSalud() - vida;
        if (diferencia > 0) {
            pokemon.recibirDanio(diferencia);
        } else if (diferencia < 0) {
            pokemon.curar(-diferencia);
        }

        pokemon.setTurnoEnJuego(turnoEnJuego);

        return pokemon;
    }

    /**
     * El mazo se guardó con la cima primero y agregarCarta apila en la cima,
     * así que se agrega de la última carta a la primera.
     */
    private void armarMazo(Bloque bloque) throws AccionNoPermitidaException {
        for (int i = bloque.mazo.size() - 1; i >= 0; i--) {
            bloque.jugador.getMazo().agregarCarta(bloque.mazo.get(i));
        }
    }

    /** Turbo Velocidad siempre afecta al Pokémon activo. */
    private void restaurarTurbo(Bloque bloque)
            throws AccionNoPermitidaException {

        Jugador jugador = bloque.jugador;

        if (bloque.turbo && jugador.getPokemonActivo() != null) {
            Objeto turbo = new Objeto("Turbo Velocidad");
            turbo.activarEfecto(jugador, null);
            jugador.setTurboVelocidadUsada(turbo);
        }
    }

    // ------------------------------------------------------------------
    // Utilidades
    // ------------------------------------------------------------------

    private int entero(String texto) throws PersistenciaException {
        try {
            int valor = Integer.parseInt(texto.trim());
            if (valor < 0) {
                throw new PersistenciaException(
                        "Número negativo no permitido: " + texto);
            }
            return valor;
        } catch (NumberFormatException e) {
            throw new PersistenciaException("Número inválido: " + texto);
        }
    }

    private boolean booleano(String texto) throws PersistenciaException {
        if (texto.equals("true")) {
            return true;
        }
        if (texto.equals("false")) {
            return false;
        }
        throw new PersistenciaException("Valor booleano inválido: " + texto);
    }

    private String limpiar(String texto) {
        if (texto == null || texto.trim().isEmpty()) {
            return "Sin nombre";
        }
        return texto.replace(",", " ").trim();
    }
}
