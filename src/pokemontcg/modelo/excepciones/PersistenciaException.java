
package pokemontcg.modelo.excepciones;

public class PersistenciaException extends Exception {

    public PersistenciaException() {
        super("Ocurrió un error al guardar o cargar los datos.");
    }

    public PersistenciaException(String mensaje) {
        super(mensaje);
    }
}
