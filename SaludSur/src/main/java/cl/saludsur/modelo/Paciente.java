package cl.saludsur.modelo;

import cl.saludsur.excepciones.DatoInvalidoException;
import cl.saludsur.util.Validador;


public class Paciente {

    private final int rut;          // el RUT identifica al paciente y no se modifica
    private final char dv;
    private String primerNombre;
    private String segundoNombre;   // opcional (puede ser null)
    private String apellidoPaterno;
    private String apellidoMaterno;
    private int telefono;
    private Prevision prevision;

    public Paciente(int rut, char dv, String primerNombre, String segundoNombre,
                    String apellidoPaterno, String apellidoMaterno,
                    int telefono, Prevision prevision) throws DatoInvalidoException {
        Validador.validarRut(rut, dv);
        this.rut = rut;
        this.dv = Character.toUpperCase(dv);
        setPrimerNombre(primerNombre);
        setSegundoNombre(segundoNombre);
        setApellidoPaterno(apellidoPaterno);
        setApellidoMaterno(apellidoMaterno);
        setTelefono(telefono);
        setPrevision(prevision);
    }

    public int getRut() {
        return rut;
    }

    public char getDv() {
        return dv;
    }

    public String getPrimerNombre() {
        return primerNombre;
    }

    public String getSegundoNombre() {
        return segundoNombre;
    }

    public String getApellidoPaterno() {
        return apellidoPaterno;
    }

    public String getApellidoMaterno() {
        return apellidoMaterno;
    }

    public int getTelefono() {
        return telefono;
    }

    public Prevision getPrevision() {
        return prevision;
    }

    public void setPrimerNombre(String valor) throws DatoInvalidoException {
        this.primerNombre = Validador.validarTexto(valor, "Primer nombre", 25);
    }

    /** El segundo nombre es opcional: vacio se guarda como null. */
    public void setSegundoNombre(String valor) throws DatoInvalidoException {
        if (valor == null || valor.trim().isEmpty()) {
            this.segundoNombre = null;
        } else {
            this.segundoNombre = Validador.validarTexto(valor, "Segundo nombre", 25);
        }
    }

    public void setApellidoPaterno(String valor) throws DatoInvalidoException {
        this.apellidoPaterno = Validador.validarTexto(valor, "Apellido paterno", 25);
    }

    public void setApellidoMaterno(String valor) throws DatoInvalidoException {
        this.apellidoMaterno = Validador.validarTexto(valor, "Apellido materno", 25);
    }

    public void setTelefono(int valor) throws DatoInvalidoException {
        this.telefono = Validador.validarTelefono(valor);
    }

    public void setPrevision(Prevision valor) throws DatoInvalidoException {
        if (valor == null) {
            throw new DatoInvalidoException("Debe seleccionar una prevision.");
        }
        this.prevision = valor;
    }

    /** RUT con puntos y guion, ej. 12.345.678-5. */
    public String getRutFormateado() {
        String numero = String.valueOf(rut);
        StringBuilder sb = new StringBuilder();
        int contador = 0;
        for (int i = numero.length() - 1; i >= 0; i--) {
            sb.insert(0, numero.charAt(i));
            contador++;
            if (contador % 3 == 0 && i > 0) {
                sb.insert(0, '.');
            }
        }
        return sb + "-" + dv;
    }

    public String getNombreCompleto() {
        StringBuilder sb = new StringBuilder(primerNombre);
        if (segundoNombre != null) {
            sb.append(' ').append(segundoNombre);
        }
        return sb.append(' ').append(apellidoPaterno).append(' ').append(apellidoMaterno).toString();
    }

    @Override
    public String toString() {
        return getRutFormateado() + " - " + getNombreCompleto();
    }
}
