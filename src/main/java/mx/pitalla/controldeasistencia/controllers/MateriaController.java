/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package mx.pitalla.controldeasistencia.controllers;

import java.util.List;
import javax.swing.JTable;
import javax.swing.table.DefaultTableModel;
import mx.pitalla.controldeasistencia.entities.Materia;
import mx.pitalla.controldeasistencia.models.MateriaModel;

/**
 *
 * @author nathm
 */
public class MateriaController {
    
    MateriaModel materiaModel;

    public MateriaController() {
        this.materiaModel = new MateriaModel();
    }

    // Llenamos la tabla con las materias
    public void llenarTabla(JTable tabla) {

        List<Materia> materias = materiaModel.listar();

        DefaultTableModel datosTabla = new DefaultTableModel();

        datosTabla.addColumn("ID");
        datosTabla.addColumn("Nombre");
        datosTabla.addColumn("Carrera");
        datosTabla.addColumn("ClaveMateria");
        datosTabla.addColumn("Creditos");
        datosTabla.addColumn("HorasSemana");
        datosTabla.addColumn("Semestre");

        if (materias != null) {

            for (Materia m : materias) {

                datosTabla.addRow(new Object[]{
                    m.getId(),
                    m.getNombre(),
                    m.getCarrera() != null
                        ? m.getCarrera().getNombre() : "",
                    m.getClaveMateria(),
                    m.getCreditos(),
                    m.getHoras_semana(),
                    m.getSemestre()
                });
            }
        }

        tabla.setModel(datosTabla);
    }

    // Insertamos una materia
    public boolean insertar(Materia materia) {
        return materiaModel.insertar(materia);
    }

    // Eliminamos una materia
    public boolean eliminar(int id) {
        return materiaModel.eliminar(id);
    }

    // Obtenemos una materia por su ID
    public Materia obtenerPorId(int id) {
        return materiaModel.obtenerPorId(id);
    }

    // Actualizamos una materia
    public boolean actualizar(Materia materia) {
        return materiaModel.actualizar(materia);
    }

    // Listamos las materias
    public List<Materia> listar() {
        return materiaModel.listar();
    }
}
