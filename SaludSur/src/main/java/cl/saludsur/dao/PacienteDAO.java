package cl.saludsur.dao;

import cl.saludsur.excepciones.AccesoDatosException;
import cl.saludsur.modelo.Paciente;

import java.util.List;

public interface PacienteDAO {
    List<Paciente> obtenerTodos() throws AccesoDatosException;

    Paciente buscarPorRut(int rut) throws AccesoDatosException;

    void insertar(Paciente paciente) throws AccesoDatosException;

    void actualizar(Paciente paciente) throws AccesoDatosException;
}
