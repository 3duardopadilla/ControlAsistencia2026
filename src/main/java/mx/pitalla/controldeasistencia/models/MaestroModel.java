package mx.pitalla.controldeasistencia.models;

/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;
import mx.pitalla.controldeasistencia.entities.Maestro;
import org.apache.commons.dbutils.QueryRunner;
import org.apache.commons.dbutils.handlers.BeanHandler;
import org.apache.commons.dbutils.handlers.BeanListHandler;
/**
 *
 * @author jossu
 */
public class MaestroModel {

    private final QueryRunner runner = new QueryRunner();
    private final CarreraModel carreraModel = new CarreraModel();

    // Obtenemos todos los maestros de la tabla maestros
    public List<Maestro> listar() {
        String sql = "SELECT * FROM maestros";

        try (Connection con = ConexionDB.getConnection()) {
            List<Maestro> maestros = runner.query(
                con, sql, new BeanListHandler<>(Maestro.class)
            );

            // Asignamos la carrera correspondiente a cada maestro
            if (maestros != null) {
                for (Maestro m : maestros) {
                    m.setCarrera(carreraModel.obtenerPorId(
                        obtenerIdCarrera(m.getId())
                    ));
                }
            }
            return maestros;
        } catch (SQLException e) {
            System.err.println("Error al listar maestros: " + e.getMessage());
            return null;
        }
    }

    // Método auxiliar para obtener el id de la carrera de un maestro
    private int obtenerIdCarrera(int idMaestro) {
        String sql = "SELECT carrera_id FROM maestros WHERE id = ?";

        try (Connection con = ConexionDB.getConnection()) {
            return runner.query(con, sql, rs -> {
                if (rs.next()) {
                    return rs.getInt("carrera_id");
                }
                return 0;
            }, idMaestro);
        } catch (SQLException e) {
            System.err.println("Error al obtener carrera del maestro: " + e.getMessage());
            return 0;
        }
    }

    // Creamos un nuevo registro de maestro
    public boolean insertar(Maestro maestro) {
        String sql = "INSERT INTO maestros(carrera_id, itson_id, nombre, correo, telefono, rfc, password) "
                + "VALUES(?,?,?,?,?,?,?)";

        try (Connection con = ConexionDB.getConnection()) {
            int filas = runner.update(
                con,
                sql,
                maestro.getCarrera().getId(),
                maestro.getItson_id(),
                maestro.getNombre(),
                maestro.getCorreo(),
                maestro.getTelefono(),
                maestro.getRfc(),
                maestro.getPassword()
            );
            return filas > 0;
        } catch (SQLException e) {
            System.err.println("Error al insertar maestro: " + e.getMessage());
            return false;
        }
    }

    // Obtenemos un registro de maestro por su id
    public Maestro obtenerPorId(int id) {
        String sql = "SELECT * FROM maestros WHERE id = ?";

        try (Connection con = ConexionDB.getConnection()) {
            Maestro maestro = runner.query(con, sql, new BeanHandler<>(Maestro.class), id);

            if (maestro != null) {
                int idCarrera = obtenerIdCarrera(maestro.getId());
                maestro.setCarrera(carreraModel.obtenerPorId(idCarrera));
            }

            return maestro;
        } catch (SQLException e) {
            System.err.println("Error al obtener maestro: " + e.getMessage());
            return null;
        }
    }

    // Actualizamos la información de un maestro
    public boolean actualizar(Maestro maestro) {
        String sql = "UPDATE maestros SET carrera_id = ?, itson_id = ?, nombre = ?, correo = ?, "
                + "telefono = ?, rfc = ?, password = ? WHERE id = ?";

        try (Connection con = ConexionDB.getConnection()) {
            int filas = runner.update(
                con,
                sql,
                maestro.getCarrera().getId(),
                maestro.getItson_id(),
                maestro.getNombre(),
                maestro.getCorreo(),
                maestro.getTelefono(),
                maestro.getRfc(),
                maestro.getPassword(),
                maestro.getId()
            );
            return filas > 0;
        } catch (SQLException e) {
            System.err.println("Error al actualizar maestro: " + e.getMessage());
            return false;
        }
    }

    // Eliminamos el registro de un maestro
    public boolean eliminar(int id) {
        String sql = "DELETE FROM maestros WHERE id = ?";

        try (Connection con = ConexionDB.getConnection()) {
            int filas = runner.update(con, sql, id);
            return filas > 0;
        } catch (SQLException e) {
            System.err.println("Error al eliminar maestro: " + e.getMessage());
            return false;
        }
    }
    
    public Maestro login(String itsonId, String password) {
    String sql = "SELECT * FROM maestros WHERE itson_id = ? AND password = ?";

    try (Connection con = ConexionDB.getConnection()) {
        Maestro maestro = runner.query(con, sql, new BeanHandler<>(Maestro.class), itsonId, password);

        if (maestro != null) {
            int idCarrera = obtenerIdCarrera(maestro.getId());
            maestro.setCarrera(carreraModel.obtenerPorId(idCarrera));
        }
        return maestro;
    } catch (SQLException e) {
        System.err.println("Error en login de maestro: " + e.getMessage());
        return null;
    }
    }
}