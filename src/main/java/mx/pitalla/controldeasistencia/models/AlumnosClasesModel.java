/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package mx.pitalla.controldeasistencia.models;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;
import mx.pitalla.controldeasistencia.entities.AlumnosClases;
import mx.pitalla.controldeasistencia.models.AlumnoModel;
import mx.pitalla.controldeasistencia.models.ClasesModel;
import mx.pitalla.controldeasistencia.models.ConexionDB;
import org.apache.commons.dbutils.QueryRunner;
import org.apache.commons.dbutils.handlers.BeanHandler;
import org.apache.commons.dbutils.handlers.BeanListHandler;

/**
 *
 * @author nathm
 */
public class AlumnosClasesModel {
    
    private final QueryRunner runner = new QueryRunner();

    private final AlumnoModel alumnoModel = new AlumnoModel();
    private final ClasesModel clasesModel = new ClasesModel();

    // Obtenemos todas las inscripciones
    public List<AlumnosClases> listar() {
        String sql = "SELECT id, alumno_id, clase_id, calificacion_final AS calificacionFinal, estado, estado_pago AS estadoPago "
                + "FROM alumnos_clases";

        try (Connection con = ConexionDB.getConnection()) {
            List<AlumnosClases> inscripciones = runner.query(con, sql, new BeanListHandler<>(AlumnosClases.class));

            if (inscripciones != null) {
                for (AlumnosClases ac : inscripciones) {
                    completarDatos(ac);
                }
            }
            return inscripciones;

        } catch (SQLException e) {
            System.err.println("Error al listar inscripciones: " + e.getMessage());
            return null;
        }
    }

    // Método auxiliar para recuperar alumno y clase
    private void completarDatos(AlumnosClases inscripcion) {

        int idAlumno = obtenerIdAlumno(inscripcion.getId());
        int idClase = obtenerIdClase(inscripcion.getId());

        inscripcion.setAlumno(alumnoModel.obtenerPorId(idAlumno));
        inscripcion.setClases(clasesModel.obtenerPorId(idClase));
    }

    // Obtener el ID del alumno relacionado con una inscripción
    private int obtenerIdAlumno(int id) {
        String sql = "SELECT alumno_id FROM alumnos_clases WHERE id = ?";
        
        try (Connection con = ConexionDB.getConnection()) {
            return runner.query(con, sql, rs -> {
                if (rs.next()) {
                    return rs.getInt("alumno_id");
                }
                return 0;
            }, id);

        } catch (SQLException e) {
            System.err.println("Error al obtener alumno_id: " + e.getMessage());
            return 0;
        }
    }

    // Obtener el ID de la clase relacionada con una inscripción
    private int obtenerIdClase(int id) {
        String sql = "SELECT clase_id FROM alumnos_clases WHERE id = ?";

        try (Connection con = ConexionDB.getConnection()) {
            return runner.query(con, sql, rs -> {
                if (rs.next()) {
                    return rs.getInt("clase_id");
                }
                return 0;
            }, id);

        } catch (SQLException e) {
            System.err.println("Error al obtener clase_id: " + e.getMessage());
            return 0;
        }
    }

    // Insertar una nueva inscripción
    public boolean insertar(AlumnosClases inscripcion) {

        String sql = "INSERT INTO alumnos_clases (alumno_id, clase_id, calificacion_final, estado, estado_pago) "
                + "VALUES (?, ?, ?, ?, ?)";

        try (Connection con = ConexionDB.getConnection()) {
            int filas = runner.update(con, sql, inscripcion.getAlumno().getId(), inscripcion.getClases().getId(), inscripcion.getCalificacionFinal(),
                    inscripcion.getEstado(), inscripcion.getEstadoPago());

            return filas > 0;

        } catch (SQLException e) {
            System.err.println("Error al insertar inscripción: " + e.getMessage());
            return false;
        }
    }

    // Obtener una inscripción por su ID
    public AlumnosClases obtenerPorId(int id) {
        String sql = "SELECT id, alumno_id, clase_id, calificacion_final AS calificacionFinal, estado, estado_pago AS estadoPago "
                + "FROM alumnos_clases WHERE id = ?";

        try (Connection con = ConexionDB.getConnection()) {

            AlumnosClases inscripcion = runner.query(con, sql, new BeanHandler<>(AlumnosClases.class), id);

            if (inscripcion != null) {
                completarDatos(inscripcion);
            }
            return inscripcion;
        } catch (SQLException e) {
            System.err.println("Error al obtener inscripción: " + e.getMessage());
            return null;
        }
    }

    // Obtener las inscripciones de un alumno
    public List<AlumnosClases> obtenerPorAlumno(int idAlumno) {
        String sql = "SELECT id, alumno_id, clase_id, calificacion_final AS calificacionFinal, estado, estado_pago AS estadoPago "
                + "FROM alumnos_clases WHERE alumno_id = ?";

        try (Connection con = ConexionDB.getConnection()) {
            List<AlumnosClases> inscripciones = runner.query(con, sql, new BeanListHandler<>(AlumnosClases.class), idAlumno);

            if (inscripciones != null) {
                for (AlumnosClases ac : inscripciones) {
                    completarDatos(ac);
                }
            }
            return inscripciones;
        } catch (SQLException e) {
            System.err.println("Error al obtener inscripciones del alumno: " + e.getMessage());
            return null;
        }
    }

    // Obtener los alumnos inscritos en una clase
    public List<AlumnosClases> obtenerPorClase(int idClase) {
        String sql = "SELECT id, alumno_id, clase_id, calificacion_final AS calificacionFinal, estado, estado_pago AS estadoPago "
                + "FROM alumnos_clases WHERE clase_id = ?";

        try (Connection con = ConexionDB.getConnection()) {
            List<AlumnosClases> inscripciones = runner.query(con, sql, new BeanListHandler<>(AlumnosClases.class), idClase);

            if (inscripciones != null) {
                for (AlumnosClases ac : inscripciones) {
                    completarDatos(ac);
                }
            }
            return inscripciones;
        } catch (SQLException e) {
            System.err.println("Error al obtener alumnos de la clase: " + e.getMessage());
            return null;
        }
    }

    // Actualizar una inscripción
    public boolean actualizar(AlumnosClases inscripcion) {
        String sql = "UPDATE alumnos_clases SET alumno_id = ?, clase_id = ?, calificacion_final = ?, estado = ?, estado_pago = ? WHERE id = ?";

        try (Connection con = ConexionDB.getConnection()) {
            int filas = runner.update(con, sql, inscripcion.getAlumno().getId(), inscripcion.getClases().getId(), inscripcion.getCalificacionFinal(),
                    inscripcion.getEstado(), inscripcion.getEstadoPago());
                   
            return filas > 0;

        } catch (SQLException e) {
            System.err.println("Error al actualizar inscripción: " + e.getMessage());
            return false;
        }
    }

    // Eliminar una inscripción
    public boolean eliminar(int id) {

        String sql = "DELETE FROM alumnos_clases WHERE id = ?";

        try (Connection con = ConexionDB.getConnection()) {
            int filas = runner.update(con, sql, id);
            return filas > 0;

        } catch (SQLException e) {
            System.err.println("Error al eliminar inscripción: " + e.getMessage());
            return false;
        }
    }
}
