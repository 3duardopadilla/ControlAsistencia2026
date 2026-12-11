/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package mx.pitalla.controldeasistencia.controllers;
import java.util.ArrayList;
import java.util.List;
import mx.pitalla.controldeasistencia.models.AsistenciaModel;
/**
 *
 * @author jossu
 */
public class AsistenciaController {

    private final AsistenciaModel asistenciaModel;

    public AsistenciaController() {
        this.asistenciaModel = new AsistenciaModel();
    }

    // Clase auxiliar para mostrar nombre e ITSON ID en el selector de JOptionPane
    public static class OpcionAlumno {
        public final int id;
        public final String etiqueta;

        public OpcionAlumno(int id, String etiqueta) {
            this.id = id;
            this.etiqueta = etiqueta;
        }

        @Override
        public String toString() {
            return etiqueta;
        }
    }

    public OpcionAlumno[] obtenerOpcionesAlumnos(int claseId) {
        List<Object[]> alumnos = asistenciaModel.listarAlumnosActivosPorClase(claseId);
        if (alumnos == null || alumnos.isEmpty()) {
            return new OpcionAlumno[0];
        }

        List<OpcionAlumno> opciones = new ArrayList<>();
        opciones.add(new OpcionAlumno(0, "Todos los alumnos (" + alumnos.size() + ")"));

        for (Object[] a : alumnos) {
            int id = (int) a[0];
            String itsonId = (String) a[1];
            String nombre = (String) a[2];
            opciones.add(new OpcionAlumno(id, itsonId + " - " + nombre));
        }

        return opciones.toArray(new OpcionAlumno[0]);
    }

    public String registrarEntrada(int claseId, int alumnoId) {
        if (asistenciaModel.yaRegistroEntradaHoy(claseId, alumnoId)) {
            return "Este alumno ya tiene registrada su entrada hoy.";
        }
        if (asistenciaModel.registrarEntrada(claseId, alumnoId)) {
            return "OK";
        }
        return "No se pudo registrar la entrada.";
    }

    public String registrarSalida(int claseId, int alumnoId) {
        if (!asistenciaModel.yaRegistroEntradaHoy(claseId, alumnoId)) {
            return "El alumno debe registrar entrada antes de marcar salida.";
        }
        if (asistenciaModel.registrarSalida(claseId, alumnoId)) {
            return "OK";
        }
        return "La salida ya fue registrada anteriormente o ocurrió un error.";
    }

    public int registrarEntradaTodos(int claseId) {
        List<Object[]> alumnos = asistenciaModel.listarAlumnosActivosPorClase(claseId);
        int contador = 0;
        if (alumnos != null) {
            for (Object[] a : alumnos) {
                int alumnoId = (int) a[0];
                if (!asistenciaModel.yaRegistroEntradaHoy(claseId, alumnoId)) {
                    if (asistenciaModel.registrarEntrada(claseId, alumnoId)) {
                        contador++;
                    }
                }
            }
        }
        return contador;
    }

    public int registrarSalidaTodos(int claseId) {
        List<Object[]> alumnos = asistenciaModel.listarAlumnosActivosPorClase(claseId);
        int contador = 0;
        if (alumnos != null) {
            for (Object[] a : alumnos) {
                int alumnoId = (int) a[0];
                if (asistenciaModel.registrarSalida(claseId, alumnoId)) {
                    contador++;
                }
            }
        }
        return contador;
    }
    public static class OpcionFalta {
        public final int asistenciaId;
        public final String etiqueta;

        public OpcionFalta(int asistenciaId, String etiqueta) {
            this.asistenciaId = asistenciaId;
            this.etiqueta = etiqueta;
        }

        @Override
        public String toString() {
            return etiqueta;
        }
    }

    public OpcionFalta[] obtenerFaltasPorClase(int claseId) {
        List<Object[]> faltas = asistenciaModel.listarFaltasPorClase(claseId);
        if (faltas == null || faltas.isEmpty()) {
            return new OpcionFalta[0];
        }

        List<OpcionFalta> opciones = new ArrayList<>();
        for (Object[] f : faltas) {
            int id = (int) f[0];
            String etiqueta = (String) f[1];
            opciones.add(new OpcionFalta(id, etiqueta));
        }

        return opciones.toArray(new OpcionFalta[0]);
    }

    public String justificarFalta(int asistenciaId) {
        if (asistenciaId <= 0) {
            return "Selecciona un registro de falta válido.";
        }
        if (asistenciaModel.justificarFalta(asistenciaId)) {
            return "OK";
        }
        return "No se pudo justificar la falta en la base de datos.";
    }
}