package cl.saludsur.modelo;

import cl.saludsur.excepciones.DatoInvalidoException;

import java.time.LocalDate;
import java.time.LocalTime;


public class ConsultaGeneral extends Atencion {

    public static final String PREFIJO = "CG";
    private static final int ARANCEL_BASE = 25_000;
    private static final int RECARGO_RECETA = 3_000;

    private Especialidad especialidad;
    private boolean recetaRetenida;

    public ConsultaGeneral(String folio, LocalDate fechaCita, LocalTime horaCita, Paciente paciente,
                           Especialidad especialidad, boolean recetaRetenida) throws DatoInvalidoException {
        super(folio, PREFIJO, fechaCita, horaCita, paciente);
        setEspecialidad(especialidad);
        this.recetaRetenida = recetaRetenida;
    }

    public ConsultaGeneral(String folio, LocalDate fechaCita, LocalTime horaCita, Estado estado,
                           Paciente paciente, Especialidad especialidad,
                           boolean recetaRetenida) throws DatoInvalidoException {
        super(folio, PREFIJO, fechaCita, horaCita, estado, paciente);
        setEspecialidad(especialidad);
        this.recetaRetenida = recetaRetenida;
    }

    @Override
    public int calcularArancelBase() {
        return recetaRetenida ? ARANCEL_BASE + RECARGO_RECETA : ARANCEL_BASE;
    }

    @Override
    public String getTipo() {
        return "Consulta general";
    }

    @Override
    public char getDiscriminador() {
        return 'C';
    }

    @Override
    public String getDetalle() {
        return especialidad.getEtiqueta() + (recetaRetenida ? " - con receta retenida" : "");
    }

    public Especialidad getEspecialidad() {
        return especialidad;
    }

    public boolean isRecetaRetenida() {
        return recetaRetenida;
    }

    public void setEspecialidad(Especialidad especialidad) throws DatoInvalidoException {
        if (especialidad == null) {
            throw new DatoInvalidoException("Debe seleccionar una especialidad.");
        }
        this.especialidad = especialidad;
    }

    public void setRecetaRetenida(boolean recetaRetenida) {
        this.recetaRetenida = recetaRetenida;
    }
}
