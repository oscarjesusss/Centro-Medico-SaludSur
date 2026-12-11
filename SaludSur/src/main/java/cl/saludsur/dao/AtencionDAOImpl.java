package cl.saludsur.dao;

import cl.saludsur.conexion.ConexionBD;
import cl.saludsur.excepciones.AccesoDatosException;
import cl.saludsur.excepciones.DatoInvalidoException;
import cl.saludsur.modelo.Atencion;
import cl.saludsur.modelo.ConsultaGeneral;
import cl.saludsur.modelo.Especialidad;
import cl.saludsur.modelo.Estado;
import cl.saludsur.modelo.ExamenLaboratorio;
import cl.saludsur.modelo.Paciente;
import cl.saludsur.modelo.ProcedimientoDental;
import cl.saludsur.modelo.TipoMuestra;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Time;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;

public class AtencionDAOImpl implements AtencionDAO {
    private static final String SELECT_TODAS =
            "SELECT a.folio, a.discriminador, a.fecha_cita, a.cita_hora, a.estado, "
                    + "p.rut, p.dv, p.p_nombre, p.s_nombre, p.ap_paterno, p.ap_materno, p.telefono, "
                    + "p.PREVISION_id_prevision, "
                    + "c.especialidad, c.receta, "
                    + "d.pieza_dental, d.requiere_anestesia, "
                    + "e.tipo_muestra, e.requiere_ayuno "
                    + "FROM ATENCION a "
                    + "JOIN PACIENTE p ON p.rut = a.PACIENTE_rut "
                    + "LEFT JOIN CONSULTA c ON c.folio = a.folio "
                    + "LEFT JOIN PROCEDIMIENTO_DENTAL d ON d.folio = a.folio "
                    + "LEFT JOIN EXAMEN_LABORATORIO e ON e.folio = a.folio "
                    + "ORDER BY a.folio";

    @Override
    public List<Atencion> obtenerTodas() throws AccesoDatosException {
        List<Atencion> lista = new ArrayList<>();

        try (Connection conn = ConexionBD.getConnection();
             PreparedStatement ps = conn.prepareStatement(SELECT_TODAS);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                lista.add(construirAtencion(rs));
            }
            return lista;
        } catch (SQLException e) {
            throw new AccesoDatosException("No se pudieron obtener las atenciones desde la base de datos.", e);
        }
    }

    @Override
    public boolean existeFolio(String folio) throws AccesoDatosException {
        String sql = "SELECT COUNT(*) FROM ATENCION WHERE folio = ?";
        return contar(sql, folio);
    }

    @Override
    public int contarPorPaciente(int rut) throws AccesoDatosException {
        String sql = "SELECT COUNT(*) FROM ATENCION WHERE PACIENTE_rut = ?";

        try (Connection conn = ConexionBD.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, rut);
            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                return rs.getInt(1);
            }
        } catch (SQLException e) {
            throw new AccesoDatosException("No se pudo contar las atenciones del paciente.", e);
        }
    }

    @Override
    public int contarSinFinalizar(char discriminador) throws AccesoDatosException {
        String sql = "SELECT COUNT(*) FROM ATENCION WHERE discriminador = ? AND estado <> ?";

        try (Connection conn = ConexionBD.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, String.valueOf(discriminador));
            ps.setString(2, Estado.FINALIZADA.name());
            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                return rs.getInt(1);
            }
        } catch (SQLException e) {
            throw new AccesoDatosException("No se pudo contar las atenciones sin finalizar.", e);
        }
    }

    private boolean contar(String sql, String parametro) throws AccesoDatosException {
        try (Connection conn = ConexionBD.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, parametro);
            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                return rs.getInt(1) > 0;
            }
        } catch (SQLException e) {
            throw new AccesoDatosException("No se pudo consultar la base de datos.", e);
        }
    }

    @Override
    public void insertar(Atencion atencion) throws AccesoDatosException {
        Connection conn = null;
        try {
            conn = ConexionBD.getConnection();
            conn.setAutoCommit(false);

            insertarDatosComunes(conn, atencion);
            insertarDatosPropios(conn, atencion);

            conn.commit();
        } catch (SQLException e) {
            ConexionBD.deshacer(conn);
            throw new AccesoDatosException("No se pudo registrar la atencion " + atencion.getFolio()
                    + " en la base de datos.", e);
        } finally {
            ConexionBD.cerrar(conn);
        }
    }

    @Override
    public void actualizar(Atencion atencion) throws AccesoDatosException {
        Connection conn = null;
        try {
            conn = ConexionBD.getConnection();
            conn.setAutoCommit(false);

            actualizarDatosComunes(conn, atencion);
            actualizarDatosPropios(conn, atencion);

            conn.commit();
        } catch (SQLException e) {
            ConexionBD.deshacer(conn);
            throw new AccesoDatosException("No se pudo actualizar la atencion " + atencion.getFolio()
                    + " en la base de datos.", e);
        } finally {
            ConexionBD.cerrar(conn);
        }
    }

    @Override
    public void eliminar(String folio) throws AccesoDatosException {
        String sql = "DELETE FROM ATENCION WHERE folio = ?";

        try (Connection conn = ConexionBD.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, folio);
            int filas = ps.executeUpdate();
            if (filas == 0) {
                throw new AccesoDatosException("No se encontro la atencion " + folio + " para eliminar.", null);
            }
        } catch (SQLException e) {
            throw new AccesoDatosException("No se pudo eliminar la atencion " + folio + ".", e);
        }
    }

    private void insertarDatosComunes(Connection conn, Atencion a) throws SQLException {
        String sql = "INSERT INTO ATENCION (folio, discriminador, fecha_cita, cita_hora, estado, PACIENTE_rut) "
                + "VALUES (?, ?, ?, ?, ?, ?)";

        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, a.getFolio());
            ps.setString(2, String.valueOf(a.getDiscriminador()));
            ps.setDate(3, Date.valueOf(a.getFechaCita()));
            ps.setTime(4, Time.valueOf(a.getHoraCita()));
            ps.setString(5, a.getEstado().name());
            ps.setInt(6, a.getPaciente().getRut());
            verificarFilas(ps.executeUpdate());
        }
    }

    private void actualizarDatosComunes(Connection conn, Atencion a) throws SQLException {
        String sql = "UPDATE ATENCION SET fecha_cita = ?, cita_hora = ?, estado = ?, PACIENTE_rut = ? "
                + "WHERE folio = ?";

        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setDate(1, Date.valueOf(a.getFechaCita()));
            ps.setTime(2, Time.valueOf(a.getHoraCita()));
            ps.setString(3, a.getEstado().name());
            ps.setInt(4, a.getPaciente().getRut());
            ps.setString(5, a.getFolio());
            verificarFilas(ps.executeUpdate());
        }
    }

    private void insertarDatosPropios(Connection conn, Atencion a) throws SQLException {
        if (a instanceof ConsultaGeneral c) {
            ejecutar(conn, "INSERT INTO CONSULTA (especialidad, receta, folio) VALUES (?, ?, ?)",
                    c.getEspecialidad().name(), aSN(c.isRecetaRetenida()), c.getFolio());
        } else if (a instanceof ProcedimientoDental d) {
            ejecutar(conn, "INSERT INTO PROCEDIMIENTO_DENTAL (pieza_dental, requiere_anestesia, folio) VALUES (?, ?, ?)",
                    d.getPiezaDental(), aSN(d.isRequiereAnestesia()), d.getFolio());
        } else if (a instanceof ExamenLaboratorio e) {
            ejecutar(conn, "INSERT INTO EXAMEN_LABORATORIO (tipo_muestra, requiere_ayuno, folio) VALUES (?, ?, ?)",
                    e.getTipoMuestra().name(), aSN(e.isRequiereAyuno()), e.getFolio());
        }
    }

    private void actualizarDatosPropios(Connection conn, Atencion a) throws SQLException {
        if (a instanceof ConsultaGeneral c) {
            ejecutar(conn, "UPDATE CONSULTA SET especialidad = ?, receta = ? WHERE folio = ?",
                    c.getEspecialidad().name(), aSN(c.isRecetaRetenida()), c.getFolio());
        } else if (a instanceof ProcedimientoDental d) {
            ejecutar(conn, "UPDATE PROCEDIMIENTO_DENTAL SET pieza_dental = ?, requiere_anestesia = ? WHERE folio = ?",
                    d.getPiezaDental(), aSN(d.isRequiereAnestesia()), d.getFolio());
        } else if (a instanceof ExamenLaboratorio e) {
            ejecutar(conn, "UPDATE EXAMEN_LABORATORIO SET tipo_muestra = ?, requiere_ayuno = ? WHERE folio = ?",
                    e.getTipoMuestra().name(), aSN(e.isRequiereAyuno()), e.getFolio());
        }
    }

    private void ejecutar(Connection conn, String sql, Object dato1, String dato2, String folio)
            throws SQLException {
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            if (dato1 instanceof Integer entero) {
                ps.setInt(1, entero);
            } else {
                ps.setString(1, (String) dato1);
            }
            ps.setString(2, dato2);
            ps.setString(3, folio);
            verificarFilas(ps.executeUpdate());
        }
    }

    private void verificarFilas(int filas) throws SQLException {
        if (filas == 0) {
            throw new SQLException("La operacion no afecto ninguna fila.");
        }
    }

    private String aSN(boolean valor) {
        return valor ? "S" : "N";
    }

    private Atencion construirAtencion(ResultSet rs) throws SQLException, AccesoDatosException {
        try {
            String folio = rs.getString("folio");
            char tipo = rs.getString("discriminador").charAt(0);
            LocalDate fecha = rs.getDate("fecha_cita").toLocalDate();
            LocalTime hora = rs.getTime("cita_hora").toLocalTime();
            Estado estado = Estado.desdeTexto(rs.getString("estado"));
            Paciente paciente = PacienteDAOImpl.construirPaciente(rs);

            return switch (tipo) {
                case 'C' -> new ConsultaGeneral(folio, fecha, hora, estado, paciente,
                        Especialidad.valueOf(rs.getString("especialidad")),
                        "S".equals(rs.getString("receta")));
                case 'P' -> new ProcedimientoDental(folio, fecha, hora, estado, paciente,
                        rs.getInt("pieza_dental"),
                        "S".equals(rs.getString("requiere_anestesia")));
                case 'E' -> new ExamenLaboratorio(folio, fecha, hora, estado, paciente,
                        TipoMuestra.valueOf(rs.getString("tipo_muestra")),
                        "S".equals(rs.getString("requiere_ayuno")));
                default -> throw new AccesoDatosException("Tipo de atencion desconocido: " + tipo, null);
            };
        } catch (DatoInvalidoException | IllegalArgumentException e) {
            throw new AccesoDatosException("Hay una atencion con datos invalidos en la base de datos: "
                    + e.getMessage(), e);
        }
    }
}
