/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package mx.pitalla.controldeasistencia.models;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.LinkedList;
import java.util.List;
import mx.pitalla.controldeasistencia.entities.Clases;
import mx.pitalla.controldeasistencia.entities.Maestro;
import mx.pitalla.controldeasistencia.entities.Materia;
import org.apache.commons.dbutils.QueryRunner;
import org.apache.commons.dbutils.handlers.BeanHandler;
import org.apache.commons.dbutils.handlers.BeanListHandler;
/**
 *
 * @author jossu
 */
public class ClasesModel {

    private final QueryRunner runner = new QueryRunner();

    // Obtenemos todas las clases registradas en una LinkedList
    public LinkedList<Clases> listarTodas() {
        String sql = "SELECT c.id, c.horario, c.numero_aula, c.dias_semana, c.costo, c.ciclo_escolar, c.modalidad, "
                + "m.id AS materia_id, m.nombre AS materia_nombre, "
                + "ma.id AS maestro_id, ma.nombre AS maestro_nombre "
                + "FROM clases c "
                + "INNER JOIN materias m ON c.materia_id = m.id "
                + "LEFT JOIN maestros ma ON c.maestro_id = ma.id";

        try (Connection con = ConexionDB.getConnection()) {
            return runner.query(con, sql, rs -> {
                LinkedList<Clases> lista = new LinkedList<>();

                while (rs.next()) {
                    Materia materia = new Materia();
                    materia.setId(rs.getInt("materia_id"));
                    materia.setNombre(rs.getString("materia_nombre"));

                    Maestro maestro = new Maestro();
                    maestro.setId(rs.getInt("maestro_id"));
                    maestro.setNombre(rs.getString("maestro_nombre"));

                    Clases clase = new Clases();
                    clase.setId(rs.getInt("id"));
                    clase.setMateria(materia);
                    clase.setMaestro(maestro);
                    clase.setHorario(rs.getString("horario"));
                    clase.setNumeroAula(rs.getString("numero_aula"));
                    clase.setDiasSemana(rs.getString("dias_semana"));
                    clase.setCosto(rs.getDouble("costo"));
                    clase.setCicloEscolar(rs.getString("ciclo_escolar"));
                    clase.setModalidad(rs.getString("modalidad"));

                    lista.add(clase);
                }

                return lista;
            });
        } catch (SQLException e) {
            System.err.println("Error al listar todas las clases: " + e.getMessage());
            return new LinkedList<>();
        }
    }

    // Alias para mantener compatibilidad con ClasesController.listar()
    public LinkedList<Clases> listar() {
        return listarTodas();
    }

    // Auxiliar: obtiene la Materia asociada a una clase
    private Materia obtenerMateriaPorClase(int idClase) {
        String sql = "SELECT m.id, m.nombre, m.clave_materia AS claveMateria, m.creditos, "
                + "m.horas_semana, m.semestre "
                + "FROM materias m INNER JOIN clases c ON m.id = c.materia_id WHERE c.id = ?";

        try (Connection con = ConexionDB.getConnection()) {
            return runner.query(con, sql, new BeanHandler<>(Materia.class), idClase);
        } catch (SQLException e) {
            System.err.println("Error al obtener materia: " + e.getMessage());
            return null;
        }
    }

    // Auxiliar: obtiene el Maestro asociado a una clase
    private Maestro obtenerMaestroPorClase(int idClase) {
        String sql = "SELECT ma.id, ma.itson_id, ma.nombre, ma.correo, ma.telefono, ma.rfc, ma.password "
                + "FROM maestros ma INNER JOIN clases c ON ma.id = c.maestro_id WHERE c.id = ?";

        try (Connection con = ConexionDB.getConnection()) {
            return runner.query(con, sql, new BeanHandler<>(Maestro.class), idClase);
        } catch (SQLException e) {
            System.err.println("Error al obtener maestro: " + e.getMessage());
            return null;
        }
    }

    // Catálogo en ArrayList para llenar cmMateria
    public ArrayList<Materia> listarMaterias() {
        String sql = "SELECT id, nombre, clave_materia AS claveMateria, creditos, horas_semana, semestre FROM materias";
        try (Connection con = ConexionDB.getConnection()) {
            List<Materia> lista = runner.query(con, sql, new BeanListHandler<>(Materia.class));
            return lista != null ? new ArrayList<>(lista) : new ArrayList<>();
        } catch (SQLException e) {
            System.err.println("Error al listar materias: " + e.getMessage());
            return new ArrayList<>();
        }
    }

    // Catálogo en ArrayList para llenar cmMaestro
    public ArrayList<Maestro> listarMaestros() {
        String sql = "SELECT id, itson_id, nombre, correo, telefono, rfc, password FROM maestros";
        try (Connection con = ConexionDB.getConnection()) {
            List<Maestro> lista = runner.query(con, sql, new BeanListHandler<>(Maestro.class));
            return lista != null ? new ArrayList<>(lista) : new ArrayList<>();
        } catch (SQLException e) {
            System.err.println("Error al listar maestros: " + e.getMessage());
            return new ArrayList<>();
        }
    }

    // Insertar nueva clase
    public boolean insertar(Clases clase) {
        String sql = "INSERT INTO clases(materia_id, maestro_id, horario, numero_aula, dias_semana, "
                + "costo, ciclo_escolar, modalidad) VALUES(?,?,?,?,?,?,?,?)";

        try (Connection con = ConexionDB.getConnection()) {
            int filas = runner.update(
                con, sql,
                clase.getMateria().getId(),
                clase.getMaestro().getId(),
                clase.getHorario(),
                clase.getNumeroAula(),
                clase.getDiasSemana(),
                clase.getCosto(),
                clase.getCicloEscolar(),
                clase.getModalidad()
            );
            return filas > 0;
        } catch (SQLException e) {
            System.err.println("Error al insertar clase: " + e.getMessage());
            return false;
        }
    }

    // Obtener una clase por su ID
    public Clases obtenerPorId(int id) {
        String sql = "SELECT id, horario, numero_aula AS numeroAula, dias_semana AS diasSemana, "
                + "costo, ciclo_escolar AS cicloEscolar, modalidad FROM clases WHERE id = ?";

        try (Connection con = ConexionDB.getConnection()) {
            Clases clase = runner.query(con, sql, new BeanHandler<>(Clases.class), id);
            if (clase != null) {
                clase.setMateria(obtenerMateriaPorClase(clase.getId()));
                clase.setMaestro(obtenerMaestroPorClase(clase.getId()));
            }
            return clase;
        } catch (SQLException e) {
            System.err.println("Error al obtener clase: " + e.getMessage());
            return null;
        }
    }

    // Actualizar clase existente
    public boolean actualizar(Clases clase) {
        String sql = "UPDATE clases SET materia_id = ?, maestro_id = ?, horario = ?, numero_aula = ?, "
                + "dias_semana = ?, costo = ?, ciclo_escolar = ?, modalidad = ? WHERE id = ?";

        try (Connection con = ConexionDB.getConnection()) {
            int filas = runner.update(
                con, sql,
                clase.getMateria().getId(),
                clase.getMaestro().getId(),
                clase.getHorario(),
                clase.getNumeroAula(),
                clase.getDiasSemana(),
                clase.getCosto(),
                clase.getCicloEscolar(),
                clase.getModalidad(),
                clase.getId()
            );
            return filas > 0;
        } catch (SQLException e) {
            System.err.println("Error al actualizar clase: " + e.getMessage());
            return false;
        }
    }

    // Eliminar clase
    public boolean eliminar(int id) {
        String sql = "DELETE FROM clases WHERE id = ?";

        try (Connection con = ConexionDB.getConnection()) {
            int filas = runner.update(con, sql, id);
            return filas > 0;
        } catch (SQLException e) {
            System.err.println("Error al eliminar clase: " + e.getMessage());
            return false;
        }
    }

}