/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package mx.pitalla.controldeasistencia.models;


import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;
import mx.pitalla.controldeasistencia.entities.Carrera;
import org.apache.commons.dbutils.QueryRunner; 
import org.apache.commons.dbutils.handlers.BeanHandler;
import org.apache.commons.dbutils.handlers.BeanListHandler;
/**
 *
 * @author alumnog
 */
public class CarreraModel {
    
    private final QueryRunner runner = new QueryRunner();
    
    //obtenemos todas las carreras de la tabla carreras
    public List<Carrera> listar(){
        String sql = "SELECT * FROM carreras";
        try( Connection con = ConexionDB.getConnection()){
            return runner.query(con, sql, new BeanListHandler<>(Carrera.class));
        }catch(SQLException e){
            System.err.println("Errir al listar carreras: " + e.getMessage());
            return null;
    }
}
    //creamos un nuevo registro de carrera
    public boolean insertar(Carrera carrera){
        String sql = "INSERT INTO carreras(nombre, campus, telefono) VALUES(?,?,?)";
        
        try( Connection con = ConexionDB.getConnection()){
            int filas = runner.update(con,sql, carrera.getNombre(), carrera.getCampus(), carrera.getTelefono());
            return filas >0;
        }catch(SQLException e){
            System.err.println("Errir al listar carreras: " + e.getMessage());
            return false;
    }
    }
    
     //obtenemos un registro por su id
    public Carrera obtenerPorId(int id){
            String sql= "SELECT * FROM carreras where id=?";
        try( Connection con = ConexionDB.getConnection() ){
            return runner.query(con,sql, new BeanHandler<>(Carrera.class),id);
        }catch(SQLException e){
            System.err.println("Error al listar carreras: "+e.getMessage());
            return null;
        }
    }
   
    //actualizamos la informacion de una carrera
    public boolean actualizar(Carrera carrera){
        String sql ="UPDATE carreras set nombre = ?, campus = ?, telefono = ? where id = ?";
        try( Connection con = ConexionDB.getConnection() ){
          int filas = runner.update(con,sql,carrera.getNombre(),carrera.getCampus(),carrera.getTelefono(),carrera.getId());
        return filas >0;
        }catch(SQLException e){
        System.err.println("Error al listar carreras: "+e.getMessage());
        return false;
       
        }
    }
    
    //eliminamos el registro de una carrera
    public boolean eliminar(int id){
        String sql = "DELETE FROM carreras where id = ?";
        
        try( Connection con = ConexionDB.getConnection()){
            int filas = runner.update(con,sql,id);
            return filas >0;
        }catch(SQLException e){
            System.err.println("Errir al listar carreras: " + e.getMessage());
            return false;
    }
    }
    
    
}
