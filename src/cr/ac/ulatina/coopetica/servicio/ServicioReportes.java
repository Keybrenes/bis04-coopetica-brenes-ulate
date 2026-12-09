/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package cr.ac.ulatina.coopetica.servicio;

import cr.ac.ulatina.coopetica.modelo.Asociado;
import cr.ac.ulatina.coopetica.modelo.Sucursal;
import cr.ac.ulatina.coopetica.reportes.ReportePrestamosActivos;
import java.io.IOException;
import java.util.List;
import java.util.Locale;

/**
 * Servicio encargado de generar y guardar los reportes
 * del sistema CoopeTica R.L.
 *
 * @author keybr
 */
public class ServicioReportes {

    private final ServicioSucursales servicioSucursales;
    private final ServicioAsociados servicioAsociados;
    private final ServicioAporte servicioAporte;
    private final ServicioPrestamo servicioPrestamo;

    private final ReportePrestamosActivos reportePrestamosActivos;

    /**
     * Constructor del servicio de reportes.
     *
     * @param servicioSucursales servicio de sucursales
     * @param servicioAsociados servicio de asociados
     * @param servicioAporte servicio de aportes
     * @param servicioPrestamo servicio de préstamos
     */
    public ServicioReportes(
            ServicioSucursales servicioSucursales,
            ServicioAsociados servicioAsociados,
            ServicioAporte servicioAporte,
            ServicioPrestamo servicioPrestamo) {

        if (servicioSucursales == null
                || servicioAsociados == null
                || servicioAporte == null
                || servicioPrestamo == null) {
            throw new IllegalArgumentException(
                    "Los servicios no pueden ser nulos.");
        }

        this.servicioSucursales = servicioSucursales;
        this.servicioAsociados = servicioAsociados;
        this.servicioAporte = servicioAporte;
        this.servicioPrestamo = servicioPrestamo;

        this.reportePrestamosActivos = new ReportePrestamosActivos();
    }

    /**
     * Genera el reporte de asociados agrupados por sucursal,
     * incluyendo el saldo de aportes de cada asociado.
     *
     * @return contenido del reporte
     */
    public String generarReporteAsociadosPorSucursal() {

        StringBuilder texto = new StringBuilder();

        texto.append("REPORTE DE ASOCIADOS POR SUCURSAL\n");
        texto.append("CoopeTica R.L.\n");
        texto.append("========================================\n\n");

        List<Sucursal> sucursales =
                servicioSucursales.listarSucursales();

        List<Asociado> asociados =
                servicioAsociados.listarAsociados();

        int totalAsociados = 0;

        for (Sucursal sucursal : sucursales) {

            texto.append("SUCURSAL: ")
                    .append(sucursal.getNombre())
                    .append(" (")
                    .append(sucursal.getCodigo())
                    .append(")\n");

            texto.append("----------------------------------------\n");

            int cantidadSucursal = 0;

            for (Asociado asociado : asociados) {

                if (asociado.getSucursal() != null
                        && asociado.getSucursal().getCodigo()
                                .equals(sucursal.getCodigo())) {

                    double saldo = servicioAporte
                            .consultarSaldoAportes(asociado);

                    texto.append("Número de asociado: ")
                            .append(asociado.getNumeroAsociado())
                            .append("\n");

                    texto.append("Cédula: ")
                            .append(asociado.getCedula())
                            .append("\n");

                    texto.append("Nombre: ")
                            .append(asociado.getNombre())
                            .append(" ")
                            .append(asociado.getApellidos())
                            .append("\n");

                    texto.append("Saldo de aportes: ")
                            .append(moneda(saldo))
                            .append("\n\n");

                    cantidadSucursal++;
                    totalAsociados++;
                }
            }

            if (cantidadSucursal == 0) {
                texto.append("No hay asociados registrados en esta sucursal.\n\n");
            } else {
                texto.append("Cantidad de asociados: ")
                        .append(cantidadSucursal)
                        .append("\n\n");
            }
        }

        texto.append("========================================\n");
        texto.append("TOTAL DE ASOCIADOS: ")
                .append(totalAsociados)
                .append("\n");

        return texto.toString();
    }

    /**
     * Genera el reporte del estado de los préstamos activos.
     *
     * @return contenido del reporte
     */
    public String generarReportePrestamosActivos() {

        return reportePrestamosActivos.generar(
                servicioPrestamo.listarPrestamos()
        );
    }

    /**
     * Guarda el contenido de un reporte en un archivo TXT.
     *
     * @param contenido contenido del reporte
     * @param ruta ubicación del archivo
     * @throws IOException si ocurre un error al guardar
     */
    public void guardarReporte(String contenido, String ruta)
            throws IOException {

        if (contenido == null || contenido.trim().isEmpty()) {
            throw new IllegalArgumentException(
                    "No hay contenido para guardar.");
        }

        reportePrestamosActivos.guardar(contenido, ruta);
    }

    /**
     * Formatea un monto como moneda costarricense.
     *
     * @param monto monto que se desea mostrar
     * @return monto formateado
     */
    private String moneda(double monto) {

        return String.format(Locale.US, "₡%,.2f", monto);
    }
}