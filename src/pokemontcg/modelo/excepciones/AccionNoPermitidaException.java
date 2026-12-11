
package pokemontcg.modelo.excepciones;

public class AccionNoPermitidaException extends Exception {

    public AccionNoPermitidaException() {
        super("La acción no está permitida.");
    }

    public AccionNoPermitidaException(String mensaje) {
        super(mensaje);
    }
}
