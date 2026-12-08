/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package cr.ac.ulatina.coopetica.vista;

import cr.ac.ulatina.coopetica.modelo.Asociado;
import cr.ac.ulatina.coopetica.modelo.Cuenta;
import cr.ac.ulatina.coopetica.modelo.CuentaAhorro;
import cr.ac.ulatina.coopetica.modelo.CuentaCorriente;
import cr.ac.ulatina.coopetica.modelo.Sucursal;
import cr.ac.ulatina.coopetica.servicio.ServicioAsociados;
import cr.ac.ulatina.coopetica.servicio.ServicioCuenta;
import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.util.ArrayList;
import java.util.List;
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
import javax.swing.ListSelectionModel;
import javax.swing.SwingUtilities;
import javax.swing.table.DefaultTableModel;

/**
 *
 * @author Eduard Ulate Ventana para abrir cuentas de ahorro y corriente, y para
 * depositar o retirar sobre la cuenta seleccionada.
 */
public class VentanaCuentas extends JFrame {

    private final ServicioCuenta servicioCuenta;
    private final ServicioAsociados servicioAsociados;
    private final JComboBox<Asociado> cmbAsociado;
    private final JComboBox<String> cmbTipo;
    private final JButton btnAbrir;
    private final JTextField txtMonto;
    private final JButton btnDepositar;
    private final JButton btnRetirar;
    private final JTable tabla;
    private final DefaultTableModel modeloTabla;
    private List<Cuenta> cuentasMostradas;

    /**
     * Crea la ventana de cuentas con los servicios compartidos del sistema.
     *
     * @param servicioCuenta servicio que abre cuentas y registra operaciones
     * @param servicioAsociados servicio con los asociados registrados
     * @throws IllegalArgumentException si algún servicio es nulo
     */
    public VentanaCuentas(ServicioCuenta servicioCuenta, ServicioAsociados servicioAsociados) {
        if (servicioCuenta == null || servicioAsociados == null) {
            throw new IllegalArgumentException("Los servicios no pueden ser nulos.");
        }
        this.servicioCuenta = servicioCuenta;
        this.servicioAsociados = servicioAsociados;
        this.cuentasMostradas = new ArrayList<>();

        setTitle("CoopeTica - Cuentas");
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        setSize(700, 520);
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
        cmbTipo = new JComboBox<>(new String[]{"Cuenta de ahorro", "Cuenta corriente"});
        btnAbrir = new JButton("Abrir cuenta");
        txtMonto = new JTextField(12);
        btnDepositar = new JButton("Depositar");
        btnRetirar = new JButton("Retirar");
        modeloTabla = new DefaultTableModel(
                new String[]{"Número", "Tipo", "Saldo", "Condición"}, 0) {
            /**
             * Impide editar las celdas de la tabla.
             */
            @Override
            public boolean isCellEditable(int fila, int columna) {
                return false;
            }
        };
        tabla = new JTable(modeloTabla);
        tabla.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        JPanel datosApertura = new JPanel(new GridLayout(2, 2, 8, 8));
        datosApertura.add(new JLabel("Asociado:"));
        datosApertura.add(cmbAsociado);
        datosApertura.add(new JLabel("Tipo de cuenta:"));
        datosApertura.add(cmbTipo);
        JPanel botonApertura = new JPanel(new FlowLayout(FlowLayout.CENTER));
        botonApertura.add(btnAbrir);
        JPanel panelApertura = new JPanel(new BorderLayout(8, 8));
        panelApertura.setBorder(BorderFactory.createTitledBorder("Abrir cuenta"));
        panelApertura.add(datosApertura, BorderLayout.CENTER);
        panelApertura.add(botonApertura, BorderLayout.SOUTH);

        JPanel panelOperar = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 6));
        panelOperar.setBorder(BorderFactory.createTitledBorder("Operar sobre la cuenta seleccionada"));
        panelOperar.add(new JLabel("Monto:"));
        panelOperar.add(txtMonto);
        panelOperar.add(btnDepositar);
        panelOperar.add(btnRetirar);

        JPanel panelSuperior = new JPanel(new GridLayout(2, 1, 0, 8));
        panelSuperior.setBorder(BorderFactory.createEmptyBorder(12, 12, 0, 12));
        panelSuperior.add(panelApertura);
        panelSuperior.add(panelOperar);

        JScrollPane panelTabla = new JScrollPane(tabla);
        panelTabla.setBorder(BorderFactory.createEmptyBorder(0, 12, 12, 12));

        add(panelSuperior, BorderLayout.NORTH);
        add(panelTabla, BorderLayout.CENTER);

        btnAbrir.addActionListener(e -> abrirCuenta());
        btnDepositar.addActionListener(e -> operar(true));
        btnRetirar.addActionListener(e -> operar(false));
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
        btnAbrir.setEnabled(hayAsociados);
        btnDepositar.setEnabled(hayAsociados);
        btnRetirar.setEnabled(hayAsociados);
        actualizarVista();
    }

    private void actualizarVista() {
        modeloTabla.setRowCount(0);
        Asociado asociado = (Asociado) cmbAsociado.getSelectedItem();
        if (asociado == null) {
            cuentasMostradas = new ArrayList<>();
            return;
        }
        cuentasMostradas = servicioCuenta.listarCuentasDeAsociado(asociado);
        for (Cuenta cuenta : cuentasMostradas) {
            modeloTabla.addRow(new Object[]{cuenta.getNumeroCuenta(), describirTipo(cuenta),
                String.format("₡%,.2f", cuenta.consultarSaldo()), describirCondicion(cuenta)});
        }
    }

    private String describirTipo(Cuenta cuenta) {
        if (cuenta instanceof CuentaAhorro) {
            return "Ahorro";
        }
        if (cuenta instanceof CuentaCorriente) {
            return "Corriente";
        }
        return "Otra";
    }

    private String describirCondicion(Cuenta cuenta) {
        if (cuenta instanceof CuentaAhorro) {
            return String.format("Interés anual %.2f %%", ((CuentaAhorro) cuenta).getTasaInteres() * 100);
        }
        if (cuenta instanceof CuentaCorriente) {
            return String.format("Sobregiro hasta ₡%,.2f", ((CuentaCorriente) cuenta).getLimiteSobregiro());
        }
        return "";
    }

    private void abrirCuenta() {
        Asociado asociado = (Asociado) cmbAsociado.getSelectedItem();
        if (asociado == null) {
            mostrarError("Primero debe registrar un asociado.");
            return;
        }
        try {
            if (cmbTipo.getSelectedIndex() == 0) {
                servicioCuenta.abrirCuentaAhorro(asociado);
            } else {
                servicioCuenta.abrirCuentaCorriente(asociado);
            }
            actualizarVista();
            int ultima = modeloTabla.getRowCount() - 1;
            tabla.setRowSelectionInterval(ultima, ultima);
        } catch (IllegalArgumentException e) {
            mostrarError(e.getMessage());
        }
    }

    private void operar(boolean esDeposito) {
        int fila = tabla.getSelectedRow();
        if (fila < 0) {
            mostrarError("Seleccione una cuenta de la tabla.");
            return;
        }
        double monto;
        try {
            monto = leerMonto();
        } catch (NumberFormatException e) {
            mostrarError("Escriba un monto numérico, por ejemplo 15000 o 2500.50.");
            return;
        }
        Cuenta cuenta = cuentasMostradas.get(fila);
        try {
            if (esDeposito) {
                servicioCuenta.realizarDeposito(cuenta, monto);
            } else {
                servicioCuenta.realizarRetiro(cuenta, monto);
            }
            txtMonto.setText("");
            actualizarVista();
            tabla.setRowSelectionInterval(fila, fila);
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
        JOptionPane.showMessageDialog(this, mensaje, "Cuentas", JOptionPane.ERROR_MESSAGE);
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
            new VentanaCuentas(new ServicioCuenta(), asociados).setVisible(true);
        });
    }
}
