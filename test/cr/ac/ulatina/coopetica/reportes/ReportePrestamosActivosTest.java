/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package cr.ac.ulatina.coopetica.reportes;

import cr.ac.ulatina.coopetica.estrategia.InteresSimple;
import cr.ac.ulatina.coopetica.modelo.Asociado;
import cr.ac.ulatina.coopetica.modelo.Prestamo;
import cr.ac.ulatina.coopetica.modelo.Sucursal;
import cr.ac.ulatina.coopetica.servicio.ServicioCuota;
import cr.ac.ulatina.coopetica.servicio.ServicioPrestamo;
import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.util.ArrayList;
import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;
import org.junit.rules.TemporaryFolder;
import static org.junit.Assert.*;

/**
 *
 * @author Eduard Ulate Pruebas del reporte de préstamos activos.
 */
public class ReportePrestamosActivosTest {

    @Rule
    public TemporaryFolder carpeta = new TemporaryFolder();

    private ReportePrestamosActivos reporte;
    private ServicioPrestamo servicio;
    private Asociado ana;
    private Asociado carlos;

    /**
     * Prepara el servicio con interés simple de 12 % y dos asociados.
     */
    @Before
    public void setUp() {
        reporte = new ReportePrestamosActivos();
        servicio = new ServicioPrestamo();
        servicio.setEstrategia(new InteresSimple(0.12));
        Sucursal sucursal = new Sucursal("S001", "Sucursal Central");
        ana = new Asociado("A001", "123456789", "Ana", "Mora",
                "88887777", "ana@gmail.com", sucursal);
        carlos = new Asociado("A002", "222333444", "Carlos", "Rojas",
                "88889999", "carlos@gmail.com", sucursal);
    }

    /**
     * El reporte incluye los préstamos activos y deja fuera los cancelados.
     */
    @Test
    public void testSoloIncluyeLosActivos() {
        servicio.solicitarPrestamo(ana, 120000, 12);
        Prestamo deCarlos = servicio.solicitarPrestamo(carlos, 60000, 6);
        servicio.cancelarPrestamo(deCarlos);
        String texto = reporte.generar(servicio.listarPrestamos());
        assertTrue(texto.contains("123456789 - Ana Mora"));
        assertFalse(texto.contains("222333444"));
        assertTrue(texto.contains("Total de préstamos activos: 1"));
    }

    /**
     * Sin pagos, el saldo pendiente es el total con interés; al pagar baja.
     */
    @Test
    public void testSaldoPendienteBajaAlPagarCuotas() {
        Prestamo prestamo = servicio.solicitarPrestamo(ana, 120000, 12);
        String antes = reporte.generar(servicio.listarPrestamos());
        assertTrue(antes.contains("Cuotas pagadas: 0 de 12"));
        assertTrue(antes.contains("Saldo pendiente: ₡134,400.00"));
        assertTrue(antes.contains("Monto total prestado: ₡120,000.00"));

        ServicioCuota cuotas = new ServicioCuota();
        cuotas.pagarCuota(prestamo, 1);
        cuotas.pagarCuota(prestamo, 2);
        String despues = reporte.generar(servicio.listarPrestamos());
        assertTrue(despues.contains("Cuotas pagadas: 2 de 12"));
        assertTrue(despues.contains("Saldo pendiente: ₡112,000.00"));
        assertTrue(despues.contains("Próxima cuota: N.º 3"));
    }

    /**
     * Sin préstamos activos el reporte lo dice claramente.
     */
    @Test
    public void testSinPrestamosActivos() {
        String texto = reporte.generar(new ArrayList<>());
        assertTrue(texto.contains("No hay préstamos activos."));
    }

    /**
     * El reporte se guarda en un archivo y se puede leer igual.
     */
    @Test
    public void testGuardaElReporteEnArchivo() throws IOException {
        servicio.solicitarPrestamo(ana, 120000, 12);
        String texto = reporte.generar(servicio.listarPrestamos());
        File destino = new File(carpeta.getRoot(), "reporte.txt");
        reporte.guardar(texto, destino.getAbsolutePath());
        assertEquals(texto, Files.readString(destino.toPath()));
    }

    /**
     * No se acepta una lista nula.
     */
    @Test(expected = IllegalArgumentException.class)
    public void testNoAceptaListaNula() {
        reporte.generar(null);
    }

    /**
     * No se acepta guardar con la ruta vacía.
     */
    @Test(expected = IllegalArgumentException.class)
    public void testNoGuardaSinRuta() throws IOException {
        reporte.guardar("contenido", "  ");
    }
}
