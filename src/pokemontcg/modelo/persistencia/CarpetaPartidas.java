package pokemontcg.modelo.persistencia;

import java.io.File;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import pokemontcg.modelo.excepciones.PersistenciaException;

/**
 * Administra la carpeta donde se guardan las partidas automáticamente.
 * Los archivos se llaman "Partida 1.txt", "Partida 2.txt", ...
 * El jugador no elige dónde guardar: siempre se usa esta carpeta.
 */
public class CarpetaPartidas {

    public static final String CARPETA_POR_DEFECTO = "partidas";

    private static final String PREFIJO = "Partida ";
    private static final String EXTENSION = ".txt";
    private static final Pattern PATRON = Pattern.compile("Partida (\\d+)\\.txt");

    private final File carpeta;

    public CarpetaPartidas() {
        this(CARPETA_POR_DEFECTO);
    }

    public CarpetaPartidas(String ruta) {
        this.carpeta = new File(ruta);
    }

    /**
     * Devuelve el archivo para la próxima partida: el número más alto
     * existente + 1. Crea la carpeta si no existe.
     */
    public File siguienteArchivo() throws PersistenciaException {

        if (!carpeta.exists() && !carpeta.mkdirs()) {
            throw new PersistenciaException(
                    "No se pudo crear la carpeta de partidas: "
                            + carpeta.getAbsolutePath());
        }

        int mayor = 0;
        for (File archivo : listarPartidas()) {
            mayor = Math.max(mayor, numero(archivo));
        }

        return new File(carpeta, PREFIJO + (mayor + 1) + EXTENSION);
    }

    /** Partidas guardadas, ordenadas por número (Partida 2 antes que Partida 10). */
    public List<File> listarPartidas() {

        List<File> partidas = new ArrayList<>();
        File[] archivos = carpeta.listFiles();

        if (archivos != null) {
            for (File archivo : archivos) {
                if (archivo.isFile()
                        && PATRON.matcher(archivo.getName()).matches()) {
                    partidas.add(archivo);
                }
            }
        }

        partidas.sort(Comparator.comparingInt(CarpetaPartidas::numero));
        return partidas;
    }

    public File getCarpeta() {
        return carpeta;
    }

    /** Número de una partida: "Partida 3.txt" -> 3 (0 si no coincide). */
    public static int numero(File archivo) {
        Matcher m = PATRON.matcher(archivo.getName());
        return m.matches() ? Integer.parseInt(m.group(1)) : 0;
    }

    /** Nombre para mostrar: "Partida 3.txt" -> "Partida 3". */
    public static String nombreVisible(File archivo) {
        return PREFIJO + numero(archivo);
    }
}
