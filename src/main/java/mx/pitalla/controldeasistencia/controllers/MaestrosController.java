/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package mx.pitalla.controldeasistencia.controllers;

import java.util.List;
import javax.swing.JTable;
import javax.swing.table.DefaultTableModel;
import mx.pitalla.controldeasistencia.entities.Maestro;
import mx.pitalla.controldeasistencia.models.MaestroModel;
/**
 *
 * @author jossu
 */
public class MaestrosController {

    private final MaestroModel maestroModel;

    public MaestrosController() {
        this.maestroModel = new MaestroModel();
    }

    // Llenamos la tabla con los maestros registrados
    public void llenarTabla(JTable tabla) {
        List<Maestro> maestros = maestroModel.listar();

        DefaultTableModel datosTabla = new DefaultTableModel();

        datosTabla.addColumn("ID");
        datosTabla.addColumn("ID ITSON");
        datosTabla.addColumn("Nombre");
        datosTabla.addColumn("Carrera");
        datosTabla.addColumn("Correo");
        datosTabla.addColumn("Teléfono");
        datosTabla.addColumn("RFC");

        if (maestros != null) {
            for (Maestro m : maestros) {
                datosTabla.addRow(new Object[]{
                    m.getId(),
                    m.getItson_id(),
                    m.getNombre(),
                    m.getCarrera() != null ? m.getCarrera().getNombre() : "",
                    m.getCorreo(),
                    m.getTelefono(),
                    m.getRfc()
                });
            }
        }

        tabla.setModel(datosTabla);
    }

    // Insertamos un maestro
    public boolean insertar(Maestro maestro) {
        return maestroModel.insertar(maestro);
    }

    // Eliminamos un maestro
    public boolean eliminar(int id) {
        return maestroModel.eliminar(id);
    }

    // Obtenemos un maestro por su id
    public Maestro obtenerPorId(int id) {
        return maestroModel.obtenerPorId(id);
    }

    // Actualizamos la información de un maestro
    public boolean actualizar(Maestro maestro) {
        return maestroModel.actualizar(maestro);
    }

    // Obtenemos la lista de maestros
    public List<Maestro> listar() {
        return maestroModel.listar();
    }
    
    public int obtenerIdPorUsuarioId(int usuarioId) {
        return maestroModel.obtenerIdPorUsuarioId(usuarioId);
    }
}