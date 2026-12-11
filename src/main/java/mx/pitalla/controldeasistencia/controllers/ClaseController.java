/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package mx.pitalla.controldeasistencia.controllers;
import java.util.List;
import javax.swing.JTable;
import javax.swing.table.DefaultTableModel;
import mx.pitalla.controldeasistencia.entities.Clases;
import mx.pitalla.controldeasistencia.models.ClaseModel;
/**
 *
 * @author jossu
 */
public class ClaseController {

    private final ClaseModel claseModel;

    public ClaseController() {
        this.claseModel = new ClaseModel();
    }

    public void llenarTablaPorMaestro(JTable tabla, int maestroId) {
        List<Clases> clases = claseModel.listarPorMaestro(maestroId);

        DefaultTableModel datosTabla = new DefaultTableModel();
        datosTabla.addColumn("ID");
        datosTabla.addColumn("Materia");
        datosTabla.addColumn("Días");
        datosTabla.addColumn("Horario");
        datosTabla.addColumn("Aula");
        datosTabla.addColumn("Modalidad");

        if (clases != null) {
            for (Clases c : clases) {
                datosTabla.addRow(new Object[]{
                    c.getId(),
                    c.getMateria() != null ? c.getMateria().getNombre() : "",
                    c.getDiasSemana(),
                    c.getHorario(),
                    c.getNumeroAula(),
                    c.getModalidad()
                });
            }
        }

        tabla.setModel(datosTabla);
    }
}