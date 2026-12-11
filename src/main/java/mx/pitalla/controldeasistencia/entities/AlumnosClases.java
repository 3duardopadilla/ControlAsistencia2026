/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package mx.pitalla.controldeasistencia.entities;


/**
 *
 * @author nathm
 */
public class AlumnosClases {
    
     private int id;
     private Alumno alumno; //alumno_id
     private Clases clases; //clase_id
     private int calificacionFinal; 
     private String estado;
     private String estadoPago;

    public AlumnosClases(int id, Alumno alumno, Clases clases, int calificacionFinal, String estado, String estadoPago) {
        this.id = id;
        this.alumno = alumno;
        this.clases = clases;
        this.calificacionFinal = calificacionFinal;
        this.estado = estado;
        this.estadoPago = estadoPago;
    }

    public AlumnosClases() {
    }
    
    

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public Alumno getAlumno() {
        return alumno;
    }

    public void setAlumno(Alumno alumno) {
        this.alumno = alumno;
    }

    public Clases getClases() {
        return clases;
    }

    public void setClases(Clases clases) {
        this.clases = clases;
    }

    public int getCalificacionFinal() {
        return calificacionFinal;
    }

    public void setCalificacionFinal(int calificacionFinal) {
        this.calificacionFinal = calificacionFinal;
    }

    public String getEstado() {
        return estado;
    }

    public void setEstado(String estado) {
        this.estado = estado;
    }

    public String getEstadoPago() {
        return estadoPago;
    }

    public void setEstadoPago(String estadoPago) {
        this.estadoPago = estadoPago;
    }

    @Override
    public String toString() {
        return "AlumnosClases{" + "id=" + id + ", alumno=" + alumno + ", clases=" + clases + ", calificacionFinal=" + calificacionFinal + ", estado=" + estado + ", estadoPago=" + estadoPago + '}';
    }
     
     
}
