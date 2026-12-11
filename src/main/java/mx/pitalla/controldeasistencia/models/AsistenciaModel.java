/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package mx.pitalla.controldeasistencia.models;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import org.apache.commons.dbutils.QueryRunner;
/**
 *
 * @author jossu
 */
public class AsistenciaModel {

    private final QueryRunner runner = new QueryRunner();

    // Obtiene los alumnos activos inscritos en la clase seleccionada
    public List<Object[]> listarAlumnosActivosPorClase(int claseId) {
        String sql = "SELECT a.id, a.itson_id, a.nombre "
                + "FROM alumnos_clases ac "
                + "INNER JOIN alumnos a ON ac.alumno_id = a.id "
                + "WHERE ac.clase_id = ? AND ac.estado = 'activo' "
                + "ORDER BY a.nombre ASC";

        try (Connection con = ConexionDB.getConnection()) {
            return runner.query(con, sql, rs -> {
                List<Object[]> lista = new ArrayList<>();
                while (rs.next()) {
                    lista.add(new Object[]{
                        rs.getInt("id"),
                        rs.getString("itson_id"),
                        rs.getString("nombre")
                    });
                }
                return lista;
            }, claseId);
        } catch (SQLException e) {
            System.err.println("Error al listar alumnos de la clase: " + e.getMessage());
            return null;
        }
    }

    public boolean yaRegistroEntradaHoy(int claseId, int alumnoId) {
        String sql = "SELECT id FROM asistencias WHERE clase_id = ? AND alumno_id = ? AND fecha = CURDATE()";

        try (Connection con = ConexionDB.getConnection()) {
            return runner.query(con, sql, rs -> rs.next(), claseId, alumnoId);
        } catch (SQLException e) {
            System.err.println("Error al verificar entrada: " + e.getMessage());
            return false;
        }
    }

    public boolean registrarEntrada(int claseId, int alumnoId) {
        String sql = "INSERT INTO asistencias (clase_id, alumno_id, fecha, hora_entrada, estatus) "
                + "VALUES (?, ?, CURDATE(), CURTIME(), 'Asistencia')";

        try (Connection con = ConexionDB.getConnection()) {
            int filas = runner.update(con, sql, claseId, alumnoId);
            return filas > 0;
        } catch (SQLException e) {
            System.err.println("Error al registrar entrada: " + e.getMessage());
            return false;
        }
    }

    public boolean registrarSalida(int claseId, int alumnoId) {
        String sql = "UPDATE asistencias SET hora_salida = CURTIME() "
                + "WHERE clase_id = ? AND alumno_id = ? AND fecha = CURDATE() "
                + "AND hora_entrada IS NOT NULL AND hora_salida IS NULL";

        try (Connection con = ConexionDB.getConnection()) {
            int filas = runner.update(con, sql, claseId, alumnoId);
            return filas > 0;
        } catch (SQLException e) {
            System.err.println("Error al registrar salida: " + e.getMessage());
            return false;
        }
    }
    public List<Object[]> listarFaltasPorClase(int claseId) {
        String sql = "SELECT a.id, al.itson_id, al.nombre, a.fecha "
                + "FROM asistencias a "
                + "INNER JOIN alumnos al ON a.alumno_id = al.id "
                + "WHERE a.clase_id = ? AND a.estatus = 'Falta' "
                + "ORDER BY a.fecha DESC, al.nombre ASC";

        try (Connection con = ConexionDB.getConnection()) {
            return runner.query(con, sql, rs -> {
                List<Object[]> lista = new ArrayList<>();
                while (rs.next()) {
                    lista.add(new Object[]{
                        rs.getInt("id"),
                        rs.getString("itson_id") + " - " + rs.getString("nombre") + " (" + rs.getDate("fecha") + ")"
                    });
                }
                return lista;
            }, claseId);
        } catch (SQLException e) {
            System.err.println("Error al listar faltas de la clase: " + e.getMessage());
            return new ArrayList<>();
        }
    }

    public boolean justificarFalta(int asistenciaId, String motivo) {
        String sql = "UPDATE asistencias SET estatus = 'Justificada', motivo_justificacion = ? WHERE id = ?";
        try (Connection con = ConexionDB.getConnection()) {
            int filas = runner.update(con, sql, motivo, asistenciaId);
            return filas > 0;
        } catch (SQLException e) {
            System.err.println("Error al justificar falta: " + e.getMessage());
            return false;
        }
}
    
        public List<Object[]> obtenerHistorialPorClase(int claseId) {
        String sql = "SELECT al.itson_id, al.nombre, a.fecha, a.hora_entrada, a.hora_salida, a.estatus, a.motivo_justificacion "
                + "FROM asistencias a "
                + "INNER JOIN alumnos al ON a.alumno_id = al.id "
                + "WHERE a.clase_id = ? "
                + "ORDER BY a.fecha DESC, a.hora_entrada DESC, al.nombre ASC";

        try (Connection con = ConexionDB.getConnection()) {
            return runner.query(con, sql, rs -> {
                List<Object[]> lista = new ArrayList<>();
                while (rs.next()) {
                    String alumno = (rs.getString("itson_id") != null ? rs.getString("itson_id") + " - " : "")
                            + (rs.getString("nombre") != null ? rs.getString("nombre") : "");
                    String fecha = rs.getDate("fecha") != null ? rs.getDate("fecha").toString() : "";
                    String entrada = rs.getTime("hora_entrada") != null ? rs.getTime("hora_entrada").toString() : "";
                    String salida = rs.getTime("hora_salida") != null ? rs.getTime("hora_salida").toString() : "";
                    String estatus = rs.getString("estatus") != null ? rs.getString("estatus") : "";
                    String motivo = rs.getString("motivo_justificacion") != null ? rs.getString("motivo_justificacion") : "";

                    lista.add(new Object[]{alumno, fecha, entrada, salida, estatus, motivo});
                }
                return lista;
            }, claseId);
        } catch (SQLException e) {
            System.err.println("Error al obtener historial de la clase: " + e.getMessage());
            return new ArrayList<>();
        }
    }


}