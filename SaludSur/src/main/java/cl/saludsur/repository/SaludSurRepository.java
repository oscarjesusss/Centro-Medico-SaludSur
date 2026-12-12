package cl.saludsur.repository;

import cl.saludsur.dao.AtencionDAO;
import cl.saludsur.dao.PacienteDAO;
import cl.saludsur.excepciones.AccesoDatosException;
import cl.saludsur.excepciones.DatoInvalidoException;
import cl.saludsur.excepciones.ReglaNegocioException;
import cl.saludsur.modelo.Atencion;
import cl.saludsur.modelo.Paciente;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class SaludSurRepository {
    public static final int MAX_ATENCIONES_POR_PACIENTE = 3;

    private static final Map<Character, Integer> CAPACIDAD_POR_TIPO = Map.of('C', 8, 'P', 4, 'E', 6);
    private static final Map<Character, String> NOMBRE_PLURAL =
            Map.of('C', "consultas generales", 'P', "procedimientos dentales", 'E', "examenes de laboratorio");

    private final AtencionDAO atencionDAO;
    private final PacienteDAO pacienteDAO;
    private final List<Atencion> atenciones = new ArrayList<>();

    public SaludSurRepository(AtencionDAO atencionDAO, PacienteDAO pacienteDAO) {
        this.atencionDAO = atencionDAO;
        this.pacienteDAO = pacienteDAO;
    }

    public List<Atencion> obtenerAtenciones() throws AccesoDatosException {
        atenciones.clear();
        atenciones.addAll(atencionDAO.obtenerTodas());
        return new ArrayList<>(atenciones);
    }

    public List<Paciente> obtenerPacientes() throws AccesoDatosException {
        return pacienteDAO.obtenerTodos();
    }

    public Paciente buscarPaciente(int rut) throws AccesoDatosException {
        return pacienteDAO.buscarPorRut(rut);
    }

    public String sugerirFolio(String prefijo) throws AccesoDatosException {
        int mayor = 0;
        for (Atencion a : obtenerAtenciones()) {
            if (a.getFolio().startsWith(prefijo + "-")) {
                mayor = Math.max(mayor, Integer.parseInt(a.getFolio().substring(3)));
            }
        }
        return String.format("%s-%04d", prefijo, mayor + 1);
    }

    public void registrarPaciente(Paciente paciente) throws ReglaNegocioException, AccesoDatosException {
        if (pacienteDAO.buscarPorRut(paciente.getRut()) != null) {
            throw new ReglaNegocioException("Ya existe un paciente registrado con el RUT "
                    + paciente.getRutFormateado() + ".");
        }
        pacienteDAO.insertar(paciente);
    }

    public void registrarAtencion(Atencion atencion) throws ReglaNegocioException, AccesoDatosException {
        registrarAtencion(atencion, false);
    }

    public void registrarAtencion(Atencion atencion, boolean pacienteNuevo)
            throws ReglaNegocioException, AccesoDatosException {
        validarReglas(atencion);
        if (pacienteNuevo) {
            registrarPaciente(atencion.getPaciente());
        }
        atencionDAO.insertar(atencion);
        atenciones.add(atencion);
    }

    private void validarReglas(Atencion atencion) throws ReglaNegocioException, AccesoDatosException {
        if (atencionDAO.existeFolio(atencion.getFolio())) {
            throw new ReglaNegocioException("El folio " + atencion.getFolio() + " ya esta registrado.");
        }

        int cantidadPaciente = atencionDAO.contarPorPaciente(atencion.getPaciente().getRut());
        if (cantidadPaciente >= MAX_ATENCIONES_POR_PACIENTE) {
            throw new ReglaNegocioException("El paciente ya tiene " + MAX_ATENCIONES_POR_PACIENTE
                    + " atenciones registradas, que es el maximo permitido por paciente.");
        }

        char tipo = atencion.getDiscriminador();
        int capacidad = CAPACIDAD_POR_TIPO.get(tipo);
        if (atencionDAO.contarSinFinalizar(tipo) >= capacidad) {
            throw new ReglaNegocioException("Se alcanzo la capacidad maxima de " + capacidad + " "
                    + NOMBRE_PLURAL.get(tipo) + " sin finalizar.");
        }
    }

    public void actualizarAtencion(Atencion atencion) throws DatoInvalidoException, AccesoDatosException {
        if (!atencionDAO.existeFolio(atencion.getFolio())) {
            throw new DatoInvalidoException("La atencion " + atencion.getFolio() + " ya no existe.");
        }
        atencionDAO.actualizar(atencion);
        atenciones.replaceAll(a -> a.getFolio().equals(atencion.getFolio()) ? atencion : a);
    }

    public void eliminarAtencion(String folio) throws AccesoDatosException {
        atencionDAO.eliminar(folio);
        atenciones.removeIf(a -> a.getFolio().equals(folio));
    }

    public int cantidadAtenciones() throws AccesoDatosException {
        return obtenerAtenciones().size();
    }
}
