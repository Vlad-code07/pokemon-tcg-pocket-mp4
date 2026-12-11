
package pokemontcg.modelo.excepciones;

public class CartaNoEncontradaException extends Exception {

    public CartaNoEncontradaException() {
        super("No se encontró la carta solicitada.");
    }

    public CartaNoEncontradaException(String mensaje) {
        super(mensaje);
    }
}
