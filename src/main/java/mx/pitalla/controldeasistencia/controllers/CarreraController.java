/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package mx.pitalla.controldeasistencia.controllers;

import java.util.List;
import javax.swing.JTable;
import javax.swing.table.DefaultTableModel;
import mx.pitalla.controldeasistencia.entities.Carrera;
import mx.pitalla.controldeasistencia.models.CarreraModel;

/**
 *
 * @author alumnog
 */
public class CarreraController {
    
    CarreraModel carreraModel;

    public CarreraController() {
        this.carreraModel = new CarreraModel();
    }
    
    
    public void llenarTabla(JTable tabla){
        List<Carrera> carreras = carreraModel.listar();
        
        DefaultTableModel datosTabla = new DefaultTableModel();
        datosTabla.addColumn("ID");
        datosTabla.addColumn("Nombre");
        datosTabla.addColumn("Campus");
        datosTabla.addColumn("Telefono");
        
        if(carreras != null){
            for(Carrera c: carreras){
                
                datosTabla.addRow(new Object[]{
                c.getId(),
                c.getNombre(),
                c.getCampus(),
                c.getTelefono()
                }
                );
            }
        }
        tabla.setModel(datosTabla);
    }
    
    public boolean insertar(Carrera carrera){
        return carreraModel.insertar(carrera);
    }
    public boolean eliminar(int id){
        return carreraModel.eliminar(id);
    }
    
    //obtenemos un registro por su id
    public Carrera obtenerPorId(int id){
        return carreraModel.obtenerPorId(id);
    }
   
    //actualizamos la informacion de una carrera
    public boolean actualizar(Carrera carrera){
        return carreraModel.actualizar(carrera);
    }

    public List<Carrera>  listar(){  
       return  carreraModel.listar();
    }
   
}
