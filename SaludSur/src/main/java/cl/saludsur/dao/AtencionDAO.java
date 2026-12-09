package cl.saludsur.dao;

import cl.saludsur.excepciones.AccesoDatosException;
import cl.saludsur.modelo.Atencion;

import java.util.List;

public interface AtencionDAO {
    List<Atencion> obtenerTodas() throws AccesoDatosException;

    void insertar(Atencion atencion) throws AccesoDatosException;

    void actualizar(Atencion atencion) throws AccesoDatosException;

    void eliminar(String folio) throws AccesoDatosException;

    boolean existeFolio(String folio) throws AccesoDatosException;

    int contarPorPaciente(int rut) throws AccesoDatosException;

    int contarSinFinalizar(char discriminador) throws AccesoDatosException;
}
