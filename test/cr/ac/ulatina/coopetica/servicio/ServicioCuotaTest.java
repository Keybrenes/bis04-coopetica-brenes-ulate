/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package cr.ac.ulatina.coopetica.servicio;

import cr.ac.ulatina.coopetica.modelo.Asociado;
import cr.ac.ulatina.coopetica.modelo.Cuota;
import cr.ac.ulatina.coopetica.modelo.EstadoPrestamo;
import cr.ac.ulatina.coopetica.modelo.Prestamo;
import cr.ac.ulatina.coopetica.modelo.Sucursal;
import org.junit.Before;
import org.junit.Test;
import static org.junit.Assert.*;

/**
 *
 * @author Eduard Ulate Pruebas unitarias del servicio de cuotas.
 */
public class ServicioCuotaTest {

    private ServicioCuota servicio;
    private Prestamo prestamo;

    /**
     * Prepara un préstamo de 3 cuotas antes de cada prueba.
     */
    @Before
    public void setUp() {
        servicio = new ServicioCuota();
        Sucursal sucursal = new Sucursal("S001", "Sucursal Central");
        Asociado ana = new Asociado("A001", "123456789", "Ana", "Mora",
                "88887777", "ana@gmail.com", sucursal);
        prestamo = new Prestamo("PRE-0001", 3000, 3, ana);
        prestamo.generarCuotas(3000);
    }

    /**
     * Se listan todas las cuotas del préstamo.
     */
    @Test
    public void testListarCuotas() {
        assertEquals(3, servicio.listarCuotas(prestamo).size());
    }

    /**
     * Marcar una cuota como pagada la saca de las pendientes.
     */
    @Test
    public void testPagarCuotaLaQuitaDePendientes() {
        servicio.pagarCuota(prestamo, 1);
        assertTrue(prestamo.getCuotas().get(0).isPagada());
        assertEquals(2, servicio.listarCuotasPendientes(prestamo).size());
        assertEquals(EstadoPrestamo.ACTIVO, prestamo.getEstado());
    }

    /**
     * No se puede pagar dos veces la misma cuota.
     */
    @Test(expected = IllegalStateException.class)
    public void testNoPagaDosVecesLaMismaCuota() {
        servicio.pagarCuota(prestamo, 1);
        servicio.pagarCuota(prestamo, 1);
    }

    /**
     * Al pagar la última cuota pendiente el préstamo queda finalizado.
     */
    @Test
    public void testPagarTodasFinalizaElPrestamo() {
        servicio.pagarCuota(prestamo, 1);
        servicio.pagarCuota(prestamo, 2);
        servicio.pagarCuota(prestamo, 3);
        assertEquals(EstadoPrestamo.FINALIZADO, prestamo.getEstado());
        assertTrue(servicio.listarCuotasPendientes(prestamo).isEmpty());
    }

    /**
     * Las cuotas de un préstamo cancelado no se pueden pagar ni quedan
     * pendientes.
     */
    @Test
    public void testCuotasDePrestamoCanceladoNoSePagan() {
        prestamo.cancelar();
        assertTrue(servicio.listarCuotasPendientes(prestamo).isEmpty());
        try {
            servicio.pagarCuota(prestamo, 1);
            fail("Debió lanzar IllegalStateException");
        } catch (IllegalStateException esperado) {
            assertFalse(prestamo.getCuotas().get(0).isPagada());
        }
    }

    /**
     * No se puede pagar una cuota que no existe.
     */
    @Test(expected = IllegalArgumentException.class)
    public void testNoPagaCuotaInexistente() {
        servicio.pagarCuota(prestamo, 9);
    }

    /**
     * No se aceptan préstamos ni cuotas nulos.
     */
    @Test
    public void testNoAceptaNulos() {
        try {
            servicio.listarCuotas(null);
            fail("Debió lanzar IllegalArgumentException");
        } catch (IllegalArgumentException esperado) {
            // correcto
        }
        try {
            servicio.marcarCuotaPagada((Cuota) null);
            fail("Debió lanzar IllegalArgumentException");
        } catch (IllegalArgumentException esperado) {
            // correcto
        }
    }
}
