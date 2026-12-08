/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package cr.ac.ulatina.coopetica.vista;

import cr.ac.ulatina.coopetica.modelo.Aporte;
import cr.ac.ulatina.coopetica.modelo.Asociado;
import cr.ac.ulatina.coopetica.modelo.Sucursal;
import cr.ac.ulatina.coopetica.servicio.ServicioAporte;
import cr.ac.ulatina.coopetica.servicio.ServicioAsociados;
import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import javax.swing.BorderFactory;
import javax.swing.DefaultListCellRenderer;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.SwingUtilities;
import javax.swing.table.DefaultTableModel;

/**
 *
 * @author Eduard Ulate Ventana para depositar y retirar aportes de un asociado
 * y ver su historial.
 */
public class VentanaAportes extends JFrame {

    private final ServicioAporte servicioAporte;
    private final ServicioAsociados servicioAsociados;
    private final JComboBox<Asociado> cmbAsociado;
    private final JTextField txtMonto;
    private final JLabel lblSaldo;
    private final JButton btnDepositar;
    private final JButton btnRetirar;
    private final DefaultTableModel modeloTabla;

    /**
     * Crea la ventana de aportes con los servicios compartidos del sistema.
     *
     * @param servicioAporte servicio que registra depósitos y retiros
     * @param servicioAsociados servicio con los asociados registrados
     * @throws IllegalArgumentException si algún servicio es nulo
     */
    public VentanaAportes(ServicioAporte servicioAporte, ServicioAsociados servicioAsociados) {
        if (servicioAporte == null || servicioAsociados == null) {
            throw new IllegalArgumentException("Los servicios no pueden ser nulos.");
        }
        this.servicioAporte = servicioAporte;
        this.servicioAsociados = servicioAsociados;

        setTitle("CoopeTica - Aportes");
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        setSize(640, 460);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(8, 8));

        cmbAsociado = new JComboBox<>();
        cmbAsociado.setRenderer(new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(JList<?> lista, Object valor,
                    int indice, boolean seleccionado, boolean enfocado) {
                super.getListCellRendererComponent(lista, valor, indice, seleccionado, enfocado);
                if (valor instanceof Asociado) {
                    Asociado asociado = (Asociado) valor;
                    setText(asociado.getCedula() + " - " + asociado.getNombre()
                            + " " + asociado.getApellidos());
                }
                return this;
            }
        });
        txtMonto = new JTextField();
        lblSaldo = new JLabel("-");
        btnDepositar = new JButton("Depositar");
        btnRetirar = new JButton("Retirar");
        modeloTabla = new DefaultTableModel(new String[]{"Número", "Fecha", "Tipo", "Monto"}, 0) {
            /** Impide editar las celdas de la tabla. */
            @Override
            public boolean isCellEditable(int fila, int columna) {
                return false;
            }
        };

        JPanel panelDatos = new JPanel(new GridLayout(3, 2, 8, 8));
        panelDatos.add(new JLabel("Asociado:"));
        panelDatos.add(cmbAsociado);
        panelDatos.add(new JLabel("Monto (use punto o coma para decimales):"));
        panelDatos.add(txtMonto);
        panelDatos.add(new JLabel("Saldo de aportes:"));
        panelDatos.add(lblSaldo);

        JPanel panelBotones = new JPanel(new FlowLayout(FlowLayout.CENTER, 12, 4));
        panelBotones.add(btnDepositar);
        panelBotones.add(btnRetirar);

        JPanel panelSuperior = new JPanel(new BorderLayout(8, 8));
        panelSuperior.setBorder(BorderFactory.createEmptyBorder(12, 12, 0, 12));
        panelSuperior.add(panelDatos, BorderLayout.CENTER);
        panelSuperior.add(panelBotones, BorderLayout.SOUTH);

        JScrollPane panelTabla = new JScrollPane(new JTable(modeloTabla));
        panelTabla.setBorder(BorderFactory.createEmptyBorder(0, 12, 12, 12));

        add(panelSuperior, BorderLayout.NORTH);
        add(panelTabla, BorderLayout.CENTER);

        btnDepositar.addActionListener(e -> registrar(true));
        btnRetirar.addActionListener(e -> registrar(false));
        cmbAsociado.addActionListener(e -> actualizarVista());

        actualizarAsociados();
    }

    /**
     * Vuelve a cargar la lista de asociados. Se llama cuando se registra uno
     * nuevo.
     */
    public void actualizarAsociados() {
        cmbAsociado.removeAllItems();
        for (Asociado asociado : servicioAsociados.listarAsociados()) {
            cmbAsociado.addItem(asociado);
        }
        boolean hayAsociados = cmbAsociado.getItemCount() > 0;
        btnDepositar.setEnabled(hayAsociados);
        btnRetirar.setEnabled(hayAsociados);
        actualizarVista();
    }

    private void actualizarVista() {
        modeloTabla.setRowCount(0);
        Asociado asociado = (Asociado) cmbAsociado.getSelectedItem();
        if (asociado == null) {
            lblSaldo.setText("-");
            return;
        }
        for (Aporte aporte : servicioAporte.listarAportesDeAsociado(asociado)) {
            modeloTabla.addRow(new Object[]{aporte.getNumero(), aporte.getFecha(),
                aporte.getTipo(), String.format("%,.2f", aporte.getMonto())});
        }
        lblSaldo.setText(String.format("₡%,.2f", servicioAporte.consultarSaldoAportes(asociado)));
    }

    private void registrar(boolean esDeposito) {
        Asociado asociado = (Asociado) cmbAsociado.getSelectedItem();
        if (asociado == null) {
            mostrarError("Primero debe registrar un asociado.");
            return;
        }
        double monto;
        try {
            monto = leerMonto();
        } catch (NumberFormatException e) {
            mostrarError("Escriba un monto numérico, por ejemplo 15000 o 2500.50.");
            return;
        }
        try {
            if (esDeposito) {
                servicioAporte.registrarDeposito(asociado, monto);
            } else {
                servicioAporte.registrarRetiro(asociado, monto);
            }
            txtMonto.setText("");
            actualizarVista();
        } catch (IllegalArgumentException | IllegalStateException e) {
            mostrarError(e.getMessage());
        }
    }

    private double leerMonto() {
        String texto = txtMonto.getText().trim().replace(',', '.');
        if (texto.isEmpty()) {
            throw new NumberFormatException("Monto vacío");
        }
        double monto = Double.parseDouble(texto);
        if (Double.isNaN(monto) || Double.isInfinite(monto)) {
            throw new NumberFormatException("Monto no válido");
        }
        return monto;
    }

    private void mostrarError(String mensaje) {
        JOptionPane.showMessageDialog(this, mensaje, "Aportes", JOptionPane.ERROR_MESSAGE);
    }

    /**
     * Abre la ventana sola, con un asociado de ejemplo, solo para probarla.
     * Cuando exista la ventana principal, esta ventana se abre desde ella.
     *
     * @param args argumentos de la línea de comandos, no se usan
     */
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            ServicioAsociados asociados = new ServicioAsociados();
            Sucursal sucursal = new Sucursal("S001", "Sucursal Central");
            asociados.registrarAsociado(new Asociado("A001", "123456789", "Ana", "Mora",
                    "88887777", "ana@gmail.com", sucursal));
            new VentanaAportes(new ServicioAporte(), asociados).setVisible(true);
        });
    }
}
