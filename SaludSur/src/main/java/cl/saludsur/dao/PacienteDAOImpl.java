package cl.saludsur.dao;

import cl.saludsur.conexion.ConexionBD;
import cl.saludsur.excepciones.AccesoDatosException;
import cl.saludsur.excepciones.DatoInvalidoException;
import cl.saludsur.modelo.Paciente;
import cl.saludsur.modelo.Prevision;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;

public class PacienteDAOImpl implements PacienteDAO {
    private static final String SELECT_BASE =
            "SELECT rut, dv, p_nombre, s_nombre, ap_paterno, ap_materno, telefono, PREVISION_id_prevision "
                    + "FROM PACIENTE";

    @Override
    public List<Paciente> obtenerTodos() throws AccesoDatosException {
        String sql = SELECT_BASE + " ORDER BY ap_paterno, p_nombre";
        List<Paciente> lista = new ArrayList<>();

        try (Connection conn = ConexionBD.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                lista.add(construirPaciente(rs));
            }
            return lista;
        } catch (SQLException e) {
            throw new AccesoDatosException("No se pudieron obtener los pacientes desde la base de datos.", e);
        }
    }

    @Override
    public Paciente buscarPorRut(int rut) throws AccesoDatosException {
        String sql = SELECT_BASE + " WHERE rut = ?";

        try (Connection conn = ConexionBD.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, rut);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? construirPaciente(rs) : null;
            }
        } catch (SQLException e) {
            throw new AccesoDatosException("No se pudo buscar el paciente en la base de datos.", e);
        }
    }

    @Override
    public void insertar(Paciente paciente) throws AccesoDatosException {
        String sql = "INSERT INTO PACIENTE (rut, dv, p_nombre, s_nombre, ap_paterno, ap_materno, "
                + "telefono, PREVISION_id_prevision) VALUES (?, ?, ?, ?, ?, ?, ?, ?)";

        try (Connection conn = ConexionBD.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, paciente.getRut());
            cargarDatos(ps, paciente, 2);
            int filas = ps.executeUpdate();
            if (filas == 0) {
                throw new AccesoDatosException("No se registro el paciente.", null);
            }
        } catch (SQLException e) {
            throw new AccesoDatosException("No se pudo registrar el paciente (revise que el RUT y el "
                    + "telefono no esten ya registrados).", e);
        }
    }

    @Override
    public void actualizar(Paciente paciente) throws AccesoDatosException {
        String sql = "UPDATE PACIENTE SET dv = ?, p_nombre = ?, s_nombre = ?, ap_paterno = ?, "
                + "ap_materno = ?, telefono = ?, PREVISION_id_prevision = ? WHERE rut = ?";

        try (Connection conn = ConexionBD.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            cargarDatos(ps, paciente, 1);
            ps.setInt(8, paciente.getRut());
            int filas = ps.executeUpdate();
            if (filas == 0) {
                throw new AccesoDatosException("No se encontro el paciente con RUT "
                        + paciente.getRutFormateado() + " para actualizar.", null);
            }
        } catch (SQLException e) {
            throw new AccesoDatosException("No se pudo actualizar el paciente en la base de datos.", e);
        }
    }

    private void cargarDatos(PreparedStatement ps, Paciente p, int inicio) throws SQLException {
        ps.setString(inicio, String.valueOf(p.getDv()));
        ps.setString(inicio + 1, p.getPrimerNombre());
        if (p.getSegundoNombre() == null) {
            ps.setNull(inicio + 2, Types.VARCHAR);
        } else {
            ps.setString(inicio + 2, p.getSegundoNombre());
        }
        ps.setString(inicio + 3, p.getApellidoPaterno());
        ps.setString(inicio + 4, p.getApellidoMaterno());
        ps.setInt(inicio + 5, p.getTelefono());
        ps.setInt(inicio + 6, p.getPrevision().getId());
    }

    static Paciente construirPaciente(ResultSet rs) throws SQLException, AccesoDatosException {
        try {
            return new Paciente(
                    rs.getInt("rut"),
                    rs.getString("dv").charAt(0),
                    rs.getString("p_nombre"),
                    rs.getString("s_nombre"),
                    rs.getString("ap_paterno"),
                    rs.getString("ap_materno"),
                    rs.getInt("telefono"),
                    Prevision.desdeId(rs.getInt("PREVISION_id_prevision")));
        } catch (DatoInvalidoException e) {
            throw new AccesoDatosException("Hay un paciente con datos invalidos en la base de datos: "
                    + e.getMessage(), e);
        }
    }
}
