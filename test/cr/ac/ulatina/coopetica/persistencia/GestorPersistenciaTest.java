/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package cr.ac.ulatina.coopetica.persistencia;

import cr.ac.ulatina.coopetica.estrategia.InteresSimple;
import cr.ac.ulatina.coopetica.modelo.Aporte;
import cr.ac.ulatina.coopetica.modelo.Asociado;
import cr.ac.ulatina.coopetica.modelo.Cuenta;
import cr.ac.ulatina.coopetica.modelo.CuentaAhorro;
import cr.ac.ulatina.coopetica.modelo.CuentaCorriente;
import cr.ac.ulatina.coopetica.modelo.Cuota;
import cr.ac.ulatina.coopetica.modelo.EstadoPrestamo;
import cr.ac.ulatina.coopetica.modelo.Prestamo;
import cr.ac.ulatina.coopetica.modelo.Sucursal;
import cr.ac.ulatina.coopetica.servicio.ServicioAporte;
import cr.ac.ulatina.coopetica.servicio.ServicioCuenta;
import cr.ac.ulatina.coopetica.servicio.ServicioCuota;
import cr.ac.ulatina.coopetica.servicio.ServicioPrestamo;
import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.util.ArrayList;
import org.junit.After;
import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;
import org.junit.rules.TemporaryFolder;
import static org.junit.Assert.*;

/**
 *
 * @author Eduard Ulate Pruebas del gestor de persistencia. Escriben en una
 * carpeta temporal.
 */
public class GestorPersistenciaTest {

    @Rule
    public TemporaryFolder carpeta = new TemporaryFolder();

    private GestorPersistencia gestor;
    private Asociado ana;
    private Asociado carlos;
    private ArrayList<Asociado> asociados;

    /**
     * Apunta el gestor a la carpeta temporal y crea dos asociados.
     */
    @Before
    public void setUp() {
        gestor = GestorPersistencia.getInstancia();
        gestor.setCarpetaDatos(carpeta.getRoot().getAbsolutePath());
        Sucursal sucursal = new Sucursal("S001", "Sucursal Central");
        ana = new Asociado("A001", "123456789", "Ana", "Mora",
                "88887777", "ana@gmail.com", sucursal);
        carlos = new Asociado("A002", "222333444", "Carlos", "Rojas",
                "88889999", "carlos@gmail.com", sucursal);
        asociados = new ArrayList<>();
        asociados.add(ana);
        asociados.add(carlos);
    }

    /**
     * Devuelve el gestor a la carpeta real al terminar cada prueba.
     */
    @After
    public void tearDown() {
        gestor.setCarpetaDatos(GestorPersistencia.CARPETA_DEFECTO);
    }

    private void escribirArchivo(String nombre, String contenido) throws IOException {
        Files.writeString(new File(carpeta.getRoot(), nombre).toPath(), contenido);
    }

    /**
     * Siempre se obtiene el mismo gestor.
     */
    @Test
    public void testEsSingleton() {
        assertSame(GestorPersistencia.getInstancia(), GestorPersistencia.getInstancia());
    }

    /**
     * Sin archivos guardados, cargar devuelve listas vacías.
     */
    @Test
    public void testSinArchivosDevuelveListasVacias() throws IOException {
        assertTrue(gestor.cargarCuentas(asociados).isEmpty());
        assertTrue(gestor.cargarAportes(asociados).isEmpty());
        assertTrue(gestor.cargarPrestamos(asociados).isEmpty());
    }

    /**
     * Las cuentas se guardan y se recuperan con tipo, saldo y titular.
     */
    @Test
    public void testGuardaYCargaCuentas() throws IOException {
        ServicioCuenta servicio = new ServicioCuenta();
        CuentaAhorro ahorro = servicio.abrirCuentaAhorro(ana);
        servicio.realizarDeposito(ahorro, 2500.5);
        CuentaCorriente corriente = servicio.abrirCuentaCorriente(carlos);
        servicio.realizarRetiro(corriente, 300);
        gestor.guardarCuentas(servicio.listarCuentas());

        ArrayList<Cuenta> cargadas = gestor.cargarCuentas(asociados);
        assertEquals(2, cargadas.size());
        assertTrue(cargadas.get(0) instanceof CuentaAhorro);
        assertEquals("CTA-0001", cargadas.get(0).getNumeroCuenta());
        assertEquals(2500.5, cargadas.get(0).getSaldo(), 0.001);
        assertSame(ana, cargadas.get(0).getTitular());
        assertTrue(cargadas.get(1) instanceof CuentaCorriente);
        assertEquals(-300, cargadas.get(1).getSaldo(), 0.001);
        assertSame(carlos, cargadas.get(1).getTitular());
    }

    /**
     * Los aportes se recuperan y el servicio sigue numerando desde donde quedó.
     */
    @Test
    public void testGuardaYCargaAportes() throws IOException {
        ServicioAporte servicio = new ServicioAporte();
        servicio.registrarDeposito(ana, 5000);
        servicio.registrarRetiro(ana, 1200);
        gestor.guardarAportes(servicio.listarAportes());

        ServicioAporte nuevo = new ServicioAporte();
        nuevo.cargarAportes(gestor.cargarAportes(asociados));
        assertEquals(3800, nuevo.consultarSaldoAportes(ana), 0.001);
        assertEquals("APO-0003", nuevo.registrarDeposito(ana, 100).getNumero());
    }

    /**
     * Los préstamos conservan estado, fecha y el pago de sus cuotas, y la regla
     * del préstamo único sigue aplicando después de reabrir.
     */
    @Test
    public void testGuardaYCargaPrestamosConCuotas() throws IOException {
        ServicioPrestamo servicio = new ServicioPrestamo();
        servicio.setEstrategia(new InteresSimple(0.12));
        Prestamo original = servicio.solicitarPrestamo(ana, 12000, 6);
        ServicioCuota cuotas = new ServicioCuota();
        cuotas.pagarCuota(original, 1);
        cuotas.pagarCuota(original, 2);
        gestor.guardarPrestamos(servicio.listarPrestamos());

        ArrayList<Prestamo> cargados = gestor.cargarPrestamos(asociados);
        assertEquals(1, cargados.size());
        Prestamo cargado = cargados.get(0);
        assertEquals(EstadoPrestamo.ACTIVO, cargado.getEstado());
        assertEquals(original.getFechaSolicitud(), cargado.getFechaSolicitud());
        assertEquals(6, cargado.getCuotas().size());
        assertTrue(cargado.getCuotas().get(1).isPagada());
        assertFalse(cargado.getCuotas().get(2).isPagada());
        double sumaOriginal = 0;
        double sumaCargada = 0;
        for (Cuota cuota : original.getCuotas()) {
            sumaOriginal += cuota.getMonto();
        }
        for (Cuota cuota : cargado.getCuotas()) {
            sumaCargada += cuota.getMonto();
        }
        assertEquals(sumaOriginal, sumaCargada, 0.001);

        ServicioPrestamo nuevo = new ServicioPrestamo();
        nuevo.cargarPrestamos(cargados);
        assertEquals("PRE-0002", nuevo.solicitarPrestamo(carlos, 1000, 2).getNumeroPrestamo());
        try {
            nuevo.solicitarPrestamo(ana, 500, 2);
            fail("Debió lanzar IllegalStateException");
        } catch (IllegalStateException esperado) {
            assertEquals(2, nuevo.listarPrestamos().size());
        }
    }

    /**
     * Un préstamo cancelado conserva sus cuotas anuladas.
     */
    @Test
    public void testPrestamoCanceladoConservaCuotasAnuladas() throws IOException {
        ServicioPrestamo servicio = new ServicioPrestamo();
        Prestamo prestamo = servicio.solicitarPrestamo(ana, 3000, 3);
        servicio.cancelarPrestamo(prestamo);
        gestor.guardarPrestamos(servicio.listarPrestamos());

        Prestamo cargado = gestor.cargarPrestamos(asociados).get(0);
        assertEquals(EstadoPrestamo.CANCELADO, cargado.getEstado());
        for (Cuota cuota : cargado.getCuotas()) {
            assertTrue(cuota.isAnulada());
        }
    }

    /**
     * Una línea con campos de menos lanza IOException indicando el problema.
     */
    @Test(expected = IOException.class)
    public void testLineaConCamposFaltantesLanzaIOException() throws IOException {
        escribirArchivo("cuentas.txt", "AHORRO;CTA-0001\n");
        gestor.cargarCuentas(asociados);
    }

    /**
     * Una cuenta de un asociado que no existe lanza IOException.
     */
    @Test(expected = IOException.class)
    public void testAsociadoInexistenteLanzaIOException() throws IOException {
        escribirArchivo("cuentas.txt", "AHORRO;CTA-0001;999;100.0;2026-01-05;true;0.03\n");
        gestor.cargarCuentas(asociados);
    }

    /**
     * Un saldo imposible en el archivo lanza IOException en lugar de cargar
     * datos inválidos.
     */
    @Test(expected = IOException.class)
    public void testSaldoInvalidoLanzaIOException() throws IOException {
        escribirArchivo("cuentas.txt", "AHORRO;CTA-0001;123456789;-5.0;2026-01-05;true;0.03\n");
        gestor.cargarCuentas(asociados);
    }
}
