package pokemontcg.vista.gui;

import javax.swing.*;
import javax.swing.filechooser.FileNameExtensionFilter;
import java.awt.*;
import java.io.File;

import pokemontcg.modelo.combate.Jugador;
import pokemontcg.modelo.combate.Mazo;
import pokemontcg.modelo.datos.CatalogoMazos;
import pokemontcg.controlador.ControladorJuego;
import pokemontcg.modelo.excepciones.AccionNoPermitidaException;

public class VentanaInicio extends JFrame {

    // Campos para escribir los nombres de los jugadores
    private JTextField campoNombreJugador1;
    private JTextField campoNombreJugador2;

    // Listas para seleccionar los mazos
    private JComboBox<String> selectorMazoJugador1;
    private JComboBox<String> selectorMazoJugador2;

    // Mazos reales seleccionados por los jugadores
    private Mazo mazoJugador1;
    private Mazo mazoJugador2;

    // Archivos seleccionados si el usuario elige cargar mazo externo
    private File archivoMazoJugador1;
    private File archivoMazoJugador2;

    // Botones de acción
    private JButton botonIniciar;
    private JButton botonRetomarPartida;

    public VentanaInicio() {

        // Configuración de la ventana
        setTitle("Pokemon TCG Pocket");
        setSize(550, 400);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setResizable(false);

        // Panel principal
        JPanel panelPrincipal = new JPanel();
        panelPrincipal.setLayout(new BorderLayout(10, 10));
        panelPrincipal.setBorder(
                BorderFactory.createEmptyBorder(20, 25, 20, 25));

        // Título
        JLabel titulo = new JLabel(
                "POKEMON TCG POCKET",
                SwingConstants.CENTER);

        titulo.setFont(new Font("Arial", Font.BOLD, 24));

        panelPrincipal.add(titulo, BorderLayout.NORTH);

        // Panel de datos de los jugadores
        JPanel panelJugadores = new JPanel();
        panelJugadores.setLayout(new GridLayout(4, 2, 10, 15));

        // Jugador 1
        JLabel etiquetaJugador1 = new JLabel("Nombre del jugador 1:");
        campoNombreJugador1 = new JTextField();

        JLabel etiquetaMazo1 = new JLabel("Mazo del jugador 1:");

        String[] mazosDisponibles = {
                "Selecciona un mazo",
                "Mazo Electrico",
                "Mazo Fuego",
                "Mazo Agua",
                "Mazo Mixto"
        };

        selectorMazoJugador1 = new JComboBox<>(mazosDisponibles);

        // Jugador 2
        JLabel etiquetaJugador2 = new JLabel("Nombre del jugador 2:");
        campoNombreJugador2 = new JTextField();

        JLabel etiquetaMazo2 = new JLabel("Mazo del jugador 2:");
        selectorMazoJugador2 = new JComboBox<>(mazosDisponibles);

        // Agregar componentes al panel
        panelJugadores.add(etiquetaJugador1);
        panelJugadores.add(campoNombreJugador1);

        panelJugadores.add(etiquetaMazo1);
        panelJugadores.add(selectorMazoJugador1);

        panelJugadores.add(etiquetaJugador2);
        panelJugadores.add(campoNombreJugador2);

        panelJugadores.add(etiquetaMazo2);
        panelJugadores.add(selectorMazoJugador2);

        panelPrincipal.add(panelJugadores, BorderLayout.CENTER);

        // Panel inferior para los botones
        JPanel panelBotones = new JPanel(new GridLayout(2,1,8,8));

        // Botón para iniciar
        botonIniciar = new JButton("INICIAR PARTIDA");

        botonIniciar.setFont(new Font("Arial", Font.BOLD, 16));

        // Acción del botón
        botonIniciar.addActionListener(e -> validarDatos());

        // Botón para retomar partida
        botonRetomarPartida = new JButton("RETOMAR PARTIDA");

        botonRetomarPartida.setFont(new Font("Arial", Font.BOLD, 16));

        botonRetomarPartida.addActionListener(e -> retomarPartidaGuardada());

        panelBotones.add(botonIniciar);
        panelBotones.add(botonRetomarPartida);

        panelPrincipal.add(panelBotones, BorderLayout.SOUTH);

        // Mostrar la ventana
        add(panelPrincipal);
        setVisible(true);
    }

    // Abre JFileChooser cuando el usuario elige "Cargar mazo desde archivo..."
    private void seleccionarArchivoMazo(JComboBox<String> selector, int numeroJugador) {
        String opcion = (String) selector.getSelectedItem();

        if ("Cargar mazo desde archivo...".equals(opcion)) {
            JFileChooser fileChooser = new JFileChooser();
            fileChooser.setDialogTitle("Seleccionar archivo de mazo - Jugador " + numeroJugador);
            fileChooser.setFileFilter(new FileNameExtensionFilter(
                    "Archivos de mazo (*.txt, *.csv, *.dat, *.json)", "txt", "csv", "dat", "json"));

            int resultado = fileChooser.showOpenDialog(this);
            if (resultado == JFileChooser.APPROVE_OPTION) {
                File archivo = fileChooser.getSelectedFile();
                if (numeroJugador == 1) {
                    archivoMazoJugador1 = archivo;
                } else {
                    archivoMazoJugador2 = archivo;
                }

                String etiquetaArchivo = "Archivo: " + archivo.getName();
                DefaultComboBoxModel<String> modelo = (DefaultComboBoxModel<String>) selector.getModel();
                if (modelo.getIndexOf(etiquetaArchivo) == -1) {
                    modelo.addElement(etiquetaArchivo);
                }
                selector.setSelectedItem(etiquetaArchivo);
            } else {
                selector.setSelectedIndex(0);
                if (numeroJugador == 1) {
                    archivoMazoJugador1 = null;
                } else {
                    archivoMazoJugador2 = null;
                }
            }
        } else if (opcion != null && !opcion.startsWith("Archivo: ")) {
            if (numeroJugador == 1) {
                archivoMazoJugador1 = null;
            } else {
                archivoMazoJugador2 = null;
            }
        }
    }

    // Método para validar los datos ingresados
    private void validarDatos() {

        String nombre1 = campoNombreJugador1.getText().trim();
        String nombre2 = campoNombreJugador2.getText().trim();

        String mazo1 = (String) selectorMazoJugador1.getSelectedItem();
        String mazo2 = (String) selectorMazoJugador2.getSelectedItem();

        // Validar nombres vacíos
        if (nombre1.isEmpty() || nombre2.isEmpty()) {

            JOptionPane.showMessageDialog(
                    this,
                    "Debes escribir el nombre de los dos jugadores.",
                    "Datos incompletos",
                    JOptionPane.WARNING_MESSAGE);

            return;
        }

        // Validar nombres iguales
        if (nombre1.equalsIgnoreCase(nombre2)) {

            JOptionPane.showMessageDialog(
                    this,
                    "Los jugadores deben tener nombres diferentes.",
                    "Nombres no válidos",
                    JOptionPane.WARNING_MESSAGE);

            return;
        }

        // Validar selección de mazos
        if (mazo1 == null || mazo1.equals("Selecciona un mazo")
                || mazo2 == null || mazo2.equals("Selecciona un mazo")) {

            JOptionPane.showMessageDialog(
                    this,
                    "Cada jugador debe seleccionar un mazo.",
                    "Mazos no seleccionados",
                    JOptionPane.WARNING_MESSAGE);

            return;
        }
        // Crear o cargar los mazos reales seleccionados
        try {
            if (archivoMazoJugador1 != null) {
                mazoJugador1 = cargarMazoDesdeArchivo(archivoMazoJugador1);
            } else {
                mazoJugador1 = CatalogoMazos.obtenerMazo(mazo1);
            }

            if (archivoMazoJugador2 != null) {
                mazoJugador2 = cargarMazoDesdeArchivo(archivoMazoJugador2);
            } else {
                mazoJugador2 = CatalogoMazos.obtenerMazo(mazo2);
            }

        } catch (AccionNoPermitidaException e) {
            JOptionPane.showMessageDialog(
                    this,
                    "Error de reglas al validar el mazo: " + e.getMessage(),
                    "Mazo inválido",
                    JOptionPane.WARNING_MESSAGE);
            return;
        } catch (Exception e) {
            JOptionPane.showMessageDialog(
                    this,
                    "Error al leer el archivo de mazo: " + e.getMessage(),
                    "Error de archivo",
                    JOptionPane.ERROR_MESSAGE);
            return;
        }

        if (mazoJugador1 == null || mazoJugador2 == null) {
            return;
        }

        // Crear los jugadores
        Jugador jugador1 = new Jugador(nombre1, mazoJugador1);
        Jugador jugador2 = new Jugador(nombre2, mazoJugador2);

        // Crear el tablero gráfico
        TableroJuego tablero = new TableroJuego(jugador1, jugador2);

        // Crear la vista gráfica
        VistaGUI vista = new VistaGUI(tablero);

        // Crear el controlador con la vista gráfica
        ControladorJuego controlador = new ControladorJuego(
                vista,
                jugador1,
                jugador2);

        // Mostrar el tablero
        tablero.setVisible(true);

        // Cerrar la ventana de inicio
        dispose();

        // Preparar la partida
        if (controlador.prepararPartida()) {

            // Ejecutar las acciones de una en una
            javax.swing.Timer temporizador = new javax.swing.Timer(100, e -> {

                if (controlador.ejecutarSiguienteAccion()) {
                    ((javax.swing.Timer) e.getSource()).restart();
                }

            });

            // El temporizador se ejecuta una sola vez
            temporizador.setRepeats(false);

            temporizador.start();
        }
    }

    private Mazo cargarMazoDesdeArchivo(File archivo) throws Exception {
        if (!archivo.exists() || !archivo.canRead()) {
            throw new java.io.IOException("El archivo seleccioado no existe o no se puede leer: " + archivo.getName());
        }
        // TODO: Reemplazar con la llamada al gestor de persistencia de mazos (ej. PersistenciaMazo.cargar(archivo))
        JOptionPane.showMessageDialog(
            this,
            "Archivo seleccionado: " + archivo.getAbsolutePath()
                + "\n(Conectar aquí con la clase de persistencia de mazos del modelo)",
                "Cargar Mazo desde Archivo",
                JOptionPane.INFORMATION_MESSAGE);
        return null;
    }

    private void retomarPartidaGuardada() {
        JFileChooser fileChooser = new JFileChooser();
        fileChooser.setDialogTitle("Seleccionar partida guardada");
        fileChooser.setFileFilter(new FileNameExtensionFilter(
            "Partidas guardadas (*.sav, *.dat, *.txt, *.json)", "sav", "dat", "txt", "json"));
        
        int resultado = fileChooser.showOpenDialog(this);
        if (resultado == JFileChooser.APPROVE_OPTION) {
            File archivoPartida = fileChooser.getSelectedFile();
            try {
                if (!archivoPartida.exists() || !archivoPartida.canRead()) {
                    throw new java.io.IOException("No se puede leer el archivo de partida: " + archivoPartida.getName());
                }

                //TODO: Reemplazar con la carga real desde el gestor de persistencia de partidas
                // Ejemplo cuando se fusiene persistencia:
                // EstadoPartida estado = PersistenciaPartida.cargar(archivoPartida);
                // TableroJuego tablero = new TableroJuego(estado.getJugador1(), estado.getJugador2());
                // VistaGUI vista = new VistaGUI(tablero);
                // ControladorJuego controlador = new ControladorJuego(vista, estado.getJugador1(), estado.getJugador2());
                // tablero.setVisible(true);
                // dispose();

                JOptionPane.showMessageDialog(
                    this,
                    "Archivo de partida seleccionado: " + archivoPartida.getAbsolutePath()
                            + "\n(Conectar aquí con la clase de persistencia de partidas del modelo)",
                    "Retomar Partida Guardada",
                    JOptionPane.INFORMATION_MESSAGE);

            } catch (Exception e) {
                JOptionPane.showMessageDialog(
                    this,
                    "Error al cargar la partida guardada:\n" + e.getMessage(),
                    "Error de archivo",
                    JOptionPane.ERROR_MESSAGE);

            }
        }
    }    

    // Métodos para obtener los datos de los jugadores
    public String getNombreJugador1() {
        return campoNombreJugador1.getText().trim();
    }

    public String getNombreJugador2() {
        return campoNombreJugador2.getText().trim();
    }

    // Obtener el nombre del mazo seleccionado por cada jugador
    public String getNombreMazoJugador1() {
        return (String) selectorMazoJugador1.getSelectedItem();
    }

    public String getNombreMazoJugador2() {
        return (String) selectorMazoJugador2.getSelectedItem();
    }

    // Método principal para probar la ventana
    public static void main(String[] args) {

        SwingUtilities.invokeLater(() -> {
            new VentanaInicio();
        });
    }

    // Obtener el mazo del jugador 1
    public Mazo getMazoJugador1() {
        return mazoJugador1;
    }

    // Obtener el mazo del jugador 2
    public Mazo getMazoJugador2() {
        return mazoJugador2;
    }
}