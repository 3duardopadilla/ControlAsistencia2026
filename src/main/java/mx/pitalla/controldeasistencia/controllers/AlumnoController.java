/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package mx.pitalla.controldeasistencia.controllers;

import java.util.List;
import javax.swing.JTable;
import javax.swing.table.DefaultTableModel;
import mx.pitalla.controldeasistencia.entities.Alumno;
import mx.pitalla.controldeasistencia.models.AlumnoModel;

/**
 *
 * @author nathm
 */
public class AlumnoController {
    
    AlumnoModel alumnoModel;

    public AlumnoController() {
        this.alumnoModel = new AlumnoModel();
    }

    // Llenamos la tabla con los alumnos registrados
    public void llenarTabla(JTable tabla) {

        List<Alumno> alumnos = alumnoModel.listar();

        DefaultTableModel datosTabla = new DefaultTableModel();

        datosTabla.addColumn("ID");
        datosTabla.addColumn("ID ITSON");
        datosTabla.addColumn("Nombre");
        datosTabla.addColumn("Carrera");
        datosTabla.addColumn("Fecha de nacimiento");
        datosTabla.addColumn("Telefono");
        datosTabla.addColumn("Correo");
        datosTabla.addColumn("Semestre");
        datosTabla.addColumn("Adeudo");
        datosTabla.addColumn("Becado");

        if (alumnos != null) {
            for (Alumno a : alumnos) {

                datosTabla.addRow(new Object[]{
                    a.getId(),
                    a.getItson_id(),
                    a.getNombre(),
                    a.getCarrera() != null
                        ? a.getCarrera().getNombre() : "",
                    a.getFecha_nacimiento(),
                    a.getTelefono(),
                    a.getCorreo(),
                    a.getSemestre(),
                    a.getAdeudo(),
                    a.isBecado() ? "Sí" : "No"
                });
            }
        }

        tabla.setModel(datosTabla);
    }

    // Insertamos un alumno
    public boolean insertar(Alumno alumno) {
        return alumnoModel.insertar(alumno);
    }

    // Eliminamos un alumno
    public boolean eliminar(int id) {
        return alumnoModel.eliminar(id);
    }

    // Obtenemos un alumno por su id
    public Alumno obtenerPorId(int id) {
        return alumnoModel.obtenerPorId(id);
    }

    // Actualizamos la información de un alumno
    public boolean actualizar(Alumno alumno) {
        return alumnoModel.actualizar(alumno);
    }

    // Obtenemos la lista de alumnos
    public List<Alumno> listar() {
        return alumnoModel.listar();
    }
    
}
