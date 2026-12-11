/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package mx.pitalla.controldeasistencia.models;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import mx.pitalla.controldeasistencia.entities.Usuario;

/**
 *
 * @author nathm
 */
public class UsuarioModel {
    
    public Usuario iniciarSesion(int id, String password) {
        String sql = "SELECT id, email, nombre, password, status, codigo_activacion, rol "
                   + "FROM usuarios "
                   + "WHERE id = ? AND deleted_at IS NULL "
                   + "LIMIT 1";

        try (Connection conexion = ConexionDB.getConnection();
             PreparedStatement statement = conexion.prepareStatement(sql)) {

            statement.setInt(1, id);

            try (ResultSet resultado = statement.executeQuery()) {
                if (resultado.next()) {
                    String passwordGuardado = resultado.getString("password");
                    if (!esPasswordValido(password, passwordGuardado)) {
                        return null;
                    }

                    Usuario usuario = new Usuario();
                    usuario.setId(resultado.getInt("id"));
                    usuario.setEmail(resultado.getString("email"));
                    usuario.setNombre(resultado.getString("nombre"));

                    String status = resultado.getString("status");
                    usuario.setStatus(status != null ? status.trim().toLowerCase() : "");

                    usuario.setCodigoActivacion(resultado.getString("codigo_activacion"));
                    usuario.setRol(resultado.getString("rol"));

                    return usuario;
                }
            }

        } catch (SQLException e) {
            System.err.println("Error al iniciar sesion: " + e.getMessage());
        }

        return null;
    }

    private boolean esPasswordValido(String passwordIngresado, String passwordGuardado) {
        if (passwordIngresado == null || passwordGuardado == null || passwordGuardado.isEmpty()) {
            return false;
        }

        if (passwordGuardado.startsWith("$2a$")
                || passwordGuardado.startsWith("$2b$")
                || passwordGuardado.startsWith("$2y$")) {
            System.err.println("La contraseña en BD está hasheada con bcrypt.");
            return false;
        }

        return passwordIngresado.equals(passwordGuardado);
    }
    
    
}
