/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package cr.ac.ulatina.coopetica.modelo;

import java.util.ArrayList;
import org.junit.Before;
import org.junit.Test;
import static org.junit.Assert.*;

/**
 *
 * @author Eduard Ulate Pruebas unitarias de préstamos y sus cuotas.
 */
public class PrestamoTest {

    private Asociado asociado;

    /**
     * Crea el asociado usado en las pruebas.
     */
    @Before
    public void setUp() {
        Sucursal sucursal = new Sucursal("S001", "Sucursal Central");
        asociado = new Asociado("A001", "123456789", "Ana", "Mora",
                "88887777", "ana@gmail.com", sucursal);
    }

    /**
     * Se genera una cuota por mes, numeradas y con vencimientos mensuales.
     */
    @Test
    public void testGeneraUnaCuotaPorMes() {
        Prestamo prestamo = new Prestamo("PRE-0001", 120000, 12, asociado);
        prestamo.generarCuotas(120000);
        ArrayList<Cuota> cuotas = prestamo.getCuotas();
        assertEquals(12, cuotas.size());
        assertEquals(1, cuotas.get(0).getNumeroCuota());
        assertEquals(prestamo.getFechaSolicitud().plusMonths(1), cuotas.get(0).getFechaVencimiento());
        assertEquals(prestamo.getFechaSolicitud().plusMonths(12), cuotas.get(11).getFechaVencimiento());
    }

    /**
     * La suma de las cuotas es exactamente el monto total, aunque haya
     * redondeo.
     */
    @Test
    public void testSumaDeCuotasIgualAlTotal() {
        Prestamo prestamo = new Prestamo("PRE-0002", 100, 3, asociado);
        prestamo.generarCuotas(100);
        double suma = 0;
        for (Cuota cuota : prestamo.getCuotas()) {
            suma += cuota.getMonto();
        }
        assertEquals(100, suma, 0.001);
    }

    /**
     * No se pueden generar las cuotas dos veces.
     */
    @Test(expected = IllegalStateException.class)
    public void testNoGeneraCuotasDosVeces() {
        Prestamo prestamo = new Prestamo("PRE-0003", 5000, 2, asociado);
        prestamo.generarCuotas(5000);
        prestamo.generarCuotas(5000);
    }

    /**
     * Cancelar el préstamo anula todas sus cuotas.
     */
    @Test
    public void testCancelarAnulaLasCuotas() {
        Prestamo prestamo = new Prestamo("PRE-0004", 6000, 3, asociado);
        prestamo.generarCuotas(6000);
        prestamo.cancelar();
        assertEquals(EstadoPrestamo.CANCELADO, prestamo.getEstado());
        for (Cuota cuota : prestamo.getCuotas()) {
            assertTrue(cuota.isAnulada());
        }
    }

    /**
     * Una cuota anulada no se puede pagar.
     */
    @Test(expected = IllegalStateException.class)
    public void testNoSePuedePagarCuotaAnulada() {
        Prestamo prestamo = new Prestamo("PRE-0005", 6000, 3, asociado);
        prestamo.generarCuotas(6000);
        prestamo.cancelar();
        prestamo.getCuotas().get(0).marcarPagada();
    }

    /**
     * Al pagar todas las cuotas el préstamo pasa a finalizado.
     */
    @Test
    public void testFinalizaAlPagarTodasLasCuotas() {
        Prestamo prestamo = new Prestamo("PRE-0006", 4000, 2, asociado);
        prestamo.generarCuotas(4000);
        for (Cuota cuota : prestamo.getCuotas()) {
            cuota.marcarPagada();
        }
        prestamo.verificarFinalizacion();
        assertEquals(EstadoPrestamo.FINALIZADO, prestamo.getEstado());
    }

    /**
     * El plazo debe ser de al menos un mes.
     */
    @Test(expected = IllegalArgumentException.class)
    public void testNoPermitePlazoCero() {
        new Prestamo("PRE-0007", 1000, 0, asociado);
    }
}
