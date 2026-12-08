/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package cr.ac.ulatina.coopetica.servicio;

import cr.ac.ulatina.coopetica.estrategia.InteresPreferencial;
import cr.ac.ulatina.coopetica.estrategia.InteresSimple;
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
 * @author Eduard Ulate Pruebas unitarias del servicio de préstamos.
 */
public class ServicioPrestamoTest {

    private ServicioPrestamo servicio;
    private Asociado ana;
    private Asociado carlos;

    /**
     * Prepara el servicio y dos asociados antes de cada prueba.
     */
    @Before
    public void setUp() {
        servicio = new ServicioPrestamo();
        servicio.setEstrategia(new InteresSimple(0.12));
        Sucursal sucursal = new Sucursal("S001", "Sucursal Central");
        ana = new Asociado("A001", "123456789", "Ana", "Mora",
                "88887777", "ana@gmail.com", sucursal);
        carlos = new Asociado("A002", "222333444", "Carlos", "Rojas",
                "88889999", "carlos@gmail.com", sucursal);
    }

    private double sumaDeCuotas(Prestamo prestamo) {
        double suma = 0;
        for (Cuota cuota : prestamo.getCuotas()) {
            suma += cuota.getMonto();
        }
        return suma;
    }

    /**
     * Al solicitar un préstamo se generan las cuotas con el interés incluido.
     */
    @Test
    public void testSolicitarGeneraCuotasConInteres() {
        Prestamo prestamo = servicio.solicitarPrestamo(ana, 120000, 12);
        assertEquals(EstadoPrestamo.ACTIVO, prestamo.getEstado());
        assertEquals(12, prestamo.getCuotas().size());
        assertEquals(134400, sumaDeCuotas(prestamo), 0.001);
    }

    /**
     * Un asociado no puede tener dos préstamos activos a la vez.
     */
    @Test(expected = IllegalStateException.class)
    public void testNoPermiteDosPrestamosActivos() {
        servicio.solicitarPrestamo(ana, 50000, 6);
        servicio.solicitarPrestamo(ana, 30000, 3);
    }

    /**
     * Otro asociado sí puede tener su propio préstamo activo.
     */
    @Test
    public void testOtroAsociadoPuedeSolicitar() {
        servicio.solicitarPrestamo(ana, 50000, 6);
        Prestamo deCarlos = servicio.solicitarPrestamo(carlos, 30000, 3);
        assertEquals(2, servicio.listarPrestamos().size());
        assertSame(deCarlos, servicio.buscarPrestamoActivo(carlos));
    }

    /**
     * Cancelar anula las cuotas y libera al asociado para pedir otro préstamo.
     */
    @Test
    public void testCancelarAnulaCuotasYPermiteNuevoPrestamo() {
        Prestamo primero = servicio.solicitarPrestamo(ana, 50000, 6);
        servicio.cancelarPrestamo(primero);
        assertEquals(EstadoPrestamo.CANCELADO, primero.getEstado());
        for (Cuota cuota : primero.getCuotas()) {
            assertTrue(cuota.isAnulada());
        }
        assertNull(servicio.buscarPrestamoActivo(ana));
        Prestamo segundo = servicio.solicitarPrestamo(ana, 20000, 4);
        assertEquals(2, servicio.listarPrestamosDeAsociado(ana).size());
        assertSame(segundo, servicio.buscarPrestamoActivo(ana));
    }

    /**
     * Cambiar la estrategia cambia el interés de los préstamos nuevos.
     */
    @Test
    public void testCambiarEstrategiaCambiaElTotal() {
        servicio.setEstrategia(new InteresPreferencial(0.12));
        Prestamo prestamo = servicio.solicitarPrestamo(ana, 120000, 12);
        assertEquals(127800, sumaDeCuotas(prestamo), 0.001);
    }

    /**
     * No se acepta una estrategia nula.
     */
    @Test(expected = IllegalArgumentException.class)
    public void testNoAceptaEstrategiaNula() {
        servicio.setEstrategia(null);
    }

    /**
     * No se acepta un asociado nulo.
     */
    @Test(expected = IllegalArgumentException.class)
    public void testNoAceptaAsociadoNulo() {
        servicio.solicitarPrestamo(null, 10000, 6);
    }

    /**
     * Si el monto es inválido no queda ningún préstamo registrado.
     */
    @Test
    public void testMontoInvalidoNoDejaPrestamo() {
        try {
            servicio.solicitarPrestamo(ana, 0, 6);
            fail("Debió lanzar IllegalArgumentException");
        } catch (IllegalArgumentException esperado) {
            assertTrue(servicio.listarPrestamos().isEmpty());
            assertNull(servicio.buscarPrestamoActivo(ana));
        }
    }
}
