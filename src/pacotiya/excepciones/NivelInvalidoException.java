package pacotiya.excepciones;

public class NivelInvalidoException extends Exception {

    private static final long serialVersionUID = 1L;

    public NivelInvalidoException(String mensaje) {
        super(mensaje);
    }

    public NivelInvalidoException(String mensaje, Throwable causa) {
        super(mensaje, causa);
    }
}
