/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package mx.pitalla.controldeasistencia.controllers;

import mx.pitalla.controldeasistencia.entities.Usuario;
import mx.pitalla.controldeasistencia.models.UsuarioModel;

/**
 *
 * @author nathm
 */
public class UsuarioController {
    
    private final UsuarioModel usuarioModel = new UsuarioModel();

    public Usuario login(int id, String password) {
        if (id <= 0 || password == null || password.isEmpty()) {
        return null;
    }

        return usuarioModel.iniciarSesion(id, password);
    }
}
