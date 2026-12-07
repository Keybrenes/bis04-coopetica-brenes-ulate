/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package cr.ac.ulatina.coopetica.reportes;

import cr.ac.ulatina.coopetica.modelo.Cuota;
import cr.ac.ulatina.coopetica.modelo.EstadoPrestamo;
import cr.ac.ulatina.coopetica.modelo.Prestamo;
import java.io.BufferedWriter;
import java.io.FileWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.util.List;
import java.util.Locale;

/**
 *
 * @author Eduard Ulate Reporte del estado de los préstamos activos: cuántas
 * cuotas se han pagado, cuánto falta por pagar y cuál es la próxima cuota de
 * cada uno.
 */
public class ReportePrestamosActivos {

    /**
     * Arma el texto del reporte con los préstamos activos de la lista. Los
     * préstamos cancelados o finalizados se ignoran.
     *
     * @param prestamos préstamos del sistema, de cualquier estado
     * @return texto del reporte, listo para mostrar o guardar
     * @throws IllegalArgumentException si la lista es nula
     */
    public String generar(List<Prestamo> prestamos) {
        if (prestamos == null) {
            throw new IllegalArgumentException("La lista de préstamos no puede ser nula.");
        }
        StringBuilder texto = new StringBuilder();
        texto.append("REPORTE DE PRÉSTAMOS ACTIVOS - CoopeTica R.L.\n");
        texto.append("Fecha: ").append(LocalDate.now()).append("\n\n");

        int cantidad = 0;
        double totalPrestado = 0;
        double totalPendiente = 0;
        for (Prestamo prestamo : prestamos) {
            if (prestamo.getEstado() != EstadoPrestamo.ACTIVO) {
                continue;
            }
            cantidad++;
            totalPrestado += prestamo.getMonto();
            totalPendiente += agregarPrestamo(texto, prestamo);
        }

        if (cantidad == 0) {
            texto.append("No hay préstamos activos.\n");
        } else {
            texto.append("Total de préstamos activos: ").append(cantidad).append("\n");
            texto.append("Monto total prestado: ").append(moneda(totalPrestado)).append("\n");
            texto.append("Saldo pendiente total (con interés): ").append(moneda(totalPendiente)).append("\n");
        }
        return texto.toString();
    }

    /**
     * Guarda el texto de un reporte en un archivo, codificado en UTF-8.
     *
     * @param contenido texto del reporte
     * @param ruta ruta completa del archivo donde se guarda
     * @throws IOException si no se puede escribir el archivo
     * @throws IllegalArgumentException si el contenido o la ruta son nulos o
     * vacíos
     */
    public void guardar(String contenido, String ruta) throws IOException {
        if (contenido == null || contenido.isEmpty()) {
            throw new IllegalArgumentException("No hay contenido que guardar.");
        }
        if (ruta == null || ruta.trim().isEmpty()) {
            throw new IllegalArgumentException("La ruta del archivo es obligatoria.");
        }
        try (BufferedWriter escritor = new BufferedWriter(
                new FileWriter(ruta.trim(), StandardCharsets.UTF_8))) {
            escritor.write(contenido);
        }
    }

    private double agregarPrestamo(StringBuilder texto, Prestamo prestamo) {
        int pagadas = 0;
        double pendiente = 0;
        Cuota proxima = null;
        for (Cuota cuota : prestamo.getCuotas()) {
            if (cuota.isPagada()) {
                pagadas++;
            } else if (!cuota.isAnulada()) {
                pendiente += cuota.getMonto();
                if (proxima == null) {
                    proxima = cuota;
                }
            }
        }
        texto.append("Préstamo ").append(prestamo.getNumeroPrestamo())
                .append(" | Asociado: ").append(prestamo.getAsociado().getCedula())
                .append(" - ").append(prestamo.getAsociado().getNombre())
                .append(" ").append(prestamo.getAsociado().getApellidos()).append("\n");
        texto.append("  Monto: ").append(moneda(prestamo.getMonto()))
                .append(" | Plazo: ").append(prestamo.getPlazoMeses()).append(" meses")
                .append(" | Solicitado: ").append(prestamo.getFechaSolicitud()).append("\n");
        texto.append("  Cuotas pagadas: ").append(pagadas).append(" de ")
                .append(prestamo.getCuotas().size())
                .append(" | Saldo pendiente: ").append(moneda(pendiente)).append("\n");
        if (proxima == null) {
            texto.append("  Próxima cuota: sin cuotas pendientes\n\n");
        } else {
            texto.append("  Próxima cuota: N.º ").append(proxima.getNumeroCuota())
                    .append(", vence ").append(proxima.getFechaVencimiento())
                    .append(", ").append(moneda(proxima.getMonto())).append("\n\n");
        }
        return pendiente;
    }

    private String moneda(double monto) {
        return String.format(Locale.US, "₡%,.2f", monto);
    }
}
