/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package mx.pitalla.controldeasistencia.entities;

/**
 *
 * @author nathm
 */
public class Usuario {
    
        private int id;
    private String email;
    private String password;
    private String nombre;
    private String status;
    private String codigoActivacion;
    private String rol;

   
    public Usuario(int id, String email, String password,
                   String nombre, String status,
                   String codigoActivacion, String rol) {
        this.id = id;
        this.email = email;
        this.password = password;
        this.nombre = nombre;
        this.status = status;
        this.codigoActivacion = codigoActivacion;
        this.rol = rol;
    }

    public Usuario() {
    }

    
    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getCodigoActivacion() {
        return codigoActivacion;
    }

    public void setCodigoActivacion(String codigoActivacion) {
        this.codigoActivacion = codigoActivacion;
    }

    public String getRol() {
        return rol;
    }

    public void setRol(String rol) {
        this.rol = rol;
    }
}
