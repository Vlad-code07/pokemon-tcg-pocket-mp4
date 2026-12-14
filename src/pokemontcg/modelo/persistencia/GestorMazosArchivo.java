package pokemontcg.modelo.persistencia;

import java.io.FileNotFoundException;
import java.io.IOException;
import java.io.RandomAccessFile;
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

        Mazo mazo = new Mazo();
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

                    mazo.agregarCarta(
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
        } catch (AccionNoPermitidaException e) {
            throw new PersistenciaException(
                    "Línea " + numeroLinea + ": " + e.getMessage());
        }

        try {
            ValidacionMazo.validarMazo(mazo);
        } catch (MazoInvalidoException e) {
            throw new PersistenciaException(
                    "El mazo guardado no es válido: " + e.getMessage());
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
