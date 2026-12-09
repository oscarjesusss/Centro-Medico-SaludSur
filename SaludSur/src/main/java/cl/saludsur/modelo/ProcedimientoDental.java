package cl.saludsur.modelo;

import cl.saludsur.excepciones.DatoInvalidoException;
import cl.saludsur.util.Validador;

import java.time.LocalDate;
import java.time.LocalTime;


public class ProcedimientoDental extends Atencion implements Preparable {

    public static final String PREFIJO = "PD";
    private static final int ARANCEL_BASE = 30_000;
    private static final int RECARGO_ANESTESIA = 15_000;

    private int piezaDental;
    private boolean requiereAnestesia;

    public ProcedimientoDental(String folio, LocalDate fechaCita, LocalTime horaCita, Paciente paciente,
                               int piezaDental, boolean requiereAnestesia) throws DatoInvalidoException {
        super(folio, PREFIJO, fechaCita, horaCita, paciente);
        setPiezaDental(piezaDental);
        this.requiereAnestesia = requiereAnestesia;
    }

    public ProcedimientoDental(String folio, LocalDate fechaCita, LocalTime horaCita, Estado estado,
                               Paciente paciente, int piezaDental,
                               boolean requiereAnestesia) throws DatoInvalidoException {
        super(folio, PREFIJO, fechaCita, horaCita, estado, paciente);
        setPiezaDental(piezaDental);
        this.requiereAnestesia = requiereAnestesia;
    }

    @Override
    public int calcularArancelBase() {
        return requiereAnestesia ? ARANCEL_BASE + RECARGO_ANESTESIA : ARANCEL_BASE;
    }

    @Override
    public String indicacionesPrevias() {
        if (requiereAnestesia) {
            return "Asistir acompañado y no consumir alimentos 2 horas antes del procedimiento";
        }
        return "Realizar un cepillado dental antes de presentarse";
    }

    @Override
    public String getTipo() {
        return "Procedimiento dental";
    }

    @Override
    public char getDiscriminador() {
        return 'P';
    }

    @Override
    public String getDetalle() {
        return "Pieza " + piezaDental + (requiereAnestesia ? " - con anestesia" : "");
    }

    public int getPiezaDental() {
        return piezaDental;
    }

    public boolean isRequiereAnestesia() {
        return requiereAnestesia;
    }

    public void setPiezaDental(int piezaDental) throws DatoInvalidoException {
        this.piezaDental = Validador.validarRango(piezaDental, 11, 48, "Pieza dental");
    }

    public void setRequiereAnestesia(boolean requiereAnestesia) {
        this.requiereAnestesia = requiereAnestesia;
    }
}
