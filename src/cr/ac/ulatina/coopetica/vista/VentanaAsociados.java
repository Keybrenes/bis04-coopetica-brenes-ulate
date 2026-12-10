package cr.ac.ulatina.coopetica.vista;

import cr.ac.ulatina.coopetica.modelo.Asociado;
import cr.ac.ulatina.coopetica.modelo.Sucursal;
import cr.ac.ulatina.coopetica.servicio.ServicioAsociados;
import cr.ac.ulatina.coopetica.servicio.ServicioSucursales;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.awt.Font;

import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;

/**
 * Ventana para administrar los asociados de CoopeTica.
 */
public class VentanaAsociados extends JFrame {

    private final ServicioAsociados servicioAsociados;
    private final ServicioSucursales servicioSucursales;

    private JTextField txtCedula;
    private JTextField txtNombre;
    private JTextField txtApellidos;
    private JTextField txtTelefono;
    private JTextField txtCorreo;

    private JComboBox<Sucursal> cmbSucursal;

    private JTable tablaAsociados;
    private DefaultTableModel modeloTabla;

    private JButton btnRegistrar;
    private JButton btnEliminar;
    private JButton btnLimpiar;

    /**
     * Crea la ventana de administración de asociados.
     *
     * @param servicioAsociados servicio que registra y elimina asociados
     * @param servicioSucursales servicio que provee las sucursales disponibles
     */
    public VentanaAsociados(
            ServicioAsociados servicioAsociados,
            ServicioSucursales servicioSucursales) {

        this.servicioAsociados = servicioAsociados;
        this.servicioSucursales = servicioSucursales;

        setTitle("Administración de Asociados - CoopeTica");
        setSize(1000, 650);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);

        inicializarComponentes();
        actualizarSucursales();
        actualizarTabla();
    }

    /**
     * Inicializa los componentes gráficos.
     */
    private void inicializarComponentes() {

        setLayout(new BorderLayout(10, 10));

        // Título
        JLabel lblTitulo = new JLabel(
                "REGISTRO DE ASOCIADOS",
                SwingConstants.CENTER
        );

        lblTitulo.setFont(new Font("Arial", Font.BOLD, 22));
        lblTitulo.setBorder(BorderFactory.createEmptyBorder(15, 5, 15, 5));

        add(lblTitulo, BorderLayout.NORTH);

        // Panel principal del formulario
        JPanel panelFormulario = new JPanel(new GridLayout(6, 2, 10, 10));

        panelFormulario.setBorder(
                BorderFactory.createTitledBorder("Datos del asociado"));

        txtCedula = new JTextField();
        txtNombre = new JTextField();
        txtApellidos = new JTextField();
        txtTelefono = new JTextField();
        txtCorreo = new JTextField();

        cmbSucursal = new JComboBox<>();

        panelFormulario.add(new JLabel("Cédula:"));
        panelFormulario.add(txtCedula);

        panelFormulario.add(new JLabel("Nombre:"));
        panelFormulario.add(txtNombre);

        panelFormulario.add(new JLabel("Apellidos:"));
        panelFormulario.add(txtApellidos);

        panelFormulario.add(new JLabel("Teléfono:"));
        panelFormulario.add(txtTelefono);

        panelFormulario.add(new JLabel("Correo electrónico:"));
        panelFormulario.add(txtCorreo);

        panelFormulario.add(new JLabel("Sucursal:"));
        panelFormulario.add(cmbSucursal);

        // Botones
        btnRegistrar = new JButton("Registrar asociado");
        btnEliminar = new JButton("Eliminar asociado");
        btnLimpiar = new JButton("Limpiar");

        JPanel panelBotones = new JPanel(new FlowLayout(FlowLayout.CENTER, 15, 10));

        panelBotones.add(btnRegistrar);
        panelBotones.add(btnEliminar);
        panelBotones.add(btnLimpiar);

        // Panel superior: formulario y botones
        JPanel panelSuperior = new JPanel(new BorderLayout(5, 5));

        panelSuperior.setBorder(
                BorderFactory.createEmptyBorder(5, 10, 5, 10));

        panelSuperior.add(panelFormulario, BorderLayout.CENTER);
        panelSuperior.add(panelBotones, BorderLayout.SOUTH);

        // Tabla de asociados
        modeloTabla = new DefaultTableModel(
                new Object[]{
                    "Número",
                    "Cédula",
                    "Nombre",
                    "Apellidos",
                    "Teléfono",
                    "Correo",
                    "Sucursal"
                }, 0) {

            /**
             * Impide editar las celdas de la tabla.
             */
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        tablaAsociados = new JTable(modeloTabla);

        tablaAsociados.setSelectionMode(
                ListSelectionModel.SINGLE_SELECTION);

        tablaAsociados.setRowHeight(25);

        JScrollPane scrollTabla = new JScrollPane(tablaAsociados);

        scrollTabla.setBorder(
                BorderFactory.createTitledBorder("Asociados registrados"));

        // Distribución CORRECTA de la ventana
        JPanel panelContenido = new JPanel(new BorderLayout(10, 10));

        panelContenido.add(panelSuperior, BorderLayout.NORTH);
        panelContenido.add(scrollTabla, BorderLayout.CENTER);

        add(panelContenido, BorderLayout.CENTER);

        // Eventos de los botones
        btnRegistrar.addActionListener(e -> registrarAsociado());

        btnEliminar.addActionListener(e -> eliminarAsociado());

        btnLimpiar.addActionListener(e -> limpiarFormulario());

        // Actualizar sucursales al volver a activar la ventana
        addWindowListener(new WindowAdapter() {

            /**
             * Recarga las sucursales cada vez que la ventana se activa.
             */
            @Override
            public void windowActivated(WindowEvent e) {
                actualizarSucursales();
            }
        });
    }

    /**
     * Carga las sucursales disponibles en el selector.
     */
    private void actualizarSucursales() {

        Sucursal seleccionada =
                (Sucursal) cmbSucursal.getSelectedItem();

        cmbSucursal.removeAllItems();

        for (Sucursal sucursal : servicioSucursales.listarSucursales()) {
            cmbSucursal.addItem(sucursal);
        }

        if (seleccionada != null) {

            for (int i = 0; i < cmbSucursal.getItemCount(); i++) {

                if (cmbSucursal.getItemAt(i).getCodigo()
                        .equals(seleccionada.getCodigo())) {

                    cmbSucursal.setSelectedIndex(i);
                    break;
                }
            }
        }
    }

    /**
     * Registra un nuevo asociado.
     */
    private void registrarAsociado() {

        String cedula = txtCedula.getText().trim();
        String nombre = txtNombre.getText().trim();
        String apellidos = txtApellidos.getText().trim();
        String telefono = txtTelefono.getText().trim();
        String correo = txtCorreo.getText().trim();

        Sucursal sucursal =
                (Sucursal) cmbSucursal.getSelectedItem();

        // Validación de campos obligatorios
        if (cedula.isEmpty()
                || nombre.isEmpty()
                || apellidos.isEmpty()) {

            mostrarError(
                    "Debe completar la cédula, el nombre y los apellidos.");

            return;
        }

        // Validación de sucursal
        if (sucursal == null) {

            mostrarError(
                    "Debe registrar una sucursal antes de registrar un asociado.");

            return;
        }

        try {

            Asociado asociado = servicioAsociados.registrarAsociado(
                    cedula,
                    nombre,
                    apellidos,
                    telefono.isEmpty() ? null : telefono,
                    correo.isEmpty() ? null : correo,
                    sucursal
            );

            JOptionPane.showMessageDialog(
                    this,
                    "Asociado registrado correctamente.\n\n"
                    + "Número de asociado: "
                    + asociado.getNumeroAsociado(),
                    "Registro exitoso",
                    JOptionPane.INFORMATION_MESSAGE
            );

            limpiarFormulario();
            actualizarTabla();

        } catch (IllegalArgumentException ex) {

            mostrarError(ex.getMessage());
        }
    }

    /**
     * Elimina el asociado seleccionado.
     */
    private void eliminarAsociado() {

        int fila = tablaAsociados.getSelectedRow();

        if (fila == -1) {

            mostrarError("Seleccione un asociado de la tabla.");

            return;
        }

        String cedula = modeloTabla.getValueAt(fila, 1).toString();

        int confirmacion = JOptionPane.showConfirmDialog(
                this,
                "¿Está seguro de que desea eliminar este asociado?",
                "Confirmar eliminación",
                JOptionPane.YES_NO_OPTION
        );

        if (confirmacion != JOptionPane.YES_OPTION) {
            return;
        }

        try {

            boolean eliminado =
                    servicioAsociados.eliminarAsociado(cedula);

            if (eliminado) {

                JOptionPane.showMessageDialog(
                        this,
                        "Asociado eliminado correctamente.",
                        "Eliminación exitosa",
                        JOptionPane.INFORMATION_MESSAGE
                );
            }

            actualizarTabla();

        } catch (IllegalStateException ex) {

            mostrarError(ex.getMessage());
        }
    }

    /**
     * Actualiza la tabla con los asociados registrados.
     */
    private void actualizarTabla() {

        modeloTabla.setRowCount(0);

        for (Asociado asociado : servicioAsociados.listarAsociados()) {

            modeloTabla.addRow(new Object[]{
                asociado.getNumeroAsociado(),
                asociado.getCedula(),
                asociado.getNombre(),
                asociado.getApellidos(),
                asociado.getTelefono(),
                asociado.getCorreo(),
                asociado.getSucursal().getNombre()
            });
        }
    }

    /**
     * Limpia los campos del formulario.
     */
    private void limpiarFormulario() {

        txtCedula.setText("");
        txtNombre.setText("");
        txtApellidos.setText("");
        txtTelefono.setText("");
        txtCorreo.setText("");

        if (cmbSucursal.getItemCount() > 0) {
            cmbSucursal.setSelectedIndex(0);
        }

        txtCedula.requestFocus();
    }

    /**
     * Muestra mensajes de error.
     */
    private void mostrarError(String mensaje) {

        JOptionPane.showMessageDialog(
                this,
                mensaje,
                "Error",
                JOptionPane.ERROR_MESSAGE
        );
    }
}