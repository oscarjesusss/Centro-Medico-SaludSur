package cl.saludsur.excepciones;


public class SaludSurException extends Exception {
    public SaludSurException(String mensaje) {
        super(mensaje);
    }

    public SaludSurException(String mensaje, Throwable causa) {
        super(mensaje, causa);
    }
}
