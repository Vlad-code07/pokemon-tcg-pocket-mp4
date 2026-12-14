package pokemontcg.modelo.persistencia;

import java.io.FileNotFoundException;
import java.io.IOException;
import java.io.RandomAccessFile;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.NoSuchElementException;
import java.util.StringTokenizer;

import pokemontcg.modelo.cartas.Carta;
import pokemontcg.modelo.combate.Mazo;
import pokemontcg.modelo.excepciones.AccionNoPermitidaException;
import pokemontcg.modelo.excepciones.MazoInvalidoException;
import pokemontcg.modelo.excepciones.PersistenciaException;
import pokemontcg.modelo.reglas.ValidacionMazo;

/**
 * Guarda y carga un mazo en un archivo de texto.
 *
 * Formato (separado por comas, una carta por línea):
 *   MAZO,Mazo Electrico
 *   POKEMON,Pikachu
 *   EVOLUCION,Raichu
 *   ENTRENADOR,Poción
 */
public class GestorMazosArchivo {

    private String nombre; // ruta del archivo

    public GestorMazosArchivo(String nombre) {
        this.nombre = nombre;
    }

    public void guardarMazo(String nombreMazo, Mazo mazo)
            throws PersistenciaException {

        if (mazo == null) {
            throw new PersistenciaException("No hay un mazo para guardar.");
        }

        try (RandomAccessFile archivo = new RandomAccessFile(nombre, "rw")) {
            archivo.setLength(0); // empezar el archivo desde cero
            archivo.seek(archivo.length());

            archivo.writeBytes("MAZO," + limpiar(nombreMazo) + "\n");

            for (Carta carta : mazo.getCartas()) {
                archivo.writeBytes(FabricaCartas.tipoDe(carta) + ","
                        + limpiar(carta.getNombre()) + "\n");
            }

        } catch (FileNotFoundException e) {
            throw new PersistenciaException(
                    "No se pudo abrir el archivo: " + nombre);
        } catch (IOException e) {
            throw new PersistenciaException(
                    "Error al escribir el archivo: " + nombre);
        }
    }

    public Mazo cargarMazo() throws PersistenciaException {

        Mazo mazo = leerMazo();

        try {
            ValidacionMazo.validarMazo(mazo);
        } catch (MazoInvalidoException e) {
            throw new PersistenciaException(
                    "El mazo guardado no es válido: " + e.getMessage());
        }

        return mazo;
    }

    /**
     * Carga un mazo que puede tener menos de 20 cartas (por ejemplo, el mazo
     * de robo guardado en plena partida). Solo comprueba que no esté vacío,
     * que no pase de 20 cartas y que no tenga más de 2 copias de una carta.
     */
    public Mazo cargarMazoParcial() throws PersistenciaException {

        Mazo mazo = leerMazo();

        if (mazo.estaVacio()) {
            throw new PersistenciaException(
                    "El mazo del archivo no tiene cartas.");
        }

        if (mazo.getCantidadCartas() > 20) {
            throw new PersistenciaException(
                    "El mazo del archivo tiene más de 20 cartas.");
        }

        Map<String, Integer> copias = new HashMap<>();
        for (Carta carta : mazo.getCartas()) {
            int total = copias.getOrDefault(carta.getNombre(), 0) + 1;
            if (total > 2) {
                throw new PersistenciaException(
                        "El mazo del archivo tiene más de 2 copias de "
                                + carta.getNombre() + ".");
            }
            copias.put(carta.getNombre(), total);
        }

        return mazo;
    }

    // Lee el archivo y arma el mazo (la cima queda igual que al guardar)
    private Mazo leerMazo() throws PersistenciaException {

        Mazo mazo = new Mazo();
        List<Carta> cartasLeidas = new ArrayList<>();
        int numeroLinea = 1;

        try (RandomAccessFile archivo = new RandomAccessFile(nombre, "r")) {

            String lineaActual = archivo.readLine();

            if (lineaActual == null || !lineaActual.startsWith("MAZO,")) {
                throw new PersistenciaException(
                        "El archivo no es un archivo de mazo válido.");
            }

            lineaActual = archivo.readLine();

            while (lineaActual != null) {
                numeroLinea++;

                if (!lineaActual.trim().isEmpty()) {
                    StringTokenizer tokenizer =
                            new StringTokenizer(lineaActual, ",");

                    String tipo = tokenizer.nextToken();
                    String nombreCarta = tokenizer.nextToken();

                    cartasLeidas.add(
                            FabricaCartas.crearCarta(tipo, nombreCarta));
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
        } catch (RuntimeException e) {
            throw new PersistenciaException(
                    "Línea " + numeroLinea + ": el archivo está dañado.");
        }

        // Se guardó con la cima primero y agregarCarta apila en la cima:
        // se agregan de la última a la primera para conservar el orden.
        try {
            for (int i = cartasLeidas.size() - 1; i >= 0; i--) {
                mazo.agregarCarta(cartasLeidas.get(i));
            }
        } catch (AccionNoPermitidaException e) {
            throw new PersistenciaException(e.getMessage());
        }

        return mazo;
    }

    private String limpiar(String texto) {
        if (texto == null || texto.trim().isEmpty()) {
            return "Sin nombre";
        }
        return texto.replace(",", " ").trim();
    }
}
