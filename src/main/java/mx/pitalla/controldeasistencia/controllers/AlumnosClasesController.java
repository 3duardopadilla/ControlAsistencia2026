/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package mx.pitalla.controldeasistencia.controllers;

import java.util.List;
import javax.swing.JTable;
import javax.swing.table.DefaultTableModel;
import mx.pitalla.controldeasistencia.entities.AlumnosClases;
import mx.pitalla.controldeasistencia.models.AlumnosClasesModel;

/**
 *
 * @author nathm
 */
public class AlumnosClasesController {
    
    private final AlumnosClasesModel alumnosClasesModel;

    public AlumnosClasesController() {
        this.alumnosClasesModel = new AlumnosClasesModel();
    }

    // Llenar tabla con todas las inscripciones
    public void llenarTabla(JTable tabla) {
        List<AlumnosClases> inscripciones = alumnosClasesModel.listar();
        llenarTablaConLista(tabla, inscripciones);
    }

    // Llenar tabla con las inscripciones de un alumno
    public void llenarTablaPorAlumno(JTable tabla, int idAlumno) {

        List<AlumnosClases> inscripciones = alumnosClasesModel.obtenerPorAlumno(idAlumno);
        llenarTablaConLista(tabla, inscripciones);
    }

    // Llenar tabla con los alumnos inscritos en una clase
    public void llenarTablaPorClase(JTable tabla, int idClase) {
        List<AlumnosClases> inscripciones = alumnosClasesModel.obtenerPorClase(idClase);
        llenarTablaConLista(tabla, inscripciones);
    }

    // Método auxiliar para construir la tabla
    private void llenarTablaConLista(JTable tabla,List<AlumnosClases> inscripciones) {

        DefaultTableModel datosTabla = new DefaultTableModel();

        datosTabla.addColumn("ID");
        datosTabla.addColumn("ID Alumno");
        datosTabla.addColumn("Alumno");
        datosTabla.addColumn("ID Clase");
        datosTabla.addColumn("Materia");
        datosTabla.addColumn("Calificación");
        datosTabla.addColumn("Estado");
        datosTabla.addColumn("Estado de pago");

        if (inscripciones != null) {

            for (AlumnosClases ac : inscripciones) {
                String nombreAlumno = "";
                String nombreMateria = "";

                if (ac.getAlumno() != null) {
                    nombreAlumno = ac.getAlumno().getNombre();
                }

                if (ac.getClases() != null && ac.getClases().getMateria() != null) {
                    nombreMateria = ac.getClases()
                            .getMateria().getNombre();
                }

                datosTabla.addRow(new Object[]{
                    ac.getId(),
                    ac.getAlumno() != null
                            ? ac.getAlumno().getId() : "",
                    nombreAlumno,
                    ac.getClases() != null
                            ? ac.getClases().getId() : "",
                    nombreMateria,
                    ac.getCalificacionFinal(),
                    ac.getEstado(),
                    ac.getEstadoPago()
                });
            }
        }

        tabla.setModel(datosTabla);
    }

    // Insertar una inscripción
    public boolean insertar(AlumnosClases inscripcion) {
        return alumnosClasesModel.insertar(inscripcion);
    }

    // Obtener una inscripción por su ID
    public AlumnosClases obtenerPorId(int id) {
        return alumnosClasesModel.obtenerPorId(id);
    }

    // Obtener las inscripciones de un alumno
    public List<AlumnosClases> obtenerPorAlumno(int idAlumno) {
        return alumnosClasesModel.obtenerPorAlumno(idAlumno);
    }

    // Obtener los alumnos inscritos en una clase
    public List<AlumnosClases> obtenerPorClase(int idClase) {
        return alumnosClasesModel.obtenerPorClase(idClase);
    }

    // Actualizar una inscripción
    public boolean actualizar(AlumnosClases inscripcion) {
        return alumnosClasesModel.actualizar(inscripcion);
    }

    // Eliminar una inscripción
    public boolean eliminar(int id) {
        return alumnosClasesModel.eliminar(id);
    }

    // Obtener todas las inscripciones
    public List<AlumnosClases> listar() {
        return alumnosClasesModel.listar();
    }
}
