package cl.saludsur.modelo;

import cl.saludsur.excepciones.DatoInvalidoException;
import cl.saludsur.excepciones.ReglaNegocioException;
import cl.saludsur.util.Validador;

import java.time.LocalDate;
import java.time.LocalTime;


public abstract class Atencion {

    private final String folio;      // no se puede modificar una vez registrado (C5)
    private LocalDate fechaCita;
    private LocalTime horaCita;
    private Estado estado;
    private Paciente paciente;       // colaboracion entre objetos (C4)


    protected Atencion(String folio, String prefijo, LocalDate fechaCita, LocalTime horaCita,
                       Paciente paciente) throws DatoInvalidoException {
        this(folio, prefijo, fechaCita, horaCita, Estado.AGENDADA, paciente);
    }

    protected Atencion(String folio, String prefijo, LocalDate fechaCita, LocalTime horaCita,
                       Estado estado, Paciente paciente) throws DatoInvalidoException {
        this.folio = Validador.validarFolio(folio, prefijo);
        setFechaCita(fechaCita);
        setHoraCita(horaCita);
        setEstado(estado);
        setPaciente(paciente);
    }




    public abstract int calcularArancelBase();


    public abstract String getTipo();


    public abstract char getDiscriminador();


    public abstract String getDetalle();




    public int calcularArancel() {
        return calcularArancel(paciente.getPrevision());
    }


    public int calcularArancel(Prevision prevision) {
        int base = calcularArancelBase();
        return base - (base * prevision.getDescuento() / 100);
    }

    // ---------- Estado ----------


    public void avanzarEstado() throws ReglaNegocioException {
        if (estado.esUltimo()) {
            throw new ReglaNegocioException("La atencion " + folio + " ya esta finalizada y no puede cambiar de estado.");
        }
        this.estado = estado.siguiente();
    }

    // ---------- Accesores ----------

    public String getFolio() {
        return folio;
    }

    public LocalDate getFechaCita() {
        return fechaCita;
    }

    public LocalTime getHoraCita() {
        return horaCita;
    }

    public Estado getEstado() {
        return estado;
    }

    public Paciente getPaciente() {
        return paciente;
    }

    public void setFechaCita(LocalDate fechaCita) throws DatoInvalidoException {
        if (fechaCita == null) {
            throw new DatoInvalidoException("La fecha de la cita es obligatoria.");
        }
        this.fechaCita = fechaCita;
    }

    public void setHoraCita(LocalTime horaCita) throws DatoInvalidoException {
        Validador.validarHora(horaCita);
        this.horaCita = horaCita;
    }

    public void setEstado(Estado estado) throws DatoInvalidoException {
        if (estado == null) {
            throw new DatoInvalidoException("El estado es obligatorio.");
        }
        this.estado = estado;
    }

    public void setPaciente(Paciente paciente) throws DatoInvalidoException {
        if (paciente == null) {
            throw new DatoInvalidoException("La atencion debe estar asociada a un paciente.");
        }
        this.paciente = paciente;
    }

    @Override
    public String toString() {
        return folio + " - " + getTipo() + " - " + paciente.getNombreCompleto();
    }
}
