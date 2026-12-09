package cl.saludsur.util;

import cl.saludsur.excepciones.DatoInvalidoException;

import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.format.ResolverStyle;


public final class Validador {

    public static final DateTimeFormatter FORMATO_FECHA =
            DateTimeFormatter.ofPattern("dd-MM-uuuu").withResolverStyle(ResolverStyle.STRICT);
    public static final DateTimeFormatter FORMATO_HORA = DateTimeFormatter.ofPattern("HH:mm");
    public static final LocalTime HORA_MINIMA = LocalTime.of(8, 0);
    public static final LocalTime HORA_MAXIMA = LocalTime.of(20, 0);

    private Validador() {
        // Clase de utilidad: no se instancia
    }




    public static String validarTexto(String valor, String campo) throws DatoInvalidoException {
        if (valor == null || valor.trim().isEmpty()) {
            throw new DatoInvalidoException("El campo '" + campo + "' es obligatorio.");
        }
        return valor.trim();
    }


    public static String validarTexto(String valor, String campo, int largoMaximo) throws DatoInvalidoException {
        String limpio = validarTexto(valor, campo);
        if (limpio.length() > largoMaximo) {
            throw new DatoInvalidoException("El campo '" + campo + "' no puede superar los "
                    + largoMaximo + " caracteres.");
        }
        return limpio;
    }



    public static int validarRango(int valor, int minimo, int maximo, String campo) throws DatoInvalidoException {
        if (valor < minimo || valor > maximo) {
            throw new DatoInvalidoException("El campo '" + campo + "' debe estar entre "
                    + minimo + " y " + maximo + ".");
        }
        return valor;
    }


    public static int parsearEntero(String texto, String campo) throws DatoInvalidoException {
        String limpio = validarTexto(texto, campo);
        try {
            return Integer.parseInt(limpio);
        } catch (NumberFormatException e) {
            throw new DatoInvalidoException("El campo '" + campo + "' debe ser un numero entero.");
        }
    }




    public static char calcularDv(int rut) {
        int suma = 0;
        int factor = 2;
        int resto = rut;
        while (resto > 0) {
            suma += (resto % 10) * factor;
            factor = (factor == 7) ? 2 : factor + 1;
            resto /= 10;
        }
        int resultado = 11 - (suma % 11);
        if (resultado == 11) {
            return '0';
        }
        if (resultado == 10) {
            return 'K';
        }
        return (char) ('0' + resultado);
    }

    public static void validarRut(int rut, char dv) throws DatoInvalidoException {
        validarRango(rut, 1_000_000, 99_999_999, "RUT");
        if (Character.toUpperCase(dv) != calcularDv(rut)) {
            throw new DatoInvalidoException("El digito verificador del RUT no es correcto.");
        }
    }

    public static int validarTelefono(int telefono) throws DatoInvalidoException {
        if (telefono < 100_000_000 || telefono > 999_999_999) {
            throw new DatoInvalidoException("El telefono debe tener exactamente 9 digitos.");
        }
        return telefono;
    }




    public static String validarFolio(String folio, String prefijo) throws DatoInvalidoException {
        String limpio = validarTexto(folio, "Folio").toUpperCase();
        if (!limpio.matches("(CG|PD|EL)-[0-9]{4}")) {
            throw new DatoInvalidoException("El folio debe tener dos letras, un guion y cuatro digitos "
                    + "(ejemplo: " + prefijo + "-0001).");
        }
        if (!limpio.startsWith(prefijo + "-")) {
            throw new DatoInvalidoException("El folio de este tipo de atencion debe comenzar con '"
                    + prefijo + "-'.");
        }
        return limpio;
    }

    public static LocalDate parsearFecha(String texto) throws DatoInvalidoException {
        String limpio = validarTexto(texto, "Fecha de la cita");
        try {
            return LocalDate.parse(limpio, FORMATO_FECHA);
        } catch (DateTimeParseException e) {
            throw new DatoInvalidoException("La fecha debe tener el formato dd-MM-yyyy (ejemplo: 14-12-2026).");
        }
    }

    public static LocalTime parsearHora(String texto) throws DatoInvalidoException {
        String limpio = validarTexto(texto, "Hora de la cita");
        try {
            return LocalTime.parse(limpio, FORMATO_HORA);
        } catch (DateTimeParseException e) {
            throw new DatoInvalidoException("La hora debe tener el formato HH:mm (ejemplo: 09:30).");
        }
    }


    public static void validarFechaCita(LocalDate fechaCita, LocalDate fechaRegistro) throws DatoInvalidoException {
        if (fechaCita == null) {
            throw new DatoInvalidoException("La fecha de la cita es obligatoria.");
        }
        if (fechaCita.isBefore(fechaRegistro)) {
            throw new DatoInvalidoException("La fecha de la cita no puede ser anterior a la fecha de registro.");
        }
    }

    public static void validarHora(LocalTime hora) throws DatoInvalidoException {
        if (hora == null) {
            throw new DatoInvalidoException("La hora de la cita es obligatoria.");
        }
        if (hora.isBefore(HORA_MINIMA) || hora.isAfter(HORA_MAXIMA)) {
            throw new DatoInvalidoException("La hora de la cita debe estar entre 08:00 y 20:00.");
        }
    }
}
