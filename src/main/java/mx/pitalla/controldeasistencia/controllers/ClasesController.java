/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package mx.pitalla.controldeasistencia.controllers;

/**
 *
 * @author puma_
 */

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.LinkedList;
import javax.swing.JTable;
import javax.swing.table.DefaultTableModel;
import mx.pitalla.controldeasistencia.entities.Clases;
import mx.pitalla.controldeasistencia.entities.Maestro;
import mx.pitalla.controldeasistencia.entities.Materia;
import mx.pitalla.controldeasistencia.models.ClasesModel;

public class ClasesController {

  private final ClasesModel clasesModel;

    public ClasesController() {
        this.clasesModel = new ClasesModel();
    }

    // Llena la tabla del CRUD en ClasesJD
    public void llenarTabla(JTable tabla) {
        LinkedList<Clases> clases = clasesModel.listarTodas();

        DefaultTableModel datosTabla = new DefaultTableModel();
        datosTabla.addColumn("ID");
        datosTabla.addColumn("Materia");
        datosTabla.addColumn("Maestro");
        datosTabla.addColumn("Horario");
        datosTabla.addColumn("Aula");
        datosTabla.addColumn("Días");
        datosTabla.addColumn("Costo");
        datosTabla.addColumn("Ciclo Escolar");
        datosTabla.addColumn("Modalidad");

        if (clases != null) {
            for (Clases c : clases) {
                datosTabla.addRow(new Object[]{
                    c.getId(),
                    c.getMateria() != null ? c.getMateria().getNombre() : "",
                    c.getMaestro() != null ? c.getMaestro().getNombre() : "",
                    c.getHorario(),
                    c.getNumeroAula(),
                    c.getDiasSemana(),
                    c.getCosto(),
                    c.getCicloEscolar(),
                    c.getModalidad()
                });
            }
        }
        tabla.setModel(datosTabla);
    }

    // Llena la tabla del menú principal (Interfaz) usando la LinkedList
    public void llenarTablaPrincipal(JTable tabla, LinkedList<Clases> clases) {
        DefaultTableModel datosTabla = new DefaultTableModel();
        datosTabla.addColumn("N° clase");
        datosTabla.addColumn("Nombre de clase");
        datosTabla.addColumn("Fecha");
        datosTabla.addColumn("Hora inicio");
        datosTabla.addColumn("Hora fin");
        datosTabla.addColumn("Aula");

        String fechaHoy = LocalDate.now().toString();

        if (clases != null) {
            for (Clases c : clases) {
                String horaInicio = "";
                String horaFin = "";

                String horarioStr = c.getHorario() != null ? c.getHorario().trim() : "";
                if (horarioStr.contains("-")) {
                    String[] partes = horarioStr.split("-", 2);
                    horaInicio = partes[0].trim();
                    horaFin = partes[1].trim();
                } else if (!horarioStr.isEmpty()) {
                    horaInicio = horarioStr;
                }

                datosTabla.addRow(new Object[]{
                    c.getId(),
                    c.getMateria() != null ? c.getMateria().getNombre() : "",
                    fechaHoy,
                    horaInicio,
                    horaFin,
                    c.getNumeroAula()
                });
            }
        }

        tabla.setModel(datosTabla);
    }

    public boolean insertar(Clases clase) {
        return clasesModel.insertar(clase);
    }

    public boolean eliminar(int id) {
        return clasesModel.eliminar(id);
    }

    public Clases obtenerPorId(int id) {
        return clasesModel.obtenerPorId(id);
    }

    public boolean actualizar(Clases clase) {
        return clasesModel.actualizar(clase);
    }

    public LinkedList<Clases> listar() {
        return clasesModel.listar();
    }

    public ArrayList<Materia> listarMaterias() {
        return clasesModel.listarMaterias();
    }

    public ArrayList<Maestro> listarMaestros() {
        return clasesModel.listarMaestros();
    }
}