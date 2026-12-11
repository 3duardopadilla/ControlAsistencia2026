/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package mx.pitalla.controldeasistencia.models;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;
import mx.pitalla.controldeasistencia.entities.Alumno;
import org.apache.commons.dbutils.QueryRunner;
import org.apache.commons.dbutils.handlers.BeanHandler;
import org.apache.commons.dbutils.handlers.BeanListHandler;

/**
 *
 * @author nathm
 */
public class AlumnoModel {
    
    private final QueryRunner runner = new QueryRunner();
    private final CarreraModel carreraModel = new CarreraModel();
    
    //obtenemos todas las carreras de la tabla carreras
    public List<Alumno> listar(){
        String sql = "SELECT * FROM alumnos";
        
        try( Connection con = ConexionDB.getConnection()){
             List<Alumno> alumnos = runner.query(
                con, sql, new BeanListHandler<>(Alumno.class)
            );

            // Asignamos la carrera correspondiente a cada alumno
            if (alumnos != null) {
                for (Alumno a : alumnos) {
                    a.setCarrera(carreraModel.obtenerPorId(
                        obtenerIdCarrera(a.getId())
                    ));
                }
            }
            return alumnos;
        }catch(SQLException e){
            System.err.println("Error al listar alumnos: " + e.getMessage());
            return null;
    }
}
    
     // Método auxiliar para obtener el id de la carrera de un alumno
    private int obtenerIdCarrera(int idAlumno) {
        String sql = "SELECT carrera_id FROM alumnos WHERE id = ?";

        try (Connection con = ConexionDB.getConnection()) {
            return runner.query(con, sql, rs -> {
                if (rs.next()) {
                    return rs.getInt("carrera_id");
                }
                return 0;
            }, idAlumno);

        } catch (SQLException e) {
            System.err.println("Error al obtener carrera: " + e.getMessage());
            return 0;
        }
    }
    
    //creamos un nuevo registro de alumno
    public boolean insertar(Alumno alumno){
        String sql = "INSERT INTO alumnos(carrera_id, itson_id, nombre, fecha_nacimiento, telefono, correo, semestre, adeudo, "
                + "becado, password) VALUES(?,?,?,?,?,?,?,?,?,?)";
        
        try( Connection con = ConexionDB.getConnection()){
            int filas = runner.update(con,sql, alumno.getCarrera().getId(), alumno.getItson_id(), alumno.getNombre(), alumno.getFecha_nacimiento(),
                    alumno.getTelefono(), alumno.getCorreo(), alumno.getSemestre(), alumno.getAdeudo(), alumno.isBecado(), alumno.getPassword());
            return filas >0;
        }catch(SQLException e){
            System.err.println("Error al listar alumnos: " + e.getMessage());
            return false;
    }
    }
    
    // Obtenemos un registro de alumno por su id
    public Alumno obtenerPorId(int id) {
        String sql = "SELECT * FROM alumnos WHERE id = ?";

        try (Connection con = ConexionDB.getConnection()) {
            Alumno alumno = runner.query(con, sql, new BeanHandler<>(Alumno.class), id);

            if (alumno != null) {
                int idCarrera = obtenerIdCarrera(alumno.getId());
                alumno.setCarrera(carreraModel.obtenerPorId(idCarrera));
            }

            return alumno;

        } catch (SQLException e) {
            System.err.println("Error al obtener alumno: " + e.getMessage());
            return null;
        }
    }
   
    // Actualizamos la información de un alumno
    public boolean actualizar(Alumno alumno) {
        String sql = "UPDATE alumnos SET carrera_id = ?, itson_id = ?,nombre = ?, fecha_nacimiento = ?, telefono = ?, "
                + "correo = ?, semestre = ?, adeudo = ?, becado = ?, password = ? WHERE id = ?";

        try (Connection con = ConexionDB.getConnection()) {
            int filas = runner.update(con,sql, alumno.getCarrera().getId(), alumno.getItson_id(), alumno.getNombre(), alumno.getFecha_nacimiento(),
                    alumno.getTelefono(), alumno.getCorreo(), alumno.getSemestre(), alumno.getAdeudo(), alumno.isBecado(), alumno.getPassword(), alumno.getId());
            return filas >0;

        } catch (SQLException e) {
            System.err.println("Error al actualizar alumno: " + e.getMessage());
            return false;
        }
    }
    
   // Eliminamos el registro de un alumno
    public boolean eliminar(int id) {
        String sql = "DELETE FROM alumnos WHERE id = ?";
        
        try (Connection con = ConexionDB.getConnection()) {
            int filas = runner.update(con, sql, id);
            return filas > 0;

        } catch (SQLException e) {
            System.err.println("Error al eliminar alumno: " + e.getMessage());
            return false;
        }
    }
    
}
