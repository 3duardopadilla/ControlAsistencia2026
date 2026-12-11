package mx.pitalla.controldeasistencia;

import java.util.LinkedList;
import javax.swing.JOptionPane;
import mx.pitalla.controldeasistencia.controllers.AsistenciaController;
import mx.pitalla.controldeasistencia.controllers.ClasesController;
import mx.pitalla.controldeasistencia.controllers.MaestrosController;
import mx.pitalla.controldeasistencia.entities.Clases;
import mx.pitalla.controldeasistencia.entities.Usuario;

/**
 *
 * @author eduardopadilla
 */
public class Interfaz extends javax.swing.JFrame {
    
     private static final java.util.logging.Logger logger = java.util.logging.Logger.getLogger(Interfaz.class.getName());

    private final AsistenciaController asistenciaController = new AsistenciaController();
    private final ClasesController clasesController = new ClasesController();
    private final MaestrosController maestrosController = new MaestrosController();

    // Estructura lineal en memoria (LinkedList<Clases>) para las clases programadas
    private LinkedList<Clases> clasesEnMemoria = new LinkedList<>();

    private Usuario usuarioLogueado;
    private int maestroId;

     private Clases obtenerClaseSeleccionada() {
        int fila = tblClases.getSelectedRow();
        if (fila == -1) {
            JOptionPane.showMessageDialog(this, "Selecciona una clase de la lista.");
            return null;
        }

        int filaModelo = tblClases.convertRowIndexToModel(fila);
        Object idObj = tblClases.getModel().getValueAt(filaModelo, 0);
        if (idObj == null) {
            JOptionPane.showMessageDialog(this, "La fila seleccionada no contiene una clase válida.");
            return null;
        }

        int claseId;
        try {
            claseId = Integer.parseInt(idObj.toString());
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "El identificador de la clase no es válido.");
            return null;
        }

        for (Clases c : clasesEnMemoria) {
            if (c.getId() == claseId) {
                return c;
            }
        }

        Clases claseBD = clasesController.obtenerPorId(claseId);
        if (claseBD == null) {
            JOptionPane.showMessageDialog(this, "No se encontró la información completa de la clase.");
        }
        return claseBD;
    }
    
     private void procesarRegistroAsistencia(boolean esEntrada) {
        Clases clase = obtenerClaseSeleccionada();
        if (clase == null) {
            return;
        }
          // Validar tolerancia de ±10 minutos antes de mostrar el selector
        String validacionHorario = esEntrada
                ? asistenciaController.validarHorarioEntrada(clase)
                : asistenciaController.validarHorarioSalida(clase);

        if (!"OK".equals(validacionHorario)) {
            JOptionPane.showMessageDialog(this, validacionHorario, "Validación de horario", JOptionPane.WARNING_MESSAGE);
            return;
        }

        int claseId = clase.getId();
        String nombreMateria = clase.getMateria() != null ? clase.getMateria().getNombre() : "Clase #" + claseId;
        AsistenciaController.OpcionAlumno[] opciones = asistenciaController.obtenerOpcionesAlumnos(claseId);

        if (opciones.length == 0) {
            JOptionPane.showMessageDialog(this, "Esta clase no tiene alumnos activos inscritos.");
            return;
        }

        String accion = esEntrada ? "Entrada" : "Salida";
        AsistenciaController.OpcionAlumno seleccion = (AsistenciaController.OpcionAlumno) JOptionPane.showInputDialog(
                this,
                "Selecciona el alumno para registrar " + accion.toLowerCase() + " en " + nombreMateria + ":",
                "Registrar " + accion,
                JOptionPane.QUESTION_MESSAGE,
                null,
                opciones,
                opciones[0]
        );

        if (seleccion == null) {
            return; // El usuario presionó Cancelar
        }

        if (seleccion.id == 0) {
            String resumen = esEntrada
                    ? asistenciaController.registrarEntradaTodos(clase)
                    : asistenciaController.registrarSalidaTodos(clase);
            JOptionPane.showMessageDialog(this, resumen);
        } else {
            String resultado = esEntrada
                    ? asistenciaController.registrarEntrada(clase, seleccion.id)
                    : asistenciaController.registrarSalida(clase, seleccion.id);

            if ("OK".equals(resultado)) {
                JOptionPane.showMessageDialog(this, accion + " registrada correctamente para " + seleccion.etiqueta + ".");
            } else {
                JOptionPane.showMessageDialog(this, resultado);
            }
        }
    }

     
    /**
     * Creates new form Interfaz
     */
    public Interfaz() {
        LoginJD ventanaLogin = new LoginJD(null, true);
        ventanaLogin.setLocationRelativeTo(null);
        ventanaLogin.setVisible(true);

        Usuario nuevoUsuario = ventanaLogin.getUsuarioLogueado();

        if (nuevoUsuario == null) {
            System.exit(0);
            return;
        }

        usuarioLogueado = nuevoUsuario;
        initComponents();
        jLabel10.setText(usuarioLogueado.getNombre());
        cargarDatosMaestro();
    }

    
        private void cargarDatosMaestro() {
            maestroId = maestrosController.obtenerIdPorUsuarioId(usuarioLogueado.getId());
            if (maestroId == -1) {
                System.out.println("Usuario sin registro en maestros; cargando todas las clases disponibles.");
            }

            LinkedList<Clases> cargadas = clasesController.listar();
            clasesEnMemoria = cargadas != null ? new LinkedList<>(cargadas) : new LinkedList<>();
            clasesController.llenarTablaPrincipal(tblClases, clasesEnMemoria);
    }


    
    /**
     * This method is called from within the constructor to initialize the form.
     * WARNING: Do NOT modify this code. The content of this method is always
     * regenerated by the Form Editor.
     */
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        jLabel9 = new javax.swing.JLabel();
        jMenuBar2 = new javax.swing.JMenuBar();
        jMenu4 = new javax.swing.JMenu();
        jMenu5 = new javax.swing.JMenu();
        jPanel1 = new javax.swing.JPanel();
        jPanel2 = new javax.swing.JPanel();
        jLabel6 = new javax.swing.JLabel();
        jLabel7 = new javax.swing.JLabel();
        jLabel8 = new javax.swing.JLabel();
        jLabel10 = new javax.swing.JLabel();
        btnCerrarSesion = new javax.swing.JButton();
        jLabel1 = new javax.swing.JLabel();
        jPanel3 = new javax.swing.JPanel();
        jLabel5 = new javax.swing.JLabel();
        jPanel4 = new javax.swing.JPanel();
        jScrollPane1 = new javax.swing.JScrollPane();
        tblClases = new javax.swing.JTable();
        jPanel5 = new javax.swing.JPanel();
        jLabel2 = new javax.swing.JLabel();
        jLabel3 = new javax.swing.JLabel();
        btnEnviarCorreo = new javax.swing.JButton();
        btnJustificarFalta = new javax.swing.JButton();
        btnConsultarHistorial = new javax.swing.JButton();
        jPanel6 = new javax.swing.JPanel();
        jLabel4 = new javax.swing.JLabel();
        btnRegistrarEntrada = new javax.swing.JButton();
        btnRegistrarSalida = new javax.swing.JButton();
        btnVerRegistro = new javax.swing.JButton();
        jMenuBar1 = new javax.swing.JMenuBar();
        jMenu1 = new javax.swing.JMenu();
        JMCerrarSesion = new javax.swing.JMenuItem();
        JMSalir = new javax.swing.JMenuItem();
        jMenu2 = new javax.swing.JMenu();
        jMaestro = new javax.swing.JMenu();
        mnMaterias = new javax.swing.JMenu();
        jMenu8 = new javax.swing.JMenu();
        jMenu9 = new javax.swing.JMenu();
        mnAlumnosClases = new javax.swing.JMenu();

        jLabel9.setText("jLabel9");

        jMenu4.setText("File");
        jMenuBar2.add(jMenu4);

        jMenu5.setText("Edit");
        jMenuBar2.add(jMenu5);

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);

        jPanel1.setBackground(new java.awt.Color(255, 255, 255));

        jPanel2.setBackground(new java.awt.Color(21, 92, 197));
        jPanel2.setBorder(javax.swing.BorderFactory.createTitledBorder(null, "", javax.swing.border.TitledBorder.DEFAULT_JUSTIFICATION, javax.swing.border.TitledBorder.DEFAULT_POSITION, new java.awt.Font("Segoe UI", 0, 12), new java.awt.Color(255, 255, 255))); // NOI18N

        jLabel6.setText("jLabel6");

        jLabel7.setBackground(new java.awt.Color(255, 255, 255));
        jLabel7.setFont(new java.awt.Font("ITF Devanagari", 1, 24)); // NOI18N
        jLabel7.setForeground(new java.awt.Color(255, 255, 255));
        jLabel7.setText("CONTROL DE ASISTENCIA");

        jLabel8.setBackground(new java.awt.Color(255, 255, 255));
        jLabel8.setFont(new java.awt.Font("ITF Devanagari", 1, 18)); // NOI18N
        jLabel8.setForeground(new java.awt.Color(255, 255, 255));
        jLabel8.setText("Instituto Tecnologico de Sonora");

        jLabel10.setBackground(new java.awt.Color(255, 255, 255));
        jLabel10.setFont(new java.awt.Font("ITF Devanagari", 1, 14)); // NOI18N
        jLabel10.setForeground(new java.awt.Color(255, 255, 255));
        jLabel10.setText("Nombre");

        btnCerrarSesion.setBackground(new java.awt.Color(21, 92, 197));
        btnCerrarSesion.setFont(new java.awt.Font("ITF Devanagari Marathi", 1, 14)); // NOI18N
        btnCerrarSesion.setForeground(new java.awt.Color(33, 33, 126));
        btnCerrarSesion.setText("Cerrar sesión");
        btnCerrarSesion.setBorderPainted(false);
        btnCerrarSesion.addActionListener(this::btnCerrarSesionActionPerformed);

        javax.swing.GroupLayout jPanel2Layout = new javax.swing.GroupLayout(jPanel2);
        jPanel2.setLayout(jPanel2Layout);
        jPanel2Layout.setHorizontalGroup(
            jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel2Layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jLabel6, javax.swing.GroupLayout.PREFERRED_SIZE, 283, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(jPanel2Layout.createSequentialGroup()
                        .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addGroup(jPanel2Layout.createSequentialGroup()
                                .addGap(34, 34, 34)
                                .addComponent(jLabel8))
                            .addGroup(jPanel2Layout.createSequentialGroup()
                                .addGap(18, 18, 18)
                                .addComponent(jLabel7)))
                        .addContainerGap(559, Short.MAX_VALUE))
                    .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel2Layout.createSequentialGroup()
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                        .addComponent(btnCerrarSesion)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(jLabel10)
                        .addGap(167, 167, 167))))
        );
        jPanel2Layout.setVerticalGroup(
            jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel2Layout.createSequentialGroup()
                .addGap(17, 17, 17)
                .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                        .addComponent(jLabel6, javax.swing.GroupLayout.PREFERRED_SIZE, 95, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addComponent(jLabel8))
                    .addComponent(jLabel7))
                .addContainerGap(22, Short.MAX_VALUE))
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel2Layout.createSequentialGroup()
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel10)
                    .addComponent(btnCerrarSesion))
                .addGap(21, 21, 21))
        );

        jPanel3.setBackground(new java.awt.Color(77, 106, 197));

        jLabel5.setBackground(new java.awt.Color(255, 255, 255));
        jLabel5.setFont(new java.awt.Font("ITF Devanagari", 1, 18)); // NOI18N
        jLabel5.setForeground(new java.awt.Color(255, 255, 255));
        jLabel5.setText("Inicio");

        javax.swing.GroupLayout jPanel3Layout = new javax.swing.GroupLayout(jPanel3);
        jPanel3.setLayout(jPanel3Layout);
        jPanel3Layout.setHorizontalGroup(
            jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel3Layout.createSequentialGroup()
                .addGap(14, 14, 14)
                .addComponent(jLabel5)
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );
        jPanel3Layout.setVerticalGroup(
            jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel3Layout.createSequentialGroup()
                .addContainerGap(11, Short.MAX_VALUE)
                .addComponent(jLabel5)
                .addContainerGap())
        );

        tblClases.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {null, null, null, null, null, null},
                {null, null, null, null, null, null},
                {null, null, null, null, null, null},
                {null, null, null, null, null, null},
                {null, null, null, null, null, null}
            },
            new String [] {
                "N° clase", "Nombre de clase", "Fecha", "Hora inicio", "Hora fin", "Aula"
            }
        ));
        jScrollPane1.setViewportView(tblClases);

        jPanel5.setBackground(new java.awt.Color(204, 204, 204));

        jLabel2.setBackground(new java.awt.Color(51, 51, 51));
        jLabel2.setFont(new java.awt.Font("ITF Devanagari", 1, 18)); // NOI18N
        jLabel2.setText("Lista de clases LIC");

        javax.swing.GroupLayout jPanel5Layout = new javax.swing.GroupLayout(jPanel5);
        jPanel5.setLayout(jPanel5Layout);
        jPanel5Layout.setHorizontalGroup(
            jPanel5Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel5Layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jLabel2)
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );
        jPanel5Layout.setVerticalGroup(
            jPanel5Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel5Layout.createSequentialGroup()
                .addContainerGap(19, Short.MAX_VALUE)
                .addComponent(jLabel2)
                .addContainerGap())
        );

        jLabel3.setBackground(new java.awt.Color(51, 51, 51));
        jLabel3.setFont(new java.awt.Font("ITF Devanagari", 1, 18)); // NOI18N
        jLabel3.setText("Menu principal");

        btnEnviarCorreo.setBackground(new java.awt.Color(0, 204, 0));
        btnEnviarCorreo.setFont(new java.awt.Font("Helvetica Neue", 1, 13)); // NOI18N
        btnEnviarCorreo.setForeground(new java.awt.Color(255, 255, 255));
        btnEnviarCorreo.setText("Enviar correo");
        btnEnviarCorreo.setBorder(new javax.swing.border.SoftBevelBorder(javax.swing.border.BevelBorder.RAISED));
        btnEnviarCorreo.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                btnEnviarCorreoMouseClicked(evt);
            }
        });

        btnJustificarFalta.setBackground(new java.awt.Color(255, 226, 38));
        btnJustificarFalta.setFont(new java.awt.Font("Helvetica Neue", 1, 13)); // NOI18N
        btnJustificarFalta.setForeground(new java.awt.Color(102, 102, 0));
        btnJustificarFalta.setText("Justificar falta");
        btnJustificarFalta.setBorder(javax.swing.BorderFactory.createBevelBorder(javax.swing.border.BevelBorder.RAISED));
        btnJustificarFalta.addActionListener(this::btnJustificarFaltaActionPerformed);

        btnConsultarHistorial.setBackground(new java.awt.Color(136, 195, 255));
        btnConsultarHistorial.setFont(new java.awt.Font("Helvetica Neue", 1, 13)); // NOI18N
        btnConsultarHistorial.setForeground(new java.awt.Color(255, 255, 255));
        btnConsultarHistorial.setText("Consultar historial");
        btnConsultarHistorial.setBorder(new javax.swing.border.SoftBevelBorder(javax.swing.border.BevelBorder.RAISED));
        btnConsultarHistorial.addActionListener(this::btnConsultarHistorialActionPerformed);

        jPanel6.setBackground(new java.awt.Color(255, 255, 255));
        jPanel6.setBorder(javax.swing.BorderFactory.createEtchedBorder(new java.awt.Color(204, 204, 204), null));

        jLabel4.setText("Registrar");

        btnRegistrarEntrada.setBackground(new java.awt.Color(21, 175, 21));
        btnRegistrarEntrada.setFont(new java.awt.Font("Helvetica Neue", 1, 13)); // NOI18N
        btnRegistrarEntrada.setText("Entrada");
        btnRegistrarEntrada.setBorder(new javax.swing.border.SoftBevelBorder(javax.swing.border.BevelBorder.RAISED));
        btnRegistrarEntrada.addActionListener(this::btnRegistrarEntradaActionPerformed);

        btnRegistrarSalida.setBackground(new java.awt.Color(204, 204, 204));
        btnRegistrarSalida.setFont(new java.awt.Font("Helvetica Neue", 1, 13)); // NOI18N
        btnRegistrarSalida.setText("Salida");
        btnRegistrarSalida.setBorder(new javax.swing.border.SoftBevelBorder(javax.swing.border.BevelBorder.RAISED));
        btnRegistrarSalida.addActionListener(this::btnRegistrarSalidaActionPerformed);

        btnVerRegistro.setBackground(new java.awt.Color(0, 81, 153));
        btnVerRegistro.setFont(new java.awt.Font("Helvetica Neue", 1, 13)); // NOI18N
        btnVerRegistro.setForeground(new java.awt.Color(255, 255, 255));
        btnVerRegistro.setText("Ver");
        btnVerRegistro.setBorder(new javax.swing.border.SoftBevelBorder(javax.swing.border.BevelBorder.RAISED));
        btnVerRegistro.addActionListener(this::btnVerRegistroActionPerformed);

        javax.swing.GroupLayout jPanel6Layout = new javax.swing.GroupLayout(jPanel6);
        jPanel6.setLayout(jPanel6Layout);
        jPanel6Layout.setHorizontalGroup(
            jPanel6Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel6Layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(jPanel6Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(jPanel6Layout.createSequentialGroup()
                        .addComponent(jLabel4)
                        .addGap(0, 0, Short.MAX_VALUE))
                    .addGroup(jPanel6Layout.createSequentialGroup()
                        .addGroup(jPanel6Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(btnRegistrarEntrada, javax.swing.GroupLayout.DEFAULT_SIZE, 110, Short.MAX_VALUE)
                            .addComponent(btnRegistrarSalida, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                        .addGap(18, 18, 18)
                        .addComponent(btnVerRegistro, javax.swing.GroupLayout.PREFERRED_SIZE, 113, javax.swing.GroupLayout.PREFERRED_SIZE)))
                .addContainerGap())
        );
        jPanel6Layout.setVerticalGroup(
            jPanel6Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel6Layout.createSequentialGroup()
                .addComponent(jLabel4)
                .addGroup(jPanel6Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(jPanel6Layout.createSequentialGroup()
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(btnRegistrarEntrada, javax.swing.GroupLayout.PREFERRED_SIZE, 38, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(btnRegistrarSalida, javax.swing.GroupLayout.PREFERRED_SIZE, 38, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addGroup(jPanel6Layout.createSequentialGroup()
                        .addGap(28, 28, 28)
                        .addComponent(btnVerRegistro, javax.swing.GroupLayout.PREFERRED_SIZE, 38, javax.swing.GroupLayout.PREFERRED_SIZE)))
                .addGap(0, 24, Short.MAX_VALUE))
        );

        javax.swing.GroupLayout jPanel4Layout = new javax.swing.GroupLayout(jPanel4);
        jPanel4.setLayout(jPanel4Layout);
        jPanel4Layout.setHorizontalGroup(
            jPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(jPanel5, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
            .addGroup(jPanel4Layout.createSequentialGroup()
                .addComponent(jLabel3)
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
            .addGroup(jPanel4Layout.createSequentialGroup()
                .addComponent(jScrollPane1, javax.swing.GroupLayout.PREFERRED_SIZE, 739, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jPanel6, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel4Layout.createSequentialGroup()
                .addGap(0, 0, Short.MAX_VALUE)
                .addComponent(btnEnviarCorreo, javax.swing.GroupLayout.PREFERRED_SIZE, 155, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(18, 18, 18)
                .addComponent(btnJustificarFalta, javax.swing.GroupLayout.PREFERRED_SIZE, 155, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(btnConsultarHistorial, javax.swing.GroupLayout.PREFERRED_SIZE, 155, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(39, 39, 39))
        );
        jPanel4Layout.setVerticalGroup(
            jPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel4Layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jLabel3)
                .addGap(5, 5, 5)
                .addGroup(jPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(btnEnviarCorreo, javax.swing.GroupLayout.PREFERRED_SIZE, 33, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btnJustificarFalta, javax.swing.GroupLayout.PREFERRED_SIZE, 33, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btnConsultarHistorial, javax.swing.GroupLayout.PREFERRED_SIZE, 33, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(36, 36, 36)
                .addComponent(jPanel5, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(jPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jScrollPane1, javax.swing.GroupLayout.PREFERRED_SIZE, 133, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jPanel6, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addContainerGap(114, Short.MAX_VALUE))
        );

        javax.swing.GroupLayout jPanel1Layout = new javax.swing.GroupLayout(jPanel1);
        jPanel1.setLayout(jPanel1Layout);
        jPanel1Layout.setHorizontalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(jPanel2, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
            .addComponent(jPanel3, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel1Layout.createSequentialGroup()
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addComponent(jLabel1)
                .addGap(246, 246, 246))
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addGap(64, 64, 64)
                .addComponent(jPanel4, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(111, Short.MAX_VALUE))
        );
        jPanel1Layout.setVerticalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addComponent(jPanel2, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jPanel3, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, 12, Short.MAX_VALUE)
                .addComponent(jPanel4, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jLabel1)
                .addGap(134, 134, 134))
        );

        jMenu1.setText("Archivo");

        JMCerrarSesion.setAccelerator(javax.swing.KeyStroke.getKeyStroke(java.awt.event.KeyEvent.VK_C, java.awt.event.InputEvent.ALT_DOWN_MASK));
        JMCerrarSesion.setText("Cerrar Sesión");
        JMCerrarSesion.addActionListener(this::JMCerrarSesionActionPerformed);
        jMenu1.add(JMCerrarSesion);

        JMSalir.setAccelerator(javax.swing.KeyStroke.getKeyStroke(java.awt.event.KeyEvent.VK_S, java.awt.event.InputEvent.ALT_DOWN_MASK | java.awt.event.InputEvent.CTRL_DOWN_MASK));
        JMSalir.setText("Salir");
        JMSalir.addActionListener(this::JMSalirActionPerformed);
        jMenu1.add(JMSalir);

        jMenuBar1.add(jMenu1);

        jMenu2.setText("Alumnos");
        jMenu2.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                jMenu2MouseClicked(evt);
            }
        });
        jMenuBar1.add(jMenu2);

        jMaestro.setText("Maestros");
        jMaestro.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                jMaestroMouseClicked(evt);
            }
        });
        jMenuBar1.add(jMaestro);

        mnMaterias.setText("Materias");
        mnMaterias.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                mnMateriasMouseClicked(evt);
            }
        });
        jMenuBar1.add(mnMaterias);

        jMenu8.setText("Clases");
        jMenu8.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                jMenu8MouseClicked(evt);
            }
        });
        jMenuBar1.add(jMenu8);

        jMenu9.setText("Carreras");
        jMenu9.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                jMenu9MouseClicked(evt);
            }
        });
        jMenuBar1.add(jMenu9);

        mnAlumnosClases.setText("Alumnos Clases");
        mnAlumnosClases.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                mnAlumnosClasesMouseClicked(evt);
            }
        });
        jMenuBar1.add(mnAlumnosClases);

        setJMenuBar(jMenuBar1);

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(jPanel1, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(jPanel1, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
        );

        pack();
    }// </editor-fold>//GEN-END:initComponents

    private void btnJustificarFaltaActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnJustificarFaltaActionPerformed
        if (!btnJustificarFalta.isEnabled()) return;

        int fila = tblClases.getSelectedRow();
        if (fila == -1) {
            JOptionPane.showMessageDialog(this, "Selecciona primero una clase de la tabla.", "Aviso", JOptionPane.WARNING_MESSAGE);
            return;
        }

        int claseId = Integer.parseInt(tblClases.getValueAt(fila, 0).toString());
        AsistenciaController asistenciaCtrl = new AsistenciaController();
        AsistenciaController.OpcionFalta[] faltas = asistenciaCtrl.obtenerFaltasPorClase(claseId);

        if (faltas.length == 0) {
            JOptionPane.showMessageDialog(this, "No hay faltas registradas en esta clase.", "Sin faltas", JOptionPane.INFORMATION_MESSAGE);
            return;
        }

        AsistenciaController.OpcionFalta seleccionada = (AsistenciaController.OpcionFalta) JOptionPane.showInputDialog(
            this,
            "Selecciona el alumno y fecha de la falta a justificar:",
            "Justificar falta",
            JOptionPane.QUESTION_MESSAGE,
            null,
            faltas,
            faltas[0]
        );

        if (seleccionada != null) {
            JustificarJD ventana = new JustificarJD(this, true, seleccionada.asistenciaId, seleccionada.etiqueta);
            ventana.setLocationRelativeTo(this);
            ventana.setVisible(true);
        }
    }//GEN-LAST:event_btnJustificarFaltaActionPerformed

    private void btnRegistrarSalidaActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnRegistrarSalidaActionPerformed
        procesarRegistroAsistencia(false);
    }//GEN-LAST:event_btnRegistrarSalidaActionPerformed

    private void btnEnviarCorreoMouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_btnEnviarCorreoMouseClicked
        String correo = usuarioLogueado.getEmail();

        if (correo == null || correo.trim().isEmpty()) {
            JOptionPane.showMessageDialog(this, "El usuario no tiene un correo registrado.");
            return;
        }

        EnviarCorreoJD ventana = new EnviarCorreoJD(this, true);
        ventana.setCorreoMaestro(correo);
        ventana.setLocationRelativeTo(this);
        ventana.setVisible(true);
        
    }//GEN-LAST:event_btnEnviarCorreoMouseClicked

    private void JMSalirActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_JMSalirActionPerformed

        //this.setVisible(false);/
        System.exit(0);
        
    }//GEN-LAST:event_JMSalirActionPerformed

    private void JMCerrarSesionActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_JMCerrarSesionActionPerformed
        int opcion = JOptionPane.showConfirmDialog(this,"¿Deseas cerrar sesión?" ,"Cerrar sesión", JOptionPane.YES_NO_OPTION);

        if (opcion == JOptionPane.YES_OPTION) {
            this.dispose();

            // Abrir nuevamente el inicio de sesión
            new Interfaz().setVisible(true);
        }
    }//GEN-LAST:event_JMCerrarSesionActionPerformed

    private void jMenu9MouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_jMenu9MouseClicked
        CarrerasJD ventana = new CarrerasJD(this, true);
        ventana.setVisible(true);
        
    }//GEN-LAST:event_jMenu9MouseClicked

    private void jMenu2MouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_jMenu2MouseClicked
        AlumnosJD ventana = new AlumnosJD(this, true);
        ventana.setVisible(true);
    }//GEN-LAST:event_jMenu2MouseClicked


    private void jMaestroMouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_jMaestroMouseClicked
        MaestrosJD dialog = new MaestrosJD(this, true);
        dialog.setLocationRelativeTo(this);
        dialog.setVisible(true);
    }//GEN-LAST:event_jMaestroMouseClicked

    private void btnRegistrarEntradaActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnRegistrarEntradaActionPerformed
        procesarRegistroAsistencia(true);
    }//GEN-LAST:event_btnRegistrarEntradaActionPerformed

    private void btnCerrarSesionActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnCerrarSesionActionPerformed
        JMCerrarSesionActionPerformed(evt);
    }//GEN-LAST:event_btnCerrarSesionActionPerformed

    private void jMenu8MouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_jMenu8MouseClicked
        // TODO add your handling code here:
        ClasesJD ventana = new ClasesJD(this, true);
        ventana.setVisible(true);

        ClasesController cc = new ClasesController();
        cc.llenarTablaPrincipal(tblClases, cc.listar());
    }//GEN-LAST:event_jMenu8MouseClicked

    private void btnConsultarHistorialActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnConsultarHistorialActionPerformed
        Clases clase = obtenerClaseSeleccionada();
        if (clase == null) {
            return;
        }

        mx.pitalla.controldeasistencia.models.AsistenciaModel modelo =
                new mx.pitalla.controldeasistencia.models.AsistenciaModel();
        java.util.List<Object[]> registros = modelo.obtenerHistorialPorClase(clase.getId());

        javax.swing.table.DefaultTableModel tablaModel = new javax.swing.table.DefaultTableModel(
                new Object[]{"Alumno", "Fecha", "Entrada", "Salida", "Estatus", "Motivo"}, 0
        );

        if (registros != null) {
            for (Object[] fila : registros) {
                tablaModel.addRow(fila);
            }
        }

        javax.swing.JTable tablaHistorial = new javax.swing.JTable(tablaModel);
        javax.swing.JScrollPane scroll = new javax.swing.JScrollPane(tablaHistorial);
        scroll.setPreferredSize(new java.awt.Dimension(650, 260));

        String tituloClase = clase.getMateria() != null ? clase.getMateria().getNombre() : "Clase #" + clase.getId();
        JOptionPane.showMessageDialog(
                this,
                scroll,
                "Historial de asistencia - " + tituloClase,
                JOptionPane.INFORMATION_MESSAGE
        );
    }//GEN-LAST:event_btnConsultarHistorialActionPerformed

    private void btnVerRegistroActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnVerRegistroActionPerformed
        btnConsultarHistorialActionPerformed(evt);
    }//GEN-LAST:event_btnVerRegistroActionPerformed

    private void mnMateriasMouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_mnMateriasMouseClicked
        MateriasJD dialog = new MateriasJD(this, true);
        dialog.setLocationRelativeTo(this);
        dialog.setVisible(true);
    }//GEN-LAST:event_mnMateriasMouseClicked

    private void mnAlumnosClasesMouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_mnAlumnosClasesMouseClicked
        AlumnosClasesJD dialog = new AlumnosClasesJD(this, true);
        dialog.setLocationRelativeTo(this);
        dialog.setVisible(true);
    }//GEN-LAST:event_mnAlumnosClasesMouseClicked




    /**
     * @param args the command line arguments
     */
    public static void main(String args[]) {
        /* Set the Nimbus look and feel */
        //<editor-fold defaultstate="collapsed" desc=" Look and feel setting code (optional) ">
        /* If Nimbus (introduced in Java SE 6) is not available, stay with the default look and feel.
         * For details see http://download.oracle.com/javase/tutorial/uiswing/lookandfeel/plaf.html 
         */
        try {
            for (javax.swing.UIManager.LookAndFeelInfo info : javax.swing.UIManager.getInstalledLookAndFeels()) {
                if ("Nimbus".equals(info.getName())) {
                    javax.swing.UIManager.setLookAndFeel(info.getClassName());
                    break;
                }
            }
        } catch (ReflectiveOperationException | javax.swing.UnsupportedLookAndFeelException ex) {
            logger.log(java.util.logging.Level.SEVERE, null, ex);
        }
        //</editor-fold>

        /* Create and display the form */
        java.awt.EventQueue.invokeLater(() -> new Interfaz().setVisible(true));
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JMenuItem JMCerrarSesion;
    private javax.swing.JMenuItem JMSalir;
    private javax.swing.JButton btnCerrarSesion;
    private javax.swing.JButton btnConsultarHistorial;
    private javax.swing.JButton btnEnviarCorreo;
    private javax.swing.JButton btnJustificarFalta;
    private javax.swing.JButton btnRegistrarEntrada;
    private javax.swing.JButton btnRegistrarSalida;
    private javax.swing.JButton btnVerRegistro;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JLabel jLabel10;
    private javax.swing.JLabel jLabel2;
    private javax.swing.JLabel jLabel3;
    private javax.swing.JLabel jLabel4;
    private javax.swing.JLabel jLabel5;
    private javax.swing.JLabel jLabel6;
    private javax.swing.JLabel jLabel7;
    private javax.swing.JLabel jLabel8;
    private javax.swing.JLabel jLabel9;
    private javax.swing.JMenu jMaestro;
    private javax.swing.JMenu jMenu1;
    private javax.swing.JMenu jMenu2;
    private javax.swing.JMenu jMenu4;
    private javax.swing.JMenu jMenu5;
    private javax.swing.JMenu jMenu8;
    private javax.swing.JMenu jMenu9;
    private javax.swing.JMenuBar jMenuBar1;
    private javax.swing.JMenuBar jMenuBar2;
    private javax.swing.JPanel jPanel1;
    private javax.swing.JPanel jPanel2;
    private javax.swing.JPanel jPanel3;
    private javax.swing.JPanel jPanel4;
    private javax.swing.JPanel jPanel5;
    private javax.swing.JPanel jPanel6;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JMenu mnAlumnosClases;
    private javax.swing.JMenu mnMaterias;
    private javax.swing.JTable tblClases;
    // End of variables declaration//GEN-END:variables
}
