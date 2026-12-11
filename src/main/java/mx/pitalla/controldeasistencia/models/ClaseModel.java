/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package mx.pitalla.controldeasistencia.models;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import mx.pitalla.controldeasistencia.entities.Clases;
import mx.pitalla.controldeasistencia.entities.Materia;
import org.apache.commons.dbutils.QueryRunner;
/**
 *
 * @author jossu
 */
public class ClaseModel {

    private final QueryRunner runner = new QueryRunner();

    // Obtenemos las clases asignadas al maestro que inició sesión
    public List<Clases> listarPorMaestro(int maestroId) {
        String sql = "SELECT c.id, c.horario, c.numero_aula, c.dias_semana, c.costo, c.ciclo_escolar, c.modalidad, "
                + "m.id AS materia_id, m.nombre AS materia_nombre "
                + "FROM clases c "
                + "INNER JOIN materias m ON c.materia_id = m.id "
                + "WHERE c.maestro_id = ?";

        try (Connection con = ConexionDB.getConnection()) {
            return runner.query(con, sql, rs -> {
                List<Clases> lista = new ArrayList<>();
                while (rs.next()) {
                    Materia materia = new Materia();
                    materia.setId(rs.getInt("materia_id"));
                    materia.setNombre(rs.getString("materia_nombre"));

                    Clases clase = new Clases();
                    clase.setId(rs.getInt("id"));
                    clase.setMateria(materia);
                    clase.setHorario(rs.getString("horario"));
                    clase.setNumeroAula(rs.getString("numero_aula"));
                    clase.setDiasSemana(rs.getString("dias_semana"));
                    clase.setCosto(rs.getDouble("costo"));
                    clase.setCicloEscolar(rs.getString("ciclo_escolar"));
                    clase.setModalidad(rs.getString("modalidad"));

                    lista.add(clase);
                }
                return lista;
            }, maestroId);
        } catch (SQLException e) {
            System.err.println("Error al listar clases del maestro: " + e.getMessage());
            return null;
        }
    }
}