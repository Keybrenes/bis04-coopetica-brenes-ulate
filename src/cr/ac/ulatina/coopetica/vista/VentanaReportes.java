/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package cr.ac.ulatina.coopetica.vista;

import cr.ac.ulatina.coopetica.servicio.ServicioReportes;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.Font;
import java.io.File;
import java.io.IOException;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFileChooser;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.SwingConstants;

/**
 * Ventana encargada de mostrar y guardar los reportes
 * del sistema CoopeTica R.L.
 *
 * @author keybr
 */
public class VentanaReportes extends JFrame {

    private final ServicioReportes servicioReportes;

    private JComboBox<String> cmbReportes;
    private JTextArea txtReporte;

    private JButton btnGenerar;
    private JButton btnGuardar;
    private JButton btnCerrar;

    /**
     * Constructor de la ventana de reportes.
     *
     * @param servicioReportes servicio encargado de generar los reportes
     */
    public VentanaReportes(ServicioReportes servicioReportes) {

        if (servicioReportes == null) {
            throw new IllegalArgumentException(
                    "El servicio de reportes no puede ser nulo.");
        }

        this.servicioReportes = servicioReportes;

        configurarVentana();
        inicializarComponentes();
    }

    /**
     * Configura las propiedades principales de la ventana.
     */
    private void configurarVentana() {

        setTitle("Reportes - CoopeTica R.L.");
        setSize(700, 550);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
    }

    /**
     * Inicializa los componentes visuales de la ventana.
     */
    private void inicializarComponentes() {

        JPanel panelPrincipal = new JPanel(new BorderLayout(10, 10));

        panelPrincipal.setBorder(
                BorderFactory.createEmptyBorder(15, 15, 15, 15));

        JLabel lblTitulo = new JLabel("GENERACIÓN DE REPORTES");

        lblTitulo.setHorizontalAlignment(SwingConstants.CENTER);
        lblTitulo.setFont(new Font("Arial", Font.BOLD, 20));

        String[] opciones = {
            "Asociados por sucursal con saldo de aportes",
            "Estado de los préstamos activos"
        };

        cmbReportes = new JComboBox<>(opciones);

        JPanel panelSuperior = new JPanel(
                new BorderLayout(10, 10));

        panelSuperior.add(lblTitulo, BorderLayout.NORTH);
        panelSuperior.add(cmbReportes, BorderLayout.CENTER);

        txtReporte = new JTextArea();

        txtReporte.setEditable(false);
        txtReporte.setFont(
                new Font("Monospaced", Font.PLAIN, 13));

        JScrollPane scroll = new JScrollPane(txtReporte);

        btnGenerar = new JButton("Generar reporte");
        btnGuardar = new JButton("Guardar TXT");
        btnCerrar = new JButton("Cerrar");

        JPanel panelBotones = new JPanel(
                new FlowLayout(FlowLayout.CENTER, 15, 5));

        panelBotones.add(btnGenerar);
        panelBotones.add(btnGuardar);
        panelBotones.add(btnCerrar);

        panelPrincipal.add(panelSuperior, BorderLayout.NORTH);
        panelPrincipal.add(scroll, BorderLayout.CENTER);
        panelPrincipal.add(panelBotones, BorderLayout.SOUTH);

        setContentPane(panelPrincipal);

        btnGenerar.addActionListener(e -> generarReporte());
        btnGuardar.addActionListener(e -> guardarReporte());
        btnCerrar.addActionListener(e -> dispose());

        btnGuardar.setEnabled(false);
    }

    /**
     * Genera el reporte seleccionado por el usuario.
     */
    private void generarReporte() {

        try {

            String reporte;

            if (cmbReportes.getSelectedIndex() == 0) {

                reporte = servicioReportes
                        .generarReporteAsociadosPorSucursal();

            } else {

                reporte = servicioReportes
                        .generarReportePrestamosActivos();
            }

            txtReporte.setText(reporte);
            txtReporte.setCaretPosition(0);

            btnGuardar.setEnabled(true);

        } catch (RuntimeException ex) {

            JOptionPane.showMessageDialog(
                    this,
                    "No fue posible generar el reporte.\n"
                    + ex.getMessage(),
                    "Error",
                    JOptionPane.ERROR_MESSAGE
            );
        }
    }

    /**
     * Guarda el reporte generado en un archivo TXT.
     */
    private void guardarReporte() {

        String contenido = txtReporte.getText();

        if (contenido.trim().isEmpty()) {

            JOptionPane.showMessageDialog(
                    this,
                    "Primero debes generar un reporte.",
                    "Aviso",
                    JOptionPane.WARNING_MESSAGE
            );

            return;
        }

        JFileChooser selector = new JFileChooser();

        selector.setDialogTitle("Guardar reporte");

        selector.setSelectedFile(
                new File("Reporte_CoopeTica.txt"));

        int resultado = selector.showSaveDialog(this);

        if (resultado == JFileChooser.APPROVE_OPTION) {

            File archivo = selector.getSelectedFile();

            String ruta = archivo.getAbsolutePath();

            if (!ruta.toLowerCase().endsWith(".txt")) {
                ruta += ".txt";
            }

            try {

                servicioReportes.guardarReporte(
                        contenido,
                        ruta
                );

                JOptionPane.showMessageDialog(
                        this,
                        "El reporte se guardó correctamente.",
                        "Reporte guardado",
                        JOptionPane.INFORMATION_MESSAGE
                );

            } catch (IOException | RuntimeException ex) {

                JOptionPane.showMessageDialog(
                        this,
                        "No fue posible guardar el reporte.\n"
                        + ex.getMessage(),
                        "Error al guardar",
                        JOptionPane.ERROR_MESSAGE
                );
            }
        }
    }
}
