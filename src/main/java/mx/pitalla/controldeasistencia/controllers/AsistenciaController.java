/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package mx.pitalla.controldeasistencia.controllers;
import java.time.Duration;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.LinkedList;
import java.util.List;
import java.util.Queue;
import mx.pitalla.controldeasistencia.entities.Clases;
import mx.pitalla.controldeasistencia.models.AsistenciaModel;
/**
 *
 * @author jossu
 */
public class AsistenciaController {

   private final AsistenciaModel asistenciaModel;
    private final Queue<JustificacionSolicitud> colaJustificaciones;

    public AsistenciaController() {
        this.asistenciaModel = new AsistenciaModel();
        this.colaJustificaciones = new LinkedList<>();
    }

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

    public static class JustificacionSolicitud {
        public final int asistenciaId;
        public final String motivo;

        public JustificacionSolicitud(int asistenciaId, String motivo) {
            this.asistenciaId = asistenciaId;
            this.motivo = motivo;
        }
    }

    private LocalTime parsearHora(String horaStr) {
        if (horaStr == null || horaStr.isBlank()) {
            return null;
        }
        String limpia = horaStr.trim();
        DateTimeFormatter[] formatos = {
            DateTimeFormatter.ofPattern("H:mm"),
            DateTimeFormatter.ofPattern("HH:mm"),
            DateTimeFormatter.ofPattern("H:mm:ss"),
            DateTimeFormatter.ofPattern("HH:mm:ss")
        };
        for (DateTimeFormatter fmt : formatos) {
            try {
                return LocalTime.parse(limpia, fmt);
            } catch (DateTimeParseException ignored) {
            }
        }
        return null;
    }

    private String obtenerHoraInicioTexto(Clases clase) {
        if (clase == null || clase.getHorario() == null || clase.getHorario().isBlank()) {
            return null;
        }
        String horario = clase.getHorario().trim();
        String candidato = horario.contains("-") ? horario.split("-", 2)[0].trim() : horario;
        return parsearHora(candidato) != null ? candidato : null;
    }

    private String obtenerHoraFinTexto(Clases clase) {
        if (clase == null || clase.getHorario() == null || clase.getHorario().isBlank()) {
            return null;
        }
        String horario = clase.getHorario().trim();
        if (horario.contains("-")) {
            String[] partes = horario.split("-", 2);
            String fin = partes[1].trim();
            return parsearHora(fin) != null ? fin : null;
        }
        LocalTime inicio = parsearHora(horario);
        if (inicio != null) {
            return inicio.plusHours(1).format(DateTimeFormatter.ofPattern("HH:mm"));
        }
        return null;
    }

    // Valida que la hora actual esté dentro de ±10 minutos respecto a la hora objetivo
    public boolean estaEnRangoTolerancia(String horaObjetivoStr) {
        LocalTime horaObjetivo = parsearHora(horaObjetivoStr);
        if (horaObjetivo == null) {
            return false;
        }
        LocalTime ahora = LocalTime.now();
        long minutosDiferencia = Math.abs(Duration.between(horaObjetivo, ahora).toMinutes());
        return minutosDiferencia <= 10;
    }

    public String validarHorarioEntrada(Clases clase) {
        String horaInicio = obtenerHoraInicioTexto(clase);
        if (horaInicio == null) {
            return "La clase no tiene un horario válido configurado.";
        }
        if (!estaEnRangoTolerancia(horaInicio)) {
            return "Fuera de horario permitido. La entrada solo se registra 10 min antes o 10 min después de las " + horaInicio + ".";
        }
        return "OK";
    }

    public String validarHorarioSalida(Clases clase) {
        String horaFin = obtenerHoraFinTexto(clase);
        if (horaFin == null) {
            return "La clase no tiene un horario válido configurado.";
        }
        if (!estaEnRangoTolerancia(horaFin)) {
            return "Fuera de horario permitido. La salida solo se registra 10 min antes o 10 min después de las " + horaFin + ".";
        }
        return "OK";
    }

    public OpcionAlumno[] obtenerOpcionesAlumnos(int claseId) {
        List<Object[]> alumnos = asistenciaModel.listarAlumnosActivosPorClase(claseId);
        if (alumnos == null || alumnos.isEmpty()) {
            return new OpcionAlumno[0];
        }

        List<OpcionAlumno> opciones = new ArrayList<>();
        opciones.add(new OpcionAlumno(0, "Todos los alumnos (" + alumnos.size() + ")"));

        for (Object[] a : alumnos) {
            int id = ((Number) a[0]).intValue();
            String itsonId = a[1] != null ? a[1].toString() : "";
            String nombre = a[2] != null ? a[2].toString() : "";
            opciones.add(new OpcionAlumno(id, itsonId + " - " + nombre));
        }

        return opciones.toArray(new OpcionAlumno[0]);
    }

    public String registrarEntrada(Clases clase, int alumnoId) {
        String validacion = validarHorarioEntrada(clase);
        if (!"OK".equals(validacion)) {
            return validacion;
        }
        if (asistenciaModel.yaRegistroEntradaHoy(clase.getId(), alumnoId)) {
            return "Este alumno ya tiene registrada su entrada hoy.";
        }
        if (asistenciaModel.registrarEntrada(clase.getId(), alumnoId)) {
            return "OK";
        }
        return "No se pudo registrar la entrada.";
    }

    public String registrarSalida(Clases clase, int alumnoId) {
        String validacion = validarHorarioSalida(clase);
        if (!"OK".equals(validacion)) {
            return validacion;
        }
        if (!asistenciaModel.yaRegistroEntradaHoy(clase.getId(), alumnoId)) {
            return "El alumno debe registrar entrada antes de marcar salida.";
        }
        if (asistenciaModel.registrarSalida(clase.getId(), alumnoId)) {
            return "OK";
        }
        return "La salida ya fue registrada anteriormente o ocurrió un error.";
    }

    public String registrarEntradaTodos(Clases clase) {
        String validacion = validarHorarioEntrada(clase);
        if (!"OK".equals(validacion)) {
            return validacion;
        }
        List<Object[]> alumnos = asistenciaModel.listarAlumnosActivosPorClase(clase.getId());
        int contador = 0;
        if (alumnos != null) {
            for (Object[] a : alumnos) {
                int alumnoId = ((Number) a[0]).intValue();
                if (!asistenciaModel.yaRegistroEntradaHoy(clase.getId(), alumnoId)) {
                    if (asistenciaModel.registrarEntrada(clase.getId(), alumnoId)) {
                        contador++;
                    }
                }
            }
        }
        return "Se registró la entrada de " + contador + " alumnos.";
    }

    public String registrarSalidaTodos(Clases clase) {
        String validacion = validarHorarioSalida(clase);
        if (!"OK".equals(validacion)) {
            return validacion;
        }
        List<Object[]> alumnos = asistenciaModel.listarAlumnosActivosPorClase(clase.getId());
        int contador = 0;
        if (alumnos != null) {
            for (Object[] a : alumnos) {
                int alumnoId = ((Number) a[0]).intValue();
                if (asistenciaModel.yaRegistroEntradaHoy(clase.getId(), alumnoId)
                        && asistenciaModel.registrarSalida(clase.getId(), alumnoId)) {
                    contador++;
                }
            }
        }
        return "Se registró la salida de " + contador + " alumnos.";
    }

    public OpcionFalta[] obtenerFaltasPorClase(int claseId) {
        List<Object[]> faltas = asistenciaModel.listarFaltasPorClase(claseId);
        if (faltas == null || faltas.isEmpty()) {
            return new OpcionFalta[0];
        }

        List<OpcionFalta> opciones = new ArrayList<>();
        for (Object[] f : faltas) {
            int id = ((Number) f[0]).intValue();
            String etiqueta = f[1] != null ? f[1].toString() : "";
            opciones.add(new OpcionFalta(id, etiqueta));
        }

        return opciones.toArray(new OpcionFalta[0]);
    }

    // Encola la justificación (FIFO) y procesa la siguiente en orden de llegada
    public String encolarYProcesarJustificacion(int asistenciaId, String motivo) {
        if (asistenciaId <= 0) {
            return "Selecciona un registro de falta válido.";
        }
        if (motivo == null || motivo.trim().isEmpty()) {
            return "Debes escribir el motivo de la justificación.";
        }

        colaJustificaciones.offer(new JustificacionSolicitud(asistenciaId, motivo.trim()));
        JustificacionSolicitud siguiente = colaJustificaciones.poll();

        if (siguiente != null && asistenciaModel.justificarFalta(siguiente.asistenciaId, siguiente.motivo)) {
            return "OK";
        }
        return "No se pudo justificar la falta en la base de datos.";
    }
}