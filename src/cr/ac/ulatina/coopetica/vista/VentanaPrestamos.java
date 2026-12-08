/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package cr.ac.ulatina.coopetica.vista;

import cr.ac.ulatina.coopetica.estrategia.InteresPreferencial;
import cr.ac.ulatina.coopetica.estrategia.InteresSimple;
import cr.ac.ulatina.coopetica.modelo.Asociado;
import cr.ac.ulatina.coopetica.modelo.Cuota;
import cr.ac.ulatina.coopetica.modelo.Prestamo;
import cr.ac.ulatina.coopetica.modelo.Sucursal;
import cr.ac.ulatina.coopetica.servicio.ServicioAsociados;
import cr.ac.ulatina.coopetica.servicio.ServicioCuota;
import cr.ac.ulatina.coopetica.servicio.ServicioPrestamo;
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
 * @author Eduard Ulate Ventana para solicitar préstamos, consultarlos,
 * cancelarlos y pagar sus cuotas.
 */
public class VentanaPrestamos extends JFrame {

    private static final double TASA_SIMPLE = 0.18;
    private static final double TASA_PREFERENCIAL = 0.12;

    private final ServicioPrestamo servicioPrestamo;
    private final ServicioCuota servicioCuota;
    private final ServicioAsociados servicioAsociados;
    private final JComboBox<Asociado> cmbAsociado;
    private final JComboBox<String> cmbPolitica;
    private final JTextField txtMonto;
    private final JTextField txtPlazo;
    private final JButton btnSolicitar;
    private final JButton btnCancelar;
    private final JButton btnPagar;
    private final JTable tablaPrestamos;
    private final JTable tablaCuotas;
    private final DefaultTableModel modeloPrestamos;
    private final DefaultTableModel modeloCuotas;
    private List<Prestamo> prestamosMostrados;
    private List<Cuota> cuotasMostradas;

    /**
     * Crea la ventana de préstamos con los servicios compartidos del sistema.
     *
     * @param servicioPrestamo servicio que solicita y cancela préstamos
     * @param servicioCuota servicio que lista y paga cuotas
     * @param servicioAsociados servicio con los asociados registrados
     * @throws IllegalArgumentException si algún servicio es nulo
     */
    public VentanaPrestamos(ServicioPrestamo servicioPrestamo, ServicioCuota servicioCuota,
            ServicioAsociados servicioAsociados) {
        if (servicioPrestamo == null || servicioCuota == null || servicioAsociados == null) {
            throw new IllegalArgumentException("Los servicios no pueden ser nulos.");
        }
        this.servicioPrestamo = servicioPrestamo;
        this.servicioCuota = servicioCuota;
        this.servicioAsociados = servicioAsociados;
        this.prestamosMostrados = new ArrayList<>();
        this.cuotasMostradas = new ArrayList<>();

        setTitle("CoopeTica - Préstamos");
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        setSize(820, 660);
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
        cmbPolitica = new JComboBox<>(new String[]{
            "Interés simple (18 % anual)", "Interés preferencial (12 % anual, sobre saldos)"});
        txtMonto = new JTextField();
        txtPlazo = new JTextField();
        btnSolicitar = new JButton("Solicitar préstamo");
        btnCancelar = new JButton("Cancelar préstamo seleccionado");
        btnPagar = new JButton("Pagar cuota seleccionada");

        modeloPrestamos = new DefaultTableModel(
                new String[]{"Número", "Fecha", "Monto", "Plazo (meses)", "Estado"}, 0) {
            /** Impide editar las celdas de la tabla. */
                    @Override
            public boolean isCellEditable(int fila, int columna) {
                return false;
            }
        };
        modeloCuotas = new DefaultTableModel(
                new String[]{"Cuota", "Vencimiento", "Monto", "Estado"}, 0) {
            /** Impide editar las celdas de la tabla. */
                    @Override
            public boolean isCellEditable(int fila, int columna) {
                return false;
            }
        };
        tablaPrestamos = new JTable(modeloPrestamos);
        tablaPrestamos.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tablaCuotas = new JTable(modeloCuotas);
        tablaCuotas.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        JPanel datosSolicitud = new JPanel(new GridLayout(2, 4, 8, 8));
        datosSolicitud.add(new JLabel("Asociado:"));
        datosSolicitud.add(cmbAsociado);
        datosSolicitud.add(new JLabel("Monto:"));
        datosSolicitud.add(txtMonto);
        datosSolicitud.add(new JLabel("Plazo (meses):"));
        datosSolicitud.add(txtPlazo);
        datosSolicitud.add(new JLabel("Política de interés:"));
        datosSolicitud.add(cmbPolitica);
        JPanel botonSolicitud = new JPanel(new FlowLayout(FlowLayout.CENTER));
        botonSolicitud.add(btnSolicitar);
        JPanel panelSolicitud = new JPanel(new BorderLayout(8, 8));
        panelSolicitud.setBorder(BorderFactory.createTitledBorder("Solicitar préstamo"));
        panelSolicitud.add(datosSolicitud, BorderLayout.CENTER);
        panelSolicitud.add(botonSolicitud, BorderLayout.SOUTH);

        JPanel botonCancelar = new JPanel(new FlowLayout(FlowLayout.CENTER));
        botonCancelar.add(btnCancelar);
        JPanel panelPrestamos = new JPanel(new BorderLayout(4, 4));
        panelPrestamos.setBorder(BorderFactory.createTitledBorder("Préstamos del asociado"));
        panelPrestamos.add(new JScrollPane(tablaPrestamos), BorderLayout.CENTER);
        panelPrestamos.add(botonCancelar, BorderLayout.SOUTH);

        JPanel botonPagar = new JPanel(new FlowLayout(FlowLayout.CENTER));
        botonPagar.add(btnPagar);
        JPanel panelCuotas = new JPanel(new BorderLayout(4, 4));
        panelCuotas.setBorder(BorderFactory.createTitledBorder("Cuotas del préstamo seleccionado"));
        panelCuotas.add(new JScrollPane(tablaCuotas), BorderLayout.CENTER);
        panelCuotas.add(botonPagar, BorderLayout.SOUTH);

        JPanel panelCentro = new JPanel(new GridLayout(2, 1, 0, 8));
        panelCentro.add(panelPrestamos);
        panelCentro.add(panelCuotas);

        JPanel contenedor = new JPanel(new BorderLayout(8, 8));
        contenedor.setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));
        contenedor.add(panelSolicitud, BorderLayout.NORTH);
        contenedor.add(panelCentro, BorderLayout.CENTER);
        add(contenedor, BorderLayout.CENTER);

        btnSolicitar.addActionListener(e -> solicitarPrestamo());
        btnCancelar.addActionListener(e -> cancelarPrestamo());
        btnPagar.addActionListener(e -> pagarCuota());
        cmbAsociado.addActionListener(e -> actualizarPrestamos(null));
        tablaPrestamos.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                actualizarCuotas();
            }
        });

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
        btnSolicitar.setEnabled(hayAsociados);
        btnCancelar.setEnabled(hayAsociados);
        btnPagar.setEnabled(hayAsociados);
        actualizarPrestamos(null);
    }

    private void actualizarPrestamos(String numeroASeleccionar) {
        Asociado asociado = (Asociado) cmbAsociado.getSelectedItem();
        if (asociado == null) {
            prestamosMostrados = new ArrayList<>();
        } else {
            prestamosMostrados = servicioPrestamo.listarPrestamosDeAsociado(asociado);
        }
        modeloPrestamos.setRowCount(0);
        for (Prestamo prestamo : prestamosMostrados) {
            modeloPrestamos.addRow(new Object[]{prestamo.getNumeroPrestamo(),
                prestamo.getFechaSolicitud(), String.format("₡%,.2f", prestamo.getMonto()),
                prestamo.getPlazoMeses(), prestamo.getEstado()});
        }
        if (prestamosMostrados.isEmpty()) {
            actualizarCuotas();
            return;
        }
        int fila = prestamosMostrados.size() - 1;
        for (int i = 0; i < prestamosMostrados.size(); i++) {
            if (prestamosMostrados.get(i).getNumeroPrestamo().equals(numeroASeleccionar)) {
                fila = i;
            }
        }
        tablaPrestamos.setRowSelectionInterval(fila, fila);
    }

    private void actualizarCuotas() {
        modeloCuotas.setRowCount(0);
        Prestamo prestamo = prestamoSeleccionado();
        if (prestamo == null) {
            cuotasMostradas = new ArrayList<>();
            return;
        }
        cuotasMostradas = servicioCuota.listarCuotas(prestamo);
        for (Cuota cuota : cuotasMostradas) {
            modeloCuotas.addRow(new Object[]{cuota.getNumeroCuota(), cuota.getFechaVencimiento(),
                String.format("₡%,.2f", cuota.getMonto()), describirEstado(cuota)});
        }
    }

    private String describirEstado(Cuota cuota) {
        if (cuota.isAnulada()) {
            return "Anulada";
        }
        if (cuota.isPagada()) {
            return "Pagada";
        }
        return "Pendiente";
    }

    private Prestamo prestamoSeleccionado() {
        int fila = tablaPrestamos.getSelectedRow();
        if (fila < 0 || fila >= prestamosMostrados.size()) {
            return null;
        }
        return prestamosMostrados.get(fila);
    }

    private void solicitarPrestamo() {
        Asociado asociado = (Asociado) cmbAsociado.getSelectedItem();
        if (asociado == null) {
            mostrarError("Primero debe registrar un asociado.");
            return;
        }
        double monto;
        try {
            monto = leerMonto();
        } catch (NumberFormatException e) {
            mostrarError("Escriba un monto numérico, por ejemplo 150000 o 2500.50.");
            return;
        }
        int plazo;
        try {
            plazo = Integer.parseInt(txtPlazo.getText().trim());
        } catch (NumberFormatException e) {
            mostrarError("Escriba el plazo como un número entero de meses, por ejemplo 12.");
            return;
        }
        if (cmbPolitica.getSelectedIndex() == 0) {
            servicioPrestamo.setEstrategia(new InteresSimple(TASA_SIMPLE));
        } else {
            servicioPrestamo.setEstrategia(new InteresPreferencial(TASA_PREFERENCIAL));
        }
        try {
            Prestamo prestamo = servicioPrestamo.solicitarPrestamo(asociado, monto, plazo);
            double total = 0;
            for (Cuota cuota : prestamo.getCuotas()) {
                total += cuota.getMonto();
            }
            txtMonto.setText("");
            txtPlazo.setText("");
            actualizarPrestamos(prestamo.getNumeroPrestamo());
            JOptionPane.showMessageDialog(this, String.format(
                    "Préstamo %s creado con %d cuotas.%nTotal a pagar: ₡%,.2f",
                    prestamo.getNumeroPrestamo(), prestamo.getPlazoMeses(), total),
                    "Préstamos", JOptionPane.INFORMATION_MESSAGE);
        } catch (IllegalArgumentException | IllegalStateException e) {
            mostrarError(e.getMessage());
        }
    }

    private void cancelarPrestamo() {
        Prestamo prestamo = prestamoSeleccionado();
        if (prestamo == null) {
            mostrarError("Seleccione un préstamo de la tabla.");
            return;
        }
        int respuesta = JOptionPane.showConfirmDialog(this,
                "¿Cancelar el préstamo " + prestamo.getNumeroPrestamo()
                + "? Sus cuotas quedarán anuladas.",
                "Préstamos", JOptionPane.YES_NO_OPTION);
        if (respuesta != JOptionPane.YES_OPTION) {
            return;
        }
        try {
            servicioPrestamo.cancelarPrestamo(prestamo);
            actualizarPrestamos(prestamo.getNumeroPrestamo());
        } catch (IllegalArgumentException | IllegalStateException e) {
            mostrarError(e.getMessage());
        }
    }

    private void pagarCuota() {
        Prestamo prestamo = prestamoSeleccionado();
        if (prestamo == null) {
            mostrarError("Seleccione un préstamo de la tabla.");
            return;
        }
        int fila = tablaCuotas.getSelectedRow();
        if (fila < 0 || fila >= cuotasMostradas.size()) {
            mostrarError("Seleccione una cuota de la tabla.");
            return;
        }
        try {
            servicioCuota.pagarCuota(prestamo, cuotasMostradas.get(fila).getNumeroCuota());
            actualizarPrestamos(prestamo.getNumeroPrestamo());
            if (fila < modeloCuotas.getRowCount()) {
                tablaCuotas.setRowSelectionInterval(fila, fila);
            }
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
        JOptionPane.showMessageDialog(this, mensaje, "Préstamos", JOptionPane.ERROR_MESSAGE);
    }

    /**
     * Abre la ventana sola, con dos asociados de ejemplo, solo para probarla.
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
            asociados.registrarAsociado(new Asociado("A002", "222333444", "Carlos", "Rojas",
                    "88889999", "carlos@gmail.com", sucursal));
            new VentanaPrestamos(new ServicioPrestamo(), new ServicioCuota(), asociados)
                    .setVisible(true);
        });
    }
}
