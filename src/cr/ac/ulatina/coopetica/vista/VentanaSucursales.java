/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package cr.ac.ulatina.coopetica.vista;

import cr.ac.ulatina.coopetica.modelo.Sucursal;
import cr.ac.ulatina.coopetica.servicio.ServicioAsociados;
import cr.ac.ulatina.coopetica.servicio.ServicioSucursales;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.SwingUtilities;
import javax.swing.table.DefaultTableModel;

/**
 * Ventana para registrar, consultar y eliminar sucursales.
 */
public class VentanaSucursales extends JFrame {

    private final ServicioSucursales servicioSucursales;
    private final ServicioAsociados servicioAsociados;

    private final JTextField txtNombre;
    private final JButton btnRegistrar;
    private final JButton btnEliminar;
    private final JTable tabla;
    private final DefaultTableModel modeloTabla;

    /**
     * Crea la ventana de sucursales.
     *
     * @param servicioSucursales servicio de sucursales
     * @param servicioAsociados servicio de asociados
     */
    public VentanaSucursales(
            ServicioSucursales servicioSucursales,
            ServicioAsociados servicioAsociados) {

        if (servicioSucursales == null || servicioAsociados == null) {
            throw new IllegalArgumentException(
                    "Los servicios no pueden ser nulos.");
        }

        this.servicioSucursales = servicioSucursales;
        this.servicioAsociados = servicioAsociados;

        setTitle("CoopeTica - Sucursales");
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        setSize(600, 450);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(8, 8));

        txtNombre = new JTextField(20);
        btnRegistrar = new JButton("Registrar sucursal");
        btnEliminar = new JButton("Eliminar sucursal");

        modeloTabla = new DefaultTableModel(
                new String[]{"Código", "Nombre"}, 0) {

            @Override
            public boolean isCellEditable(int fila, int columna) {
                return false;
            }
        };

        tabla = new JTable(modeloTabla);
        tabla.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        JPanel datos = new JPanel(new GridLayout(1, 2, 8, 8));
        datos.add(new JLabel("Nombre de la sucursal:"));
        datos.add(txtNombre);

        JPanel botones = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 6));
        botones.add(btnRegistrar);
        botones.add(btnEliminar);

        JPanel panelSuperior = new JPanel(new BorderLayout(8, 8));
        panelSuperior.setBorder(
                BorderFactory.createTitledBorder("Administrar sucursales"));
        panelSuperior.add(datos, BorderLayout.CENTER);
        panelSuperior.add(botones, BorderLayout.SOUTH);

        JPanel panelContenedor = new JPanel(new BorderLayout());
        panelContenedor.setBorder(
                BorderFactory.createEmptyBorder(12, 12, 0, 12));
        panelContenedor.add(panelSuperior, BorderLayout.CENTER);

        JScrollPane panelTabla = new JScrollPane(tabla);
        panelTabla.setBorder(
                BorderFactory.createTitledBorder("Sucursales registradas"));

        add(panelContenedor, BorderLayout.NORTH);
        add(panelTabla, BorderLayout.CENTER);

        btnRegistrar.addActionListener(e -> registrarSucursal());
        btnEliminar.addActionListener(e -> eliminarSucursal());

        actualizarTabla();
    }

    /**
     * Registra una sucursal con el nombre ingresado.
     */
    private void registrarSucursal() {

        String nombre = txtNombre.getText().trim();

        if (nombre.isEmpty()) {
            mostrarError("Escriba el nombre de la sucursal.");
            return;
        }

        try {
            Sucursal sucursal =
                    servicioSucursales.registrarSucursal(nombre);

            txtNombre.setText("");
            actualizarTabla();

            JOptionPane.showMessageDialog(
                    this,
                    "Sucursal registrada correctamente.\nCódigo: "
                    + sucursal.getCodigo(),
                    "Sucursales",
                    JOptionPane.INFORMATION_MESSAGE);

        } catch (IllegalArgumentException e) {
            mostrarError(e.getMessage());
        }
    }

    /**
     * Elimina la sucursal seleccionada si no tiene asociados vinculados.
     */
    private void eliminarSucursal() {

        int fila = tabla.getSelectedRow();

        if (fila < 0) {
            mostrarError("Seleccione una sucursal de la tabla.");
            return;
        }

        String codigo = modeloTabla.getValueAt(fila, 0).toString();

        int confirmacion = JOptionPane.showConfirmDialog(
                this,
                "¿Está seguro de eliminar la sucursal " + codigo + "?",
                "Confirmar eliminación",
                JOptionPane.YES_NO_OPTION);

        if (confirmacion != JOptionPane.YES_OPTION) {
            return;
        }

        try {
            boolean eliminada = servicioSucursales.eliminarSucursal(
                    codigo, servicioAsociados);

            if (eliminada) {
                actualizarTabla();

                JOptionPane.showMessageDialog(
                        this,
                        "Sucursal eliminada correctamente.",
                        "Sucursales",
                        JOptionPane.INFORMATION_MESSAGE);
            }

        } catch (IllegalStateException | IllegalArgumentException e) {
            mostrarError(e.getMessage());
        }
    }

    /**
     * Actualiza la tabla con las sucursales registradas.
     */
    public void actualizarTabla() {

        modeloTabla.setRowCount(0);

        for (Sucursal sucursal : servicioSucursales.listarSucursales()) {
            modeloTabla.addRow(new Object[]{
                sucursal.getCodigo(),
                sucursal.getNombre()
            });
        }

        btnEliminar.setEnabled(tabla.getRowCount() > 0);
    }

    private void mostrarError(String mensaje) {
        JOptionPane.showMessageDialog(
                this,
                mensaje,
                "Sucursales",
                JOptionPane.ERROR_MESSAGE);
    }
}