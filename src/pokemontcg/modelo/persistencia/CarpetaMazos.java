package pokemontcg.modelo.persistencia;

import java.io.File;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import pokemontcg.modelo.excepciones.PersistenciaException;

/**
 * Administra la carpeta donde se guardan los mazos automáticamente.
 * Los archivos se llaman "Mazo 1.txt", "Mazo 2.txt", ...
 * El jugador no elige dónde guardar: siempre se usa esta carpeta.
 */
public class CarpetaMazos {

    public static final String CARPETA_POR_DEFECTO = "mazos";

    private static final String PREFIJO = "Mazo ";
    private static final String EXTENSION = ".txt";
    private static final Pattern PATRON = Pattern.compile("Mazo (\\d+)\\.txt");

    private final File carpeta;

    public CarpetaMazos() {
        this(CARPETA_POR_DEFECTO);
    }

    public CarpetaMazos(String ruta) {
        this.carpeta = new File(ruta);
    }

    /**
     * Devuelve el archivo para el próximo mazo: el número más alto
     * existente + 1. Crea la carpeta si no existe.
     */
    public File siguienteArchivo() throws PersistenciaException {

        if (!carpeta.exists() && !carpeta.mkdirs()) {
            throw new PersistenciaException(
                    "No se pudo crear la carpeta de mazos: "
                            + carpeta.getAbsolutePath());
        }

        int mayor = 0;
        for (File archivo : listarMazos()) {
            mayor = Math.max(mayor, numero(archivo));
        }

        return new File(carpeta, PREFIJO + (mayor + 1) + EXTENSION);
    }

    /** Mazos guardados, ordenados por número (Mazo 2 antes que Mazo 10). */
    public List<File> listarMazos() {

        List<File> mazos = new ArrayList<>();
        File[] archivos = carpeta.listFiles();

        if (archivos != null) {
            for (File archivo : archivos) {
                if (archivo.isFile()
                        && PATRON.matcher(archivo.getName()).matches()) {
                    mazos.add(archivo);
                }
            }
        }

        mazos.sort(Comparator.comparingInt(CarpetaMazos::numero));
        return mazos;
    }

    public File getCarpeta() {
        return carpeta;
    }

    /** Número de un mazo: "Mazo 3.txt" -> 3 (0 si no coincide). */
    public static int numero(File archivo) {
        Matcher m = PATRON.matcher(archivo.getName());
        return m.matches() ? Integer.parseInt(m.group(1)) : 0;
    }

    /** Nombre para mostrar: "Mazo 3.txt" -> "Mazo 3". */
    public static String nombreVisible(File archivo) {
        return PREFIJO + numero(archivo);
    }
}
