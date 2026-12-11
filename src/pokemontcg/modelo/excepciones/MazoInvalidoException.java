
package pokemontcg.modelo.excepciones;

public class MazoInvalidoException extends Exception {

    public MazoInvalidoException() {
        super("El mazo no es válido.");
    }

    public MazoInvalidoException(String mensaje) {
        super(mensaje);
    }
}
