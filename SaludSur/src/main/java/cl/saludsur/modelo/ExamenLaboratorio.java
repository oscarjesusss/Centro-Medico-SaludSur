package cl.saludsur.modelo;

import cl.saludsur.excepciones.DatoInvalidoException;

import java.time.LocalDate;
import java.time.LocalTime;


public class ExamenLaboratorio extends Atencion implements Preparable {

    public static final String PREFIJO = "EL";

    private TipoMuestra tipoMuestra;
    private boolean requiereAyuno;

    public ExamenLaboratorio(String folio, LocalDate fechaCita, LocalTime horaCita, Paciente paciente,
                             TipoMuestra tipoMuestra, boolean requiereAyuno) throws DatoInvalidoException {
        super(folio, PREFIJO, fechaCita, horaCita, paciente);
        setTipoMuestra(tipoMuestra);
        this.requiereAyuno = requiereAyuno;
    }

    public ExamenLaboratorio(String folio, LocalDate fechaCita, LocalTime horaCita, Estado estado,
                             Paciente paciente, TipoMuestra tipoMuestra,
                             boolean requiereAyuno) throws DatoInvalidoException {
        super(folio, PREFIJO, fechaCita, horaCita, estado, paciente);
        setTipoMuestra(tipoMuestra);
        this.requiereAyuno = requiereAyuno;
    }

    @Override
    public int calcularArancelBase() {
        return switch (tipoMuestra) {
            case SANGRE -> 12_000;
            case ORINA -> 8_000;
            case IMAGEN -> 35_000;
        };
    }

    @Override
    public String indicacionesPrevias() {
        if (requiereAyuno) {
            return "Presentarse en ayunas 8 horas";
        }
        return "No requiere ayuno; presentarse con cédula de identidad";
    }

    @Override
    public String getTipo() {
        return "Examen de laboratorio";
    }

    @Override
    public char getDiscriminador() {
        return 'E';
    }

    @Override
    public String getDetalle() {
        return tipoMuestra.getEtiqueta() + (requiereAyuno ? " - en ayunas" : "");
    }

    public TipoMuestra getTipoMuestra() {
        return tipoMuestra;
    }

    public boolean isRequiereAyuno() {
        return requiereAyuno;
    }

    public void setTipoMuestra(TipoMuestra tipoMuestra) throws DatoInvalidoException {
        if (tipoMuestra == null) {
            throw new DatoInvalidoException("Debe seleccionar un tipo de muestra.");
        }
        this.tipoMuestra = tipoMuestra;
    }

    public void setRequiereAyuno(boolean requiereAyuno) {
        this.requiereAyuno = requiereAyuno;
    }
}
