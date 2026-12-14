package pokemontcg.controlador;

import java.io.File;
import java.util.ArrayList;
import java.util.LinkedList;
import java.util.List;
import java.util.Queue;

import pokemontcg.modelo.cartas.Ataque;
import pokemontcg.modelo.cartas.Carta;
import pokemontcg.modelo.cartas.Entrenador;
import pokemontcg.modelo.cartas.Pokemon;
import pokemontcg.modelo.cartas.PokemonEvolucion;
import pokemontcg.modelo.cartas.Soporte;
import pokemontcg.modelo.combate.Jugador;
import pokemontcg.modelo.combate.Mazo;
import pokemontcg.modelo.excepciones.AccionNoPermitidaException;
import pokemontcg.modelo.excepciones.CartaNoEncontradaException;
import pokemontcg.modelo.excepciones.MazoInvalidoException;
import pokemontcg.modelo.excepciones.PersistenciaException;
import pokemontcg.modelo.persistencia.CarpetaMazos;
import pokemontcg.modelo.persistencia.CarpetaPartidas;
import pokemontcg.modelo.persistencia.EstadoPartida;
import pokemontcg.modelo.persistencia.GestorMazosArchivo;
import pokemontcg.modelo.persistencia.GestorPartidaArchivo;
import pokemontcg.modelo.reglas.ReglaCombate;
import pokemontcg.modelo.reglas.ReglaEvolucion;
import pokemontcg.modelo.reglas.ValidacionMazo;
import pokemontcg.vista.VistaJuego;

public class ControladorJuego {

    private VistaJuego vista;
    private Jugador jugadorActual;
    private Jugador rival;
    private int numeroTurno;
    private boolean juegoActivo;
    private boolean partidaCargada;
    private Queue<String> historialAccionesTurno;


    public ControladorJuego(VistaJuego vista, Jugador jugador1, Jugador jugador2) {
        this.vista = vista;
        this.jugadorActual = jugador1;
        this.rival = jugador2;
        this.numeroTurno = 1;
        this.juegoActivo = true;
        this.historialAccionesTurno = new LinkedList<>();
    }

    private void registrarAccionTurno(String descripcion) {
        historialAccionesTurno.offer("[Turno " + numeroTurno + " - " + jugadorActual.getNombre() + "] " + descripcion);
    }

    public Queue<String> getHistorialAccionesTurno() {
        return new LinkedList<>(historialAccionesTurno);
    }

    public String consumirSiguienteAccionHistorial() {
        return historialAccionesTurno.poll();
    }

    public boolean iniciarPartida() {

        // Si la partida se cargó desde archivo, no se reparten manos de nuevo
        if (partidaCargada) {
            partidaCargada = false;
            vista.mostrarEstadoCampo(jugadorActual, rival, numeroTurno);
            return true;
        }

        try {
            // Validar los mazos de ambos jugadores
            ValidacionMazo.validarMazo(jugadorActual.getMazo());
            ValidacionMazo.validarMazo(rival.getMazo());

            // Mezclar los mazos
            jugadorActual.getMazo().barajar();
            rival.getMazo().barajar();

            // Repartir las manos iniciales
            ValidacionMazo.repartirManoInicial(jugadorActual);
            ValidacionMazo.repartirManoInicial(rival);

            // Elegir los Pokémon activos
            if (!elegirPokemonActivo(jugadorActual)) {
                return false;
            }

            if (!elegirPokemonActivo(rival)) {
                return false;
            }

            // Agregar energía inicial
            jugadorActual.agregarEnergiaZona();
            rival.agregarEnergiaZona();

            // El jugador inicial roba una carta
            jugadorActual.robarCarta();

            String msgRobo = jugadorActual.getNombre() + " robó una carta al comenzar su turno.";
            registrarAccionTurno("Robó carta inicial de turno");
            vista.mostrarMensaje(msgRobo);

            vista.mostrarEstadoCampo(
                    jugadorActual, rival, numeroTurno);

            return true;

        } catch (MazoInvalidoException e) {
            vista.mostrarError(e.getMessage());
            return false;

        } catch (AccionNoPermitidaException e) {
            vista.mostrarError(e.getMessage());
            return false;
        }
    }

    private boolean elegirPokemonActivo(Jugador jugador) {

        List<Carta> cartas = jugador.getMano().getCartas();
        List<Pokemon> pokemonDisponibles = new ArrayList<>();

        // Buscar los Pokémon básicos que tiene el jugador en su mano.
        for (Carta carta : cartas) {
            if (carta instanceof Pokemon) {
                Pokemon pokemon = (Pokemon) carta;

                if (pokemon.esBasico()) {
                    pokemonDisponibles.add(pokemon);
                }
            }
        }

        // Comprobar que tenga al menos un Pokémon básico.
        if (pokemonDisponibles.isEmpty()) {
            vista.mostrarError(
                    jugador.getNombre() + " no tiene Pokémon Básicos en su mano.");
            return false;
        }

        // Pedirle a la vista que permita elegir el Pokémon.
        Pokemon elegido = vista.pedirPokemonActivoInicial(
                jugador, pokemonDisponibles);

        if (elegido == null) {
            vista.mostrarError("Debes seleccionar un Pokémon activo.");
            return false;
        }

        // Asignar el Pokémon elegido como activo.
        jugador.setPokemonActivo(elegido);

        // Retirar el Pokémon de la mano.
        for (int i = 0; i < cartas.size(); i++) {
            if (cartas.get(i) == elegido) {
                try {
                    jugador.getMano().removerCarta(i);
                } catch (AccionNoPermitidaException e) {
                    vista.mostrarError(e.getMessage());
                    return false;
                }
                break;
            }
        }

        vista.mostrarMensaje(
                jugador.getNombre() + " eligió a " + elegido.getNombre()
                        + " como Pokémon activo.");

        return true;
    }

    private void colocarPokemonEnBanco() {

        List<Carta> cartas = jugadorActual.getMano().getCartas();

        if (cartas.isEmpty()) {
            vista.mostrarError("No tienes cartas en la mano.");
            return;
        }

        int indice = vista.pedirIndiceCartaMano(jugadorActual, cartas);

        if (indice < 0 || indice >= cartas.size()) {
            return;
        }

        Carta carta = cartas.get(indice);

        if (!(carta instanceof Pokemon)) {
            vista.mostrarError("La carta seleccionada no es un Pokémon.");
            return;
        }

        Pokemon pokemon = (Pokemon) carta;

        if (!pokemon.esBasico()) {
            vista.mostrarError("Solo puedes colocar Pokémon Básicos.");
            return;
        }

        if (jugadorActual.getPokemonActivo() == null) {
            vista.mostrarError("Primero necesitas un Pokémon activo.");
            return;
        }

        boolean agregado = jugadorActual.getBanco()
                .agregarDesdeMano(pokemon, numeroTurno);

        if (agregado) {
            try {
                jugadorActual.getMano().removerCarta(indice);
            } catch (AccionNoPermitidaException e) {
                vista.mostrarError(e.getMessage());
                return;
            }

            vista.mostrarMensaje(
                    jugadorActual.getNombre() + " colocó a "
                            + pokemon.getNombre() + " en el banco.");

        } else {
            vista.mostrarError("No puedes colocar más Pokémon en el banco.");
        }
    }

    private void adjuntarEnergia() {

        if (jugadorActual.isEnergiaAdjuntadaEsteTurno()) {
            vista.mostrarError("Ya adjuntaste una energía durante este turno.");
            return;
        }

        if (jugadorActual.getZonaEnergia() <= 0) {
            vista.mostrarError("No tienes energía disponible.");
            return;
        }

        List<Pokemon> disponibles = new ArrayList<>();

        if (jugadorActual.getPokemonActivo() != null) {
            disponibles.add(jugadorActual.getPokemonActivo());
        }

        disponibles.addAll(jugadorActual.getBanco().getPokemones());

        if (disponibles.isEmpty()) {
            vista.mostrarError("No tienes Pokémon disponibles.");
            return;
        }

        Pokemon objetivo = vista.pedirObjetivoEnergia(
                jugadorActual, disponibles);

        if (objetivo == null) {
            return;
        }

        objetivo.adjuntarEnergia(objetivo.getTipo());
        jugadorActual.gastarEnergiaZona();
        jugadorActual.setEnergiaAdjuntadaEsteTurno(true);

        vista.mostrarMensaje(
                jugadorActual.getNombre() + " adjuntó energía a "
                        + objetivo.getNombre());
    }

    private void realizarAtaque() {

        Pokemon atacante = jugadorActual.getPokemonActivo();
        Pokemon objetivo = rival.getPokemonActivo();

        if (atacante == null || objetivo == null) {
            vista.mostrarError("No hay Pokémon disponibles para combatir.");
            return;
        }

        List<Ataque> ataques = atacante.getAtaques();

        if (ataques.isEmpty()) {
            vista.mostrarError("Este Pokémon no tiene ataques disponibles.");
            return;
        }

        Ataque ataqueElegido = vista.pedirAtaque(atacante, ataques);

        if (ataqueElegido == null) {
            return;
        }

        ReglaCombate reglas = new ReglaCombate();

        if (!reglas.puedeAtacar(atacante, ataqueElegido)) {
            vista.mostrarError(
                    "No tienes suficientes energías para realizar este ataque.");
            return;
        }

        try {
            reglas.atacar(
                    jugadorActual,
                    objetivo,
                    ataqueElegido,
                    rival,
                    vista::mostrarMensaje);

        } catch (AccionNoPermitidaException e) {
            vista.mostrarError(e.getMessage());
            return;
        }

        if (objetivo.estaDebilitado()) {

            rival.setPokemonActivo(null);

            if (!rival.getBanco().estaVacio()) {
                Pokemon siguiente = rival.getBanco().retirarPokemon(0);
                rival.setPokemonActivo(siguiente);

                vista.mostrarMensaje(
                        rival.getNombre() + " ahora tiene a "
                                + siguiente.getNombre() + " como Pokémon activo.");
            }
        }

        if (reglas.verificarGanador(jugadorActual, rival)) {

            String condicionVictoria = jugadorActual.getPuntosPremio() >= 3
                    ? "¡Consiguió 3 puntos de premio!"
                    : "¡Su rival ya no puede continuar la partida!";

            vista.anunciarGanador(jugadorActual, condicionVictoria);

            juegoActivo = false;
        }
    }

    private void evolucionarPokemon() {

        List<PokemonEvolucion> evoluciones = new ArrayList<>();

        for (Carta carta : jugadorActual.getMano().getCartas()) {
            if (carta instanceof PokemonEvolucion) {
                evoluciones.add((PokemonEvolucion) carta);
            }
        }

        if (evoluciones.isEmpty()) {
            vista.mostrarError("No tienes cartas de evolución en tu mano.");
            return;
        }

        PokemonEvolucion cartaElegida = vista.pedirCartaEvolucion(evoluciones);

        if (cartaElegida == null) {
            return;
        }

        List<Pokemon> objetivos = new ArrayList<>();

        if (jugadorActual.getPokemonActivo() != null) {
            objetivos.add(jugadorActual.getPokemonActivo());
        }

        objetivos.addAll(jugadorActual.getBanco().getPokemones());

        if (objetivos.isEmpty()) {
            vista.mostrarError("No tienes Pokémon en juego para evolucionar.");
            return;
        }

        Pokemon objetivo = vista.pedirPokemonAEvolucionar(
                jugadorActual, objetivos);

        if (objetivo == null) {
            return;
        }

        ReglaEvolucion reglas = new ReglaEvolucion();

        String error;

        try {
            error = reglas.evolucionarPokemon(
                    jugadorActual, objetivo, cartaElegida, numeroTurno);

        } catch (AccionNoPermitidaException e) {
            vista.mostrarError(e.getMessage());
            return;

        } catch (CartaNoEncontradaException e) {
            vista.mostrarError(e.getMessage());
            return;
        }

        if (error != null) {
            vista.mostrarError(error);
            return;
        }

        vista.mostrarMensaje(
                objetivo.getNombre() + " evolucionó a "
                        + cartaElegida.getNombre() + ".");
    }

    private void jugarEntrenador() {

        List<Carta> cartas = jugadorActual.getMano().getCartas();

        if (cartas.isEmpty()) {
            vista.mostrarError("No tienes cartas en la mano.");
            return;
        }

        int indice = vista.pedirIndiceCartaMano(jugadorActual, cartas);

        if (indice < 0 || indice >= cartas.size()) {
            return;
        }

        Carta carta = cartas.get(indice);

        if (!(carta instanceof Entrenador)) {
            vista.mostrarError("La carta seleccionada no es de Entrenador.");
            return;
        }

        Entrenador entrenador = (Entrenador) carta;

        if (entrenador instanceof Soporte
                && jugadorActual.isSoporteUsadoEsteTurno()) {
            vista.mostrarError("Ya utilizaste una carta de soporte este turno.");
            return;
        }

        Pokemon objetivo = null;

        if (entrenador.getNombre().equals("Misty")) {

            List<Pokemon> opciones = new ArrayList<>();

            Pokemon activo = jugadorActual.getPokemonActivo();

            if (activo != null && activo.getTipo().equalsIgnoreCase("Agua")) {
                opciones.add(activo);
            }

            for (Pokemon pokemon : jugadorActual.getBanco().getPokemones()) {
                if (pokemon.getTipo().equalsIgnoreCase("Agua")) {
                    opciones.add(pokemon);
                }
            }

            if (opciones.isEmpty()) {
                vista.mostrarError("No tienes Pokémon de tipo Agua para Misty.");
                return;
            }

            objetivo = vista.pedirObjetivoEntrenador("Misty", opciones);

            if (objetivo == null) {
                return;
            }
        }

        ReglaCombate reglas = new ReglaCombate();

        String error;

        try {
            error = reglas.jugarEntrenador(
                    jugadorActual, indice, objetivo);
        } catch (AccionNoPermitidaException e) {
            vista.mostrarError(e.getMessage());
            return;
        }

        if (error != null) {
            vista.mostrarError(error);
            return;
        }
        vista.mostrarMensaje(
                jugadorActual.getNombre() + " utilizó " + entrenador.getNombre());

        vista.mostrarEstadoCampo(jugadorActual, rival, numeroTurno);
    }

    private void retirarPokemon() {

        List<Pokemon> banco = jugadorActual.getBanco().getPokemones();

        if (banco.isEmpty()) {
            vista.mostrarError(
                    "No tienes Pokémon en el banco para reemplazar al activo.");
            return;
        }

        int indice = vista.pedirIndiceBancoRetirada(banco);

        if (indice < 0 || indice >= banco.size()) {
            return;
        }

        ReglaCombate reglas = new ReglaCombate();

        try {
            reglas.retirarPokemon(
                    jugadorActual, indice, vista::mostrarMensaje);

        } catch (AccionNoPermitidaException e) {
            vista.mostrarError(e.getMessage());
            return;
        }
    }

    private void ejecutarAccion() {

        int accion = vista.pedirAccion(jugadorActual);

        switch (accion) {

            case 1:
                adjuntarEnergia();
                break;

            case 2:
                jugarEntrenador();
                break;

            case 3:
                colocarPokemonEnBanco();
                break;

            case 4:
                retirarPokemon();
                break;

            case 5:
                realizarAtaque();
                break;

            case 6:
                evolucionarPokemon();
                break;

            case 7:
                cambiarTurno();
                break;

            case 8:
                gestionarArchivos();
                break;

            default:
                vista.mostrarError("Selecciona una acción válida.");
                break;
        }

        vista.mostrarEstadoCampo(jugadorActual, rival, numeroTurno);
    }

    private void cambiarTurno() {

        Jugador anterior = jugadorActual;

        vista.mostrarMensaje(anterior.getNombre() + " pasó su turno.");

        jugadorActual = rival;
        rival = anterior;

        numeroTurno++;

        jugadorActual.iniciarNuevoTurno();

        vista.mostrarMensaje("--- Turno " + numeroTurno + ": "
                + jugadorActual.getNombre() + " ---");

        try {
            jugadorActual.robarCarta();
            vista.mostrarMensaje(jugadorActual.getNombre()
                    + " robó una carta y recibió 1 energía de zona.");
        } catch (AccionNoPermitidaException e) {
            vista.mostrarError(e.getMessage());
            return;
        }

        vista.notificarCambioTurno(jugadorActual);
    }

    public boolean prepararPartida() {
        return iniciarPartida();
    }

    public boolean ejecutarSiguienteAccion() {

        if (!juegoActivo) {
            return false;
        }

        if (jugadorActual.getMazo().estaVacio()) {

            vista.mostrarMensaje(
                    jugadorActual.getNombre()
                            + " no tiene cartas para robar.");

            vista.anunciarGanador(
                    rival,
                    "El rival se quedó sin cartas en su mazo.");

            juegoActivo = false;
            return false;
        }

        ejecutarAccion();
        return juegoActivo;
    }

    public void jugar() {

        if (!prepararPartida()) {
            return;
        }

        while (juegoActivo) {
            ejecutarSiguienteAccion();
        }
    }

    // ------------------------------------------------------------------
    // Persistencia (las vistas solo llaman a estos métodos).
    // Todos atrapan PersistenciaException y avisan con un mensaje claro:
    // un archivo inexistente o dañado nunca cierra el programa.
    // ------------------------------------------------------------------

    // Menú de archivos de la vista: guardar/cargar partida y guardar/cargar mazo
    private void gestionarArchivos() {

        switch (vista.pedirOpcionArchivos()) {
            case 1:
                guardarPartidaAutomatica();
                break;
            case 2:
                cargarPartidaDeLista();
                break;
            case 3:
                guardarMazoActual();
                break;
            case 4:
                cargarMazoDeLista();
                break;
            default:
                break; // volver al turno
        }
    }

    // ---------------------------- Partidas ----------------------------

    public boolean guardarPartida(String ruta) {

        try {
            new GestorPartidaArchivo(ruta).guardarPartida(
                    jugadorActual, rival, numeroTurno);

            vista.mostrarMensaje("Partida guardada en " + ruta);
            return true;

        } catch (PersistenciaException e) {
            vista.mostrarError(e.getMessage());
            return false;
        } catch (RuntimeException e) {
            vista.mostrarError("No se pudo guardar la partida.");
            return false;
        }
    }

    // Guarda en la carpeta de partidas como "Partida N" (sin elegir ruta)
    public boolean guardarPartidaAutomatica() {

        try {
            File archivo = new CarpetaPartidas().siguienteArchivo();

            new GestorPartidaArchivo(archivo.getPath()).guardarPartida(
                    jugadorActual, rival, numeroTurno);

            vista.mostrarMensaje("Partida guardada como \""
                    + CarpetaPartidas.nombreVisible(archivo) + "\" en: "
                    + archivo.getAbsolutePath());
            return true;

        } catch (PersistenciaException e) {
            vista.mostrarError(e.getMessage());
            return false;
        } catch (RuntimeException e) {
            vista.mostrarError("No se pudo guardar la partida.");
            return false;
        }
    }

    // Carga la partida de un archivo. Si falla, la partida actual no cambia.
    public boolean cargarPartida(String ruta) {

        try {
            EstadoPartida estado = new GestorPartidaArchivo(ruta).cargarPartida();

            restaurarPartida(estado);

            vista.mostrarMensaje("Partida cargada desde " + ruta);
            return true;

        } catch (PersistenciaException e) {
            vista.mostrarError(e.getMessage());
            return false;
        } catch (RuntimeException e) {
            vista.mostrarError("No se pudo cargar la partida: el archivo está dañado.");
            return false;
        }
    }

    // Muestra las partidas guardadas, deja elegir una y la carga
    public boolean cargarPartidaDeLista() {

        CarpetaPartidas carpeta = new CarpetaPartidas();
        List<File> partidas = carpeta.listarPartidas();

        if (partidas.isEmpty()) {
            vista.mostrarError("No hay partidas guardadas en: "
                    + carpeta.getCarpeta().getAbsolutePath());
            return false;
        }

        File archivo = vista.elegirArchivo("Partidas guardadas", partidas);

        if (archivo == null) {
            vista.mostrarMensaje("Carga cancelada.");
            return false;
        }

        return cargarPartida(archivo.getPath());
    }

    // Usa un estado ya leído del archivo (lo usa la ventana de inicio)
    public void restaurarPartida(EstadoPartida estado) {
        this.jugadorActual = estado.getJugadorActual();
        this.rival = estado.getRival();
        this.numeroTurno = estado.getNumeroTurno();
        this.juegoActivo = true;
        this.partidaCargada = true;
    }

    // ----------------------------- Mazos ------------------------------

    // Guarda el mazo (cartas por robar) del jugador actual como "Mazo N"
    public boolean guardarMazoActual() {

        try {
            File archivo = new CarpetaMazos().siguienteArchivo();

            new GestorMazosArchivo(archivo.getPath()).guardarMazo(
                    "Mazo de " + jugadorActual.getNombre(),
                    jugadorActual.getMazo());

            vista.mostrarMensaje("Mazo guardado como \""
                    + CarpetaMazos.nombreVisible(archivo) + "\" en: "
                    + archivo.getAbsolutePath());
            return true;

        } catch (PersistenciaException e) {
            vista.mostrarError(e.getMessage());
            return false;
        } catch (RuntimeException e) {
            vista.mostrarError("No se pudo guardar el mazo.");
            return false;
        }
    }

    // Reemplaza el mazo del jugador actual por el de un archivo.
    // Si falla, el mazo actual no cambia.
    public boolean cargarMazoActual(String ruta) {

        try {
            Mazo cargado = new GestorMazosArchivo(ruta).cargarMazoParcial();
            List<Carta> cartas = cargado.getCartas(); // cima primero

            Mazo actual = jugadorActual.getMazo();
            while (!actual.estaVacio()) {
                actual.robarCarta();
            }
            for (int i = cartas.size() - 1; i >= 0; i--) {
                actual.agregarCarta(cartas.get(i));
            }

            vista.mostrarMensaje("Mazo cargado desde " + ruta + " ("
                    + cartas.size() + " cartas).");
            return true;

        } catch (PersistenciaException e) {
            vista.mostrarError(e.getMessage());
            return false;
        } catch (AccionNoPermitidaException e) {
            vista.mostrarError(e.getMessage());
            return false;
        } catch (RuntimeException e) {
            vista.mostrarError("No se pudo cargar el mazo: el archivo está dañado.");
            return false;
        }
    }

    // Muestra los mazos guardados, deja elegir uno y lo carga
    public boolean cargarMazoDeLista() {

        CarpetaMazos carpeta = new CarpetaMazos();
        List<File> mazos = carpeta.listarMazos();

        if (mazos.isEmpty()) {
            vista.mostrarError("No hay mazos guardados en: "
                    + carpeta.getCarpeta().getAbsolutePath());
            return false;
        }

        File archivo = vista.elegirArchivo("Mazos guardados", mazos);

        if (archivo == null) {
            vista.mostrarMensaje("Carga cancelada.");
            return false;
        }

        return cargarMazoActual(archivo.getPath());
    }
}
