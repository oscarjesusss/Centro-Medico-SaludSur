package cl.saludsur.modelo;

import cl.saludsur.excepciones.DatoInvalidoException;


public enum Estado {
    AGENDADA("Agendada"),
    EN_ESPERA("En espera"),
    EN_ATENCION("En atención"),
    FINALIZADA("Finalizada");

    private final String etiqueta;

    Estado(String etiqueta) {
        this.etiqueta = etiqueta;
    }

    public String getEtiqueta() {
        return etiqueta;
    }

    public boolean esUltimo() {
        return this == FINALIZADA;
    }


    public Estado siguiente() {
        Estado[] todos = values();
        return esUltimo() ? this : todos[ordinal() + 1];
    }


    public static Estado desdeTexto(String texto) throws DatoInvalidoException {
        try {
            return Estado.valueOf(texto);
        } catch (IllegalArgumentException | NullPointerException e) {
            throw new DatoInvalidoException("El estado '" + texto + "' no es valido.");
        }
    }

    @Override
    public String toString() {
        return etiqueta;
    }
}
