package cl.saludsur.modelo;


public enum TipoMuestra {
    SANGRE("Sangre"),
    ORINA("Orina"),
    IMAGEN("Imagen");

    private final String etiqueta;

    TipoMuestra(String etiqueta) {
        this.etiqueta = etiqueta;
    }

    public String getEtiqueta() {
        return etiqueta;
    }

    @Override
    public String toString() {
        return etiqueta;
    }
}
