/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/JDialog.java to edit this template
 */
package mx.pitalla.controldeasistencia;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import javax.swing.JOptionPane;
import javax.swing.ListSelectionModel;
import mx.pitalla.controldeasistencia.controllers.ClasesController;
import mx.pitalla.controldeasistencia.entities.Clases;
import mx.pitalla.controldeasistencia.entities.Maestro;
import mx.pitalla.controldeasistencia.entities.Materia;
/**
 *
 * @author puma_
 */
public class ClasesJD extends javax.swing.JDialog {
    
    private static final java.util.logging.Logger logger = java.util.logging.Logger.getLogger(ClasesJD.class.getName());
    private final ClasesController clasesController = new ClasesController();
    private ArrayList<Materia> listaMaterias = new ArrayList<>();
    private ArrayList<Maestro> listaMaestros = new ArrayList<>();
    private Clases claseSeleccionada = new Clases();

    public ClasesJD(java.awt.Frame parent, boolean modal) {
        super(parent, modal);
        initComponents();
        setLocationRelativeTo(parent);

        //Evita que se editen celdas con doble clic y permite solo una fila seleccionada
        jTable1.setDefaultEditor(Object.class, null);
        jTable1.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        cargarMaterias();
        cargarMaestros();
        cargarTabla();

        btnActualizarClases.setVisible(false);
        btnCancelarClases.setVisible(false);
    }

    private void cargarTabla() {
        try {
            clasesController.llenarTabla(jTable1);
        } catch (Exception e) {
            logger.log(java.util.logging.Level.SEVERE, "Error al cargar tabla de clases", e);
            JOptionPane.showMessageDialog(
                this,
                "No se pudieron cargar las clases desde la base de datos.",
                "Error de conexión",
                JOptionPane.ERROR_MESSAGE
            );
        }
    }

    private void cargarMaterias() {
        try {
            cmbMateria.removeAllItems();
            listaMaterias = clasesController.listarMaterias();
            if (listaMaterias != null) {
                for (Materia m : listaMaterias) {
                    cmbMateria.addItem(m.getNombre());
                }
            }
            cmbMateria.setSelectedIndex(-1);
        } catch (Exception e) {
            logger.log(java.util.logging.Level.SEVERE, "Error al cargar materias", e);
            JOptionPane.showMessageDialog(
                this,
                "Error al cargar el catálogo de materias.",
                "Error",
                JOptionPane.ERROR_MESSAGE
            );
        }
    }

    private void cargarMaestros() {
        try {
            cmbMaestro.removeAllItems();
            listaMaestros = clasesController.listarMaestros();
            if (listaMaestros != null) {
                for (Maestro ma : listaMaestros) {
                    cmbMaestro.addItem(ma.getNombre());
                }
            }
            cmbMaestro.setSelectedIndex(-1);
        } catch (Exception e) {
            logger.log(java.util.logging.Level.SEVERE, "Error al cargar maestros", e);
            JOptionPane.showMessageDialog(
                this,
                "Error al cargar el catálogo de maestros.", "Error",
                JOptionPane.ERROR_MESSAGE
            );
        }
    }

    private void seleccionarMateria(int id) {
        for (int i = 0; i < listaMaterias.size(); i++) {
            if (listaMaterias.get(i).getId() == id) {
                cmbMateria.setSelectedIndex(i);
                return;
            }
        }
        cmbMateria.setSelectedIndex(-1);
    }

    private void seleccionarMaestro(int id) {
        for (int i = 0; i < listaMaestros.size(); i++) {
            if (listaMaestros.get(i).getId() == id) {
                cmbMaestro.setSelectedIndex(i);
                return;
            }
        }
        cmbMaestro.setSelectedIndex(-1);
    }

    public void reiniciar() {
        cmbMateria.setSelectedIndex(-1);
        cmbMaestro.setSelectedIndex(-1);
        txtHorario.setText("");
        txtAula.setText("");
        txtDias.setText("");
        txtCiclo.setText("");
        txtCosto.setText("");
        
        if (cmbModalidad.getItemCount() > 0) {
            cmbModalidad.setSelectedIndex(0);
        }

        jTable1.clearSelection();
        claseSeleccionada = new Clases();

        btnActualizarClases.setVisible(false);
        btnCancelarClases.setVisible(false);
        btnGuardarClases.setVisible(true);
    }

    /**
     * Valida todos los campos del formulario y construye el objeto Clases.
     * Regresa null si algún dato es inválido (mostrando el aviso correspondiente).
     */
    private Clases validarYConstruirClase(int id) {
        //Materia
        int idxMateria = cmbMateria.getSelectedIndex();
        if (idxMateria < 0 || idxMateria >= listaMaterias.size()) {
            JOptionPane.showMessageDialog(this, "Selecciona una materia.", "Validación", JOptionPane.WARNING_MESSAGE);
            cmbMateria.requestFocus();
            return null;
        }

        // Maestro
        int idxMaestro = cmbMaestro.getSelectedIndex();
        if (idxMaestro < 0 || idxMaestro >= listaMaestros.size()) {
            JOptionPane.showMessageDialog(this, "Selecciona un maestro.", "Validación", JOptionPane.WARNING_MESSAGE);
            cmbMaestro.requestFocus();
            return null;
        }

        //Horario (formato HH:mm-HH:mm y hora fin > hora inicio)
        String horarioTexto = txtHorario.getText().trim();
        if (horarioTexto.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Ingresa el horario (ejemplo: 08:00-09:30).", "Validación", JOptionPane.WARNING_MESSAGE);
            txtHorario.requestFocus();
            return null;
        }
        String horario;
        try {
            String[] partes = horarioTexto.split("-");
            if (partes.length != 2) {
                throw new DateTimeParseException("Falta separador '-'", horarioTexto, 0);
            }
            DateTimeFormatter lector = DateTimeFormatter.ofPattern("H:mm");
            DateTimeFormatter salida = DateTimeFormatter.ofPattern("HH:mm");
            LocalTime inicio = LocalTime.parse(partes[0].trim(), lector);
            LocalTime fin = LocalTime.parse(partes[1].trim(), lector);

            if (!fin.isAfter(inicio)) {
                JOptionPane.showMessageDialog(this, "La hora de fin debe ser posterior a la hora de inicio.", "Validación", JOptionPane.WARNING_MESSAGE);
                txtHorario.requestFocus();
                return null;
            }
            horario = inicio.format(salida) + "-" + fin.format(salida);
        } catch (DateTimeParseException e) {
            JOptionPane.showMessageDialog(this, "Formato de horario inválido. Usa HH:mm-HH:mm (ejemplo: 08:00-09:30).", "Validación", JOptionPane.WARNING_MESSAGE);
            txtHorario.requestFocus();
            return null;
        }

        //Aula
        String aula = txtAula.getText().trim();
        if (aula.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Ingresa el número de aula (ejemplo: LV-1800).", "Validación", JOptionPane.WARNING_MESSAGE);
            txtAula.requestFocus();
            return null;
        }
        if (aula.length() > 30 || !aula.matches("^[a-zA-Z0-9\\s\\-]+$")) {
            JOptionPane.showMessageDialog(this, "El aula solo puede contener letras, números, espacios o guiones (máximo 30 caracteres).", "Validación", JOptionPane.WARNING_MESSAGE);
            txtAula.requestFocus();
            return null;
        }

        //Días de la semana
        String dias = txtDias.getText().trim();
        if (dias.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Ingresa los días de la semana (ejemplo: Lunes, Miércoles, Viernes).", "Validación", JOptionPane.WARNING_MESSAGE);
            txtDias.requestFocus();
            return null;
        }
        if (dias.length() > 60 || !dias.matches("^[a-zA-ZáéíóúÁÉÍÓÚñÑ\\s,\\-]+$")) {
            JOptionPane.showMessageDialog(this, "El campo Días solo puede contener letras, espacios, comas y guiones (máximo 60 caracteres).", "Validación", JOptionPane.WARNING_MESSAGE);
            txtDias.requestFocus();
            return null;
        }

        //Ciclo escolar
        String ciclo = txtCiclo.getText().trim();
        if (ciclo.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Ingresa el ciclo escolar (ejemplo: Ago-Dic 2026).", "Validación", JOptionPane.WARNING_MESSAGE);
            txtCiclo.requestFocus();
            return null;
        }
        if (ciclo.length() < 4 || ciclo.length() > 40 || !ciclo.matches("^[a-zA-Z0-9áéíóúÁÉÍÓÚñÑ\\s\\-/]+$")) {
            JOptionPane.showMessageDialog(this, "El ciclo escolar debe tener entre 4 y 40 caracteres válidos (ejemplo: Ago-Dic 2026).", "Validación", JOptionPane.WARNING_MESSAGE);
            txtCiclo.requestFocus();
            return null;
        }

        //Modalidad
        Object modalidadObj = cmbModalidad.getSelectedItem();
        if (modalidadObj == null || modalidadObj.toString().trim().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Selecciona una modalidad.", "Validación", JOptionPane.WARNING_MESSAGE);
            cmbModalidad.requestFocus();
            return null;
        }

        //Costo
        String costoTexto = txtCosto.getText().trim();
        if (costoTexto.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Ingresa el costo de la clase.", "Validación", JOptionPane.WARNING_MESSAGE);
            txtCosto.requestFocus();
            return null;
        }
        double costo;
        try {
            costo = Double.parseDouble(costoTexto);
            if (Double.isNaN(costo) || Double.isInfinite(costo) || costo < 0) {
                JOptionPane.showMessageDialog(this, "El costo debe ser un número mayor o igual a 0.", "Validación", JOptionPane.WARNING_MESSAGE);
                txtCosto.requestFocus();
                return null;
            }
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "El costo debe ser un número válido (ejemplo: 1500 o 1500.50).", "Validación", JOptionPane.WARNING_MESSAGE);
            txtCosto.requestFocus();
            return null;
        }

        return new Clases(
            id, listaMaterias.get(idxMateria), listaMaestros.get(idxMaestro),
            horario, aula, dias, costo, ciclo, modalidadObj.toString().trim());
        }
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        jTextField3 = new javax.swing.JTextField();
        jPanel2 = new javax.swing.JPanel();
        jLabel7 = new javax.swing.JLabel();
        jLabel8 = new javax.swing.JLabel();
        btnEditarClases = new javax.swing.JButton();
        btnEliminarClases = new javax.swing.JButton();
        jLabel6 = new javax.swing.JLabel();
        jPanel3 = new javax.swing.JPanel();
        jLabel5 = new javax.swing.JLabel();
        jLabel10 = new javax.swing.JLabel();
        jLabel1 = new javax.swing.JLabel();
        jLabel2 = new javax.swing.JLabel();
        jLabel3 = new javax.swing.JLabel();
        jLabel4 = new javax.swing.JLabel();
        jLabel9 = new javax.swing.JLabel();
        jLabel11 = new javax.swing.JLabel();
        jLabel12 = new javax.swing.JLabel();
        jLabel13 = new javax.swing.JLabel();
        cmbMateria = new javax.swing.JComboBox<>();
        cmbMaestro = new javax.swing.JComboBox<>();
        txtAula = new javax.swing.JTextField();
        txtHorario = new javax.swing.JTextField();
        txtDias = new javax.swing.JTextField();
        txtCiclo = new javax.swing.JTextField();
        cmbModalidad = new javax.swing.JComboBox<>();
        txtCosto = new javax.swing.JTextField();
        btnActualizarClases = new javax.swing.JButton();
        btnCancelarClases = new javax.swing.JButton();
        btnGuardarClases = new javax.swing.JButton();
        jScrollPane1 = new javax.swing.JScrollPane();
        jTable1 = new javax.swing.JTable();

        jTextField3.setText("jTextField1");

        setDefaultCloseOperation(javax.swing.WindowConstants.DISPOSE_ON_CLOSE);
        setMaximumSize(new java.awt.Dimension(1116, 740));
        setPreferredSize(new java.awt.Dimension(1116, 740));

        jPanel2.setBackground(new java.awt.Color(21, 92, 197));
        jPanel2.setBorder(javax.swing.BorderFactory.createTitledBorder(null, "", javax.swing.border.TitledBorder.DEFAULT_JUSTIFICATION, javax.swing.border.TitledBorder.DEFAULT_POSITION, new java.awt.Font("Segoe UI", 0, 12), new java.awt.Color(255, 255, 255))); // NOI18N

        jLabel7.setBackground(new java.awt.Color(255, 255, 255));
        jLabel7.setFont(new java.awt.Font("ITF Devanagari", 1, 24)); // NOI18N
        jLabel7.setForeground(new java.awt.Color(255, 255, 255));
        jLabel7.setText("CONTROL DE ASISTENCIA");

        jLabel8.setBackground(new java.awt.Color(255, 255, 255));
        jLabel8.setFont(new java.awt.Font("ITF Devanagari", 1, 18)); // NOI18N
        jLabel8.setForeground(new java.awt.Color(255, 255, 255));
        jLabel8.setText("Instituto Tecnologico de Sonora");

        btnEditarClases.setBackground(new java.awt.Color(255, 226, 38));
        btnEditarClases.setFont(new java.awt.Font("ITF Devanagari Marathi", 1, 14)); // NOI18N
        btnEditarClases.setForeground(new java.awt.Color(33, 33, 126));
        btnEditarClases.setText("Editar");
        btnEditarClases.setBorderPainted(false);
        btnEditarClases.addActionListener(this::btnEditarClasesActionPerformed);

        btnEliminarClases.setBackground(new java.awt.Color(197, 77, 77));
        btnEliminarClases.setFont(new java.awt.Font("ITF Devanagari Marathi", 1, 14)); // NOI18N
        btnEliminarClases.setForeground(new java.awt.Color(33, 33, 126));
        btnEliminarClases.setText("Eliminar");
        btnEliminarClases.setBorderPainted(false);
        btnEliminarClases.addActionListener(this::btnEliminarClasesActionPerformed);

        jLabel6.setText("jLabel6");

        javax.swing.GroupLayout jPanel2Layout = new javax.swing.GroupLayout(jPanel2);
        jPanel2.setLayout(jPanel2Layout);
        jPanel2Layout.setHorizontalGroup(
            jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel2Layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jLabel6, javax.swing.GroupLayout.PREFERRED_SIZE, 283, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(jPanel2Layout.createSequentialGroup()
                        .addGap(18, 18, 18)
                        .addComponent(jLabel8))
                    .addGroup(jPanel2Layout.createSequentialGroup()
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(jLabel7)))
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
            .addGroup(jPanel2Layout.createSequentialGroup()
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addComponent(btnEditarClases, javax.swing.GroupLayout.PREFERRED_SIZE, 120, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(18, 18, 18)
                .addComponent(btnEliminarClases, javax.swing.GroupLayout.PREFERRED_SIZE, 116, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(40, 40, 40))
        );
        jPanel2Layout.setVerticalGroup(
            jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel2Layout.createSequentialGroup()
                .addGap(17, 17, 17)
                .addComponent(jLabel7)
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
            .addGroup(jPanel2Layout.createSequentialGroup()
                .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(jPanel2Layout.createSequentialGroup()
                        .addGap(61, 61, 61)
                        .addComponent(jLabel8))
                    .addGroup(jPanel2Layout.createSequentialGroup()
                        .addContainerGap()
                        .addComponent(jLabel6, javax.swing.GroupLayout.PREFERRED_SIZE, 95, javax.swing.GroupLayout.PREFERRED_SIZE)))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(btnEditarClases)
                    .addComponent(btnEliminarClases))
                .addGap(47, 47, 47))
        );

        jPanel3.setBackground(new java.awt.Color(77, 106, 197));

        jLabel5.setBackground(new java.awt.Color(255, 255, 255));
        jLabel5.setFont(new java.awt.Font("ITF Devanagari", 1, 18)); // NOI18N
        jLabel5.setForeground(new java.awt.Color(255, 255, 255));
        jLabel5.setText("Clases");

        jLabel10.setBackground(new java.awt.Color(255, 255, 255));
        jLabel10.setFont(new java.awt.Font("ITF Devanagari", 1, 14)); // NOI18N
        jLabel10.setForeground(new java.awt.Color(255, 255, 255));
        jLabel10.setText("Arturo.garcia90476@potros.itson.edu.mx");

        javax.swing.GroupLayout jPanel3Layout = new javax.swing.GroupLayout(jPanel3);
        jPanel3.setLayout(jPanel3Layout);
        jPanel3Layout.setHorizontalGroup(
            jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel3Layout.createSequentialGroup()
                .addGap(14, 14, 14)
                .addComponent(jLabel5)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addComponent(jLabel10)
                .addGap(25, 25, 25))
        );
        jPanel3Layout.setVerticalGroup(
            jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel3Layout.createSequentialGroup()
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addGroup(jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jLabel5)
                    .addComponent(jLabel10))
                .addContainerGap())
        );

        jLabel1.setFont(new java.awt.Font("Segoe UI", 1, 18)); // NOI18N
        jLabel1.setForeground(new java.awt.Color(0, 0, 51));
        jLabel1.setText("Materia\n");

        jLabel2.setFont(new java.awt.Font("Segoe UI", 1, 18)); // NOI18N
        jLabel2.setForeground(new java.awt.Color(0, 0, 51));
        jLabel2.setText("Maestro");

        jLabel3.setFont(new java.awt.Font("Segoe UI", 1, 18)); // NOI18N
        jLabel3.setForeground(new java.awt.Color(0, 0, 51));
        jLabel3.setText("Horario");

        jLabel4.setFont(new java.awt.Font("Segoe UI", 1, 18)); // NOI18N
        jLabel4.setForeground(new java.awt.Color(0, 0, 51));
        jLabel4.setText("Aula ");

        jLabel9.setFont(new java.awt.Font("Segoe UI", 1, 18)); // NOI18N
        jLabel9.setForeground(new java.awt.Color(0, 0, 51));
        jLabel9.setText("Dias");

        jLabel11.setFont(new java.awt.Font("Segoe UI", 1, 18)); // NOI18N
        jLabel11.setForeground(new java.awt.Color(0, 0, 51));
        jLabel11.setText("Ciclo Escolar");

        jLabel12.setFont(new java.awt.Font("Segoe UI", 1, 18)); // NOI18N
        jLabel12.setForeground(new java.awt.Color(0, 0, 51));
        jLabel12.setText("Modalidad");

        jLabel13.setFont(new java.awt.Font("Segoe UI", 1, 18)); // NOI18N
        jLabel13.setForeground(new java.awt.Color(0, 0, 51));
        jLabel13.setText("Costo");

        cmbMaestro.addActionListener(this::cmbMaestroActionPerformed);

        txtDias.addActionListener(this::txtDiasActionPerformed);

        cmbModalidad.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Presencial", "Virtual" }));

        btnActualizarClases.setBackground(new java.awt.Color(0, 0, 102));
        btnActualizarClases.setFont(new java.awt.Font("Helvetica Neue", 1, 18)); // NOI18N
        btnActualizarClases.setForeground(new java.awt.Color(255, 255, 255));
        btnActualizarClases.setText("Actualizar");
        btnActualizarClases.setBorder(new javax.swing.border.SoftBevelBorder(javax.swing.border.BevelBorder.RAISED));
        btnActualizarClases.addActionListener(this::btnActualizarClasesActionPerformed);

        btnCancelarClases.setBackground(new java.awt.Color(51, 153, 255));
        btnCancelarClases.setFont(new java.awt.Font("Helvetica Neue", 1, 18)); // NOI18N
        btnCancelarClases.setForeground(new java.awt.Color(255, 255, 255));
        btnCancelarClases.setText("Cancelar");
        btnCancelarClases.setBorder(new javax.swing.border.SoftBevelBorder(javax.swing.border.BevelBorder.RAISED));
        btnCancelarClases.addActionListener(this::btnCancelarClasesActionPerformed);

        btnGuardarClases.setBackground(new java.awt.Color(0, 102, 0));
        btnGuardarClases.setFont(new java.awt.Font("Helvetica Neue", 1, 18)); // NOI18N
        btnGuardarClases.setForeground(new java.awt.Color(255, 255, 255));
        btnGuardarClases.setText("Guardar");
        btnGuardarClases.setBorder(new javax.swing.border.SoftBevelBorder(javax.swing.border.BevelBorder.RAISED));
        btnGuardarClases.addActionListener(this::btnGuardarClasesActionPerformed);

        jTable1.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {null, null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null, null}
            },
            new String [] {
                " id", "materia", "maestro", "Horario", "Aula", "dias", "ciclo_Escolar", "costo"
            }
        ));
        jScrollPane1.setViewportView(jTable1);

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(jPanel2, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
            .addComponent(jPanel3, javax.swing.GroupLayout.Alignment.TRAILING, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
            .addGroup(layout.createSequentialGroup()
                .addGap(20, 20, 20)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(layout.createSequentialGroup()
                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                                .addComponent(cmbModalidad, 0, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                                .addComponent(jLabel9)
                                .addComponent(jLabel12)
                                .addComponent(jLabel3)
                                .addComponent(jLabel1)
                                .addComponent(jLabel2)
                                .addComponent(txtHorario)
                                .addComponent(txtDias, javax.swing.GroupLayout.PREFERRED_SIZE, 124, javax.swing.GroupLayout.PREFERRED_SIZE))
                            .addComponent(btnActualizarClases, javax.swing.GroupLayout.PREFERRED_SIZE, 123, javax.swing.GroupLayout.PREFERRED_SIZE))
                        .addGap(22, 22, 22)
                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(btnCancelarClases, javax.swing.GroupLayout.PREFERRED_SIZE, 123, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                                .addComponent(txtCiclo)
                                .addComponent(txtAula)
                                .addComponent(jLabel4)
                                .addComponent(jLabel13)
                                .addComponent(jLabel11)
                                .addComponent(cmbMaestro, 0, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                                .addComponent(cmbMateria, 0, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                                .addComponent(txtCosto, javax.swing.GroupLayout.PREFERRED_SIZE, 124, javax.swing.GroupLayout.PREFERRED_SIZE))))
                    .addGroup(layout.createSequentialGroup()
                        .addGap(68, 68, 68)
                        .addComponent(btnGuardarClases, javax.swing.GroupLayout.PREFERRED_SIZE, 123, javax.swing.GroupLayout.PREFERRED_SIZE)))
                .addGap(18, 18, 18)
                .addComponent(jScrollPane1, javax.swing.GroupLayout.PREFERRED_SIZE, 717, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(19, Short.MAX_VALUE))
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addComponent(jPanel2, javax.swing.GroupLayout.PREFERRED_SIZE, 150, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(jPanel3, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(18, 18, 18)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(layout.createSequentialGroup()
                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addGroup(layout.createSequentialGroup()
                                .addComponent(jLabel1)
                                .addGap(0, 0, Short.MAX_VALUE))
                            .addComponent(cmbMateria))
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                            .addComponent(jLabel2)
                            .addComponent(cmbMaestro, javax.swing.GroupLayout.PREFERRED_SIZE, 31, javax.swing.GroupLayout.PREFERRED_SIZE))
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                            .addComponent(jLabel3)
                            .addComponent(jLabel4))
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                            .addComponent(txtAula, javax.swing.GroupLayout.PREFERRED_SIZE, 34, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(txtHorario, javax.swing.GroupLayout.PREFERRED_SIZE, 34, javax.swing.GroupLayout.PREFERRED_SIZE))
                        .addGap(17, 17, 17)
                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                            .addComponent(jLabel9)
                            .addComponent(jLabel11))
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                            .addComponent(txtDias, javax.swing.GroupLayout.PREFERRED_SIZE, 34, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(txtCiclo, javax.swing.GroupLayout.PREFERRED_SIZE, 34, javax.swing.GroupLayout.PREFERRED_SIZE))
                        .addGap(7, 7, 7)
                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                            .addComponent(jLabel12)
                            .addComponent(jLabel13))
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                            .addComponent(txtCosto)
                            .addComponent(cmbModalidad, javax.swing.GroupLayout.PREFERRED_SIZE, 34, javax.swing.GroupLayout.PREFERRED_SIZE))
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                            .addComponent(btnActualizarClases, javax.swing.GroupLayout.PREFERRED_SIZE, 45, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(btnCancelarClases, javax.swing.GroupLayout.PREFERRED_SIZE, 45, javax.swing.GroupLayout.PREFERRED_SIZE))
                        .addGap(18, 18, 18)
                        .addComponent(btnGuardarClases, javax.swing.GroupLayout.PREFERRED_SIZE, 45, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(20, 20, 20))
                    .addComponent(jScrollPane1, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(94, 94, 94))
        );

        pack();
    }// </editor-fold>//GEN-END:initComponents

    private void btnEditarClasesActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnEditarClasesActionPerformed
      int row = jTable1.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Selecciona una clase de la tabla para editar.", "Aviso", JOptionPane.WARNING_MESSAGE);
            return;
        }

        Object valorId = jTable1.getValueAt(row, 0);
        if (valorId == null) {
            JOptionPane.showMessageDialog(this, "La fila seleccionada no contiene un registro válido.", "Aviso", JOptionPane.WARNING_MESSAGE);
            return;
        }

        try {
            int id = Integer.parseInt(valorId.toString());
            Clases clase = clasesController.obtenerPorId(id);

            if (clase == null) {
                JOptionPane.showMessageDialog(this, "No se encontró la clase en la base de datos.", "Error", JOptionPane.ERROR_MESSAGE);
                cargarTabla();
                return;
            }

            claseSeleccionada = clase;
            btnActualizarClases.setVisible(true);
            btnCancelarClases.setVisible(true);
            btnGuardarClases.setVisible(false);

            if (clase.getMateria() != null) {
                seleccionarMateria(clase.getMateria().getId());
            } else {
                cmbMateria.setSelectedIndex(-1);
            }

            if (clase.getMaestro() != null) {
                seleccionarMaestro(clase.getMaestro().getId());
            } else {
                cmbMaestro.setSelectedIndex(-1);
            }

            txtHorario.setText(clase.getHorario() != null ? clase.getHorario() : "");
            txtAula.setText(clase.getNumeroAula() != null ? clase.getNumeroAula() : "");
            txtDias.setText(clase.getDiasSemana() != null ? clase.getDiasSemana() : "");
            txtCiclo.setText(clase.getCicloEscolar() != null ? clase.getCicloEscolar() : "");
            txtCosto.setText(String.valueOf(clase.getCosto()));
            cmbModalidad.setSelectedItem(clase.getModalidad());
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Ocurrió un error al cargar los datos de la clase.", "Error", JOptionPane.ERROR_MESSAGE);
        }
        
    }//GEN-LAST:event_btnEditarClasesActionPerformed

    private void btnEliminarClasesActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnEliminarClasesActionPerformed
    int row = jTable1.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Selecciona una clase de la tabla para eliminar.", "Aviso", JOptionPane.WARNING_MESSAGE);
            return;
        }

        Object valorId = jTable1.getValueAt(row, 0);
        if (valorId == null) {
            JOptionPane.showMessageDialog(this, "La fila seleccionada no contiene un registro válido.", "Aviso", JOptionPane.WARNING_MESSAGE);
            return;
        }

        int respuesta = JOptionPane.showConfirmDialog(
            this,
            "¿Deseas eliminar esta clase?",
            "Confirmar eliminación",
            JOptionPane.YES_NO_OPTION,
            JOptionPane.QUESTION_MESSAGE
        );

        if (respuesta == JOptionPane.YES_OPTION) {
            try {
                int id = Integer.parseInt(valorId.toString());
                if (clasesController.eliminar(id)) {
                    JOptionPane.showMessageDialog(this, "Clase eliminada exitosamente.", "Éxito", JOptionPane.INFORMATION_MESSAGE);
                    cargarTabla();
                    reiniciar();
                } else {
                    JOptionPane.showMessageDialog(
                        this,
                        "No se pudo eliminar la clase. Verifica si tiene asistencias o registros asociados.",
                        "Error",
                        JOptionPane.ERROR_MESSAGE
                    );
                }
            } catch (Exception e) {
                logger.log(java.util.logging.Level.SEVERE, "Error al eliminar clase", e);
                JOptionPane.showMessageDialog(this, "Ocurrió un error inesperado al eliminar la clase.", "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }//GEN-LAST:event_btnEliminarClasesActionPerformed

    private void cmbMaestroActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_cmbMaestroActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_cmbMaestroActionPerformed

    private void btnActualizarClasesActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnActualizarClasesActionPerformed
       if (claseSeleccionada == null || claseSeleccionada.getId() <= 0) {
            JOptionPane.showMessageDialog(this, "Primero selecciona una clase con el botón Editar.", "Aviso", JOptionPane.WARNING_MESSAGE);
            return;
        }

        Clases claseActualizada = validarYConstruirClase(claseSeleccionada.getId());
        if (claseActualizada == null) {
            return;
        }

        try {
            if (clasesController.actualizar(claseActualizada)) {
                JOptionPane.showMessageDialog(this, "Clase actualizada exitosamente.", "Éxito", JOptionPane.INFORMATION_MESSAGE);
                cargarTabla();
                reiniciar();
            } else {
                JOptionPane.showMessageDialog(this, "No se pudo actualizar la clase. Intenta nuevamente.", "Error", JOptionPane.ERROR_MESSAGE);
            }
        } catch (Exception e) {
            logger.log(java.util.logging.Level.SEVERE, "Error al actualizar clase", e);
            JOptionPane.showMessageDialog(this, "Ocurrió un error inesperado al actualizar la clase.", "Error", JOptionPane.ERROR_MESSAGE);
        }
    }//GEN-LAST:event_btnActualizarClasesActionPerformed

    private void btnCancelarClasesActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnCancelarClasesActionPerformed
        // TODO add your handling code here:
        reiniciar();
    }//GEN-LAST:event_btnCancelarClasesActionPerformed

    private void btnGuardarClasesActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnGuardarClasesActionPerformed
        // TODO add your handling code here:
        Clases nueva = validarYConstruirClase(0);
        if (nueva == null) {
            return;
        }

        try {
            if (clasesController.insertar(nueva)) {
                JOptionPane.showMessageDialog(this, "Clase guardada exitosamente.", "Éxito", JOptionPane.INFORMATION_MESSAGE);
                cargarTabla();
                reiniciar();
            } else {
                JOptionPane.showMessageDialog(this, "No se pudo guardar la clase en la base de datos.", "Error", JOptionPane.ERROR_MESSAGE);
            }
        } catch (Exception e) {
            logger.log(java.util.logging.Level.SEVERE, "Error al guardar clase", e);
            JOptionPane.showMessageDialog(this, "Ocurrió un error inesperado al guardar la clase.", "Error", JOptionPane.ERROR_MESSAGE);
        }
    }//GEN-LAST:event_btnGuardarClasesActionPerformed

    private void txtDiasActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_txtDiasActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_txtDiasActionPerformed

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

        /* Create and display the dialog */
        java.awt.EventQueue.invokeLater(new Runnable() {
            @Override
            public void run() {
                ClasesJD dialog = new ClasesJD(new javax.swing.JFrame(), true);
                dialog.addWindowListener(new java.awt.event.WindowAdapter() {
                    @Override
                    public void windowClosing(java.awt.event.WindowEvent e) {
                        System.exit(0);
                    }
                });
                dialog.setVisible(true);
            }
        });
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnActualizarClases;
    private javax.swing.JButton btnCancelarClases;
    private javax.swing.JButton btnEditarClases;
    private javax.swing.JButton btnEliminarClases;
    private javax.swing.JButton btnGuardarClases;
    private javax.swing.JComboBox<String> cmbMaestro;
    private javax.swing.JComboBox<String> cmbMateria;
    private javax.swing.JComboBox<String> cmbModalidad;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JLabel jLabel10;
    private javax.swing.JLabel jLabel11;
    private javax.swing.JLabel jLabel12;
    private javax.swing.JLabel jLabel13;
    private javax.swing.JLabel jLabel2;
    private javax.swing.JLabel jLabel3;
    private javax.swing.JLabel jLabel4;
    private javax.swing.JLabel jLabel5;
    private javax.swing.JLabel jLabel6;
    private javax.swing.JLabel jLabel7;
    private javax.swing.JLabel jLabel8;
    private javax.swing.JLabel jLabel9;
    private javax.swing.JPanel jPanel2;
    private javax.swing.JPanel jPanel3;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JTable jTable1;
    private javax.swing.JTextField jTextField3;
    private javax.swing.JTextField txtAula;
    private javax.swing.JTextField txtCiclo;
    private javax.swing.JTextField txtCosto;
    private javax.swing.JTextField txtDias;
    private javax.swing.JTextField txtHorario;
    // End of variables declaration//GEN-END:variables
}
