package cl.saludsur.excepciones;


public class AccesoDatosException extends SaludSurException {
    public AccesoDatosException(String mensaje, Throwable causa) {
        super(mensaje, causa);
    }
}
