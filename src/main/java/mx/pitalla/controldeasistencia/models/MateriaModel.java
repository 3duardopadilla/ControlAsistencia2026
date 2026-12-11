/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package mx.pitalla.controldeasistencia.models;

import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import mx.pitalla.controldeasistencia.entities.Carrera;
import mx.pitalla.controldeasistencia.entities.Materia;
import org.apache.commons.dbutils.QueryRunner;

/**
 *
 * @author nathm
 */
public class MateriaModel {
 
    private final QueryRunner runner = new QueryRunner();

    // Convertimos los datos de la consulta en objetos
    private Materia crearMateria(ResultSet rs) throws SQLException {

        Materia materia = new Materia();

        materia.setId(rs.getInt("id"));
        materia.setNombre(rs.getString("nombre"));
        materia.setClaveMateria(rs.getString("clave_materia"));
        materia.setCreditos(rs.getInt("creditos"));
        materia.setHoras_semana(rs.getInt("horas_semana"));
        materia.setSemestre(rs.getInt("semestre"));

        // Creamos la carrera relacionada
        Carrera carrera = new Carrera();

        carrera.setId(rs.getInt("carrera_id"));
        carrera.setNombre(rs.getString("carrera_nombre"));
        carrera.setCampus(rs.getString("campus"));
        carrera.setTelefono(rs.getString("telefono"));

        materia.setCarrera(carrera);

        return materia;
    }

    // Obtenemos todas las materias
    public List<Materia> listar() {

        String sql = "SELECT m.id, m.nombre, m.carrera_id, m.clave_materia, m.creditos, m.horas_semana, m.semestre, c.nombre AS carrera_nombre,"
                + " c.campus, c.telefono FROM materias m INNER JOIN carreras c ON m.carrera_id = c.id";

        try (Connection con = ConexionDB.getConnection()) {
            return runner.query(con, sql, rs -> {
                List<Materia> materias = new ArrayList<>();
                while (rs.next()) {
                    materias.add(crearMateria(rs));
                }
                return materias;
            });

        } catch (SQLException e) {
            System.err.println("Error al listar materias: " + e.getMessage());
            return null;
        }
    }

    // Insertamos una materia
    public boolean insertar(Materia materia) {

        String sql = "INSERT INTO materias (nombre, carrera_id, clave_materia, creditos, horas_semana, semestre) "
                + "VALUES (?, ?, ?, ?, ?, ?)";

        try (Connection con = ConexionDB.getConnection()) {

            int filas = runner.update(con, sql, materia.getNombre(), materia.getCarrera().getId(), materia.getClaveMateria(),
                    materia.getCreditos(), materia.getHoras_semana(), materia.getSemestre());
            return filas > 0;

        } catch (SQLException e) {
            System.err.println("Error al insertar materia: " + e.getMessage());
            return false;
        }
    }

    // Obtenemos una materia por su ID
    public Materia obtenerPorId(int id) {
        String sql = "SELECT m.id, m.nombre, m.carrera_id, m.clave_materia, m.creditos, m.horas_semana, m.semestre,c.nombre AS carrera_nombre, "
                + "c.campus, c.telefono FROM materias m INNER JOIN carreras c ON m.carrera_id = c.id WHERE m.id = ?";

        try (Connection con = ConexionDB.getConnection()) {
            return runner.query(con, sql, rs -> {
                if (rs.next()) {
                    return crearMateria(rs);
                }
                return null;
            }, id);

        } catch (SQLException e) {
            System.err.println("Error al obtener materia: " + e.getMessage());
            return null;
        }
    }

    // Actualizamos una materia
    public boolean actualizar(Materia materia) {

        String sql = "UPDATE materias SET nombre = ?, carrera_id = ?, clave_materia = ?, creditos = ?, horas_semana = ?, "
                + "semestre = ? WHERE id = ?";

        try (Connection con = ConexionDB.getConnection()) {
            int filas = runner.update(con, sql, materia.getNombre(), materia.getCarrera().getId(), materia.getClaveMateria(),
                    materia.getCreditos(), materia.getHoras_semana(),materia.getSemestre(),materia.getId());
            return filas > 0;

        } catch (SQLException e) {
            System.err.println("Error al actualizar materia: " + e.getMessage());
            return false;
        }
    }

    // Eliminamos una materia
    public boolean eliminar(int id) {
        String sql = "DELETE FROM materias WHERE id = ?";
        try (Connection con = ConexionDB.getConnection()) {
            int filas = runner.update(con, sql, id);
            return filas > 0;

        } catch (SQLException e) {
            System.err.println("Error al eliminar materia: " + e.getMessage());
            return false;
        }
    }
}
