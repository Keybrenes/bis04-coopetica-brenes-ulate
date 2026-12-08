/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package cr.ac.ulatina.coopetica.modelo;

import java.time.LocalDate;
import java.util.ArrayList;
import org.junit.Before;
import org.junit.Test;
import static org.junit.Assert.*;

/**
 *
 * @author Eduard Ulate Pruebas de los constructores que restauran objetos
 * guardados en archivos.
 */
public class RestauracionTest {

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
     * Una cuenta de ahorro restaurada conserva su saldo y su fecha.
     */
    @Test
    public void testRestauraCuentaAhorro() {
        LocalDate fecha = LocalDate.of(2026, 3, 15);
        CuentaAhorro cuenta = new CuentaAhorro("CTA-0007", asociado, 2500.5, fecha, true, 0.04);
        assertEquals(2500.5, cuenta.getSaldo(), 0.001);
        assertEquals(fecha, cuenta.getFechaApertura());
        assertEquals(0.04, cuenta.getTasaInteres(), 0.0001);
    }

    /**
     * Una cuenta de ahorro no se puede restaurar con saldo negativo.
     */
    @Test(expected = IllegalArgumentException.class)
    public void testNoRestauraAhorroConSaldoNegativo() {
        new CuentaAhorro("CTA-0008", asociado, -10, LocalDate.of(2026, 3, 15), true, 0.04);
    }

    /**
     * Una cuenta corriente puede restaurarse sobregirada dentro de su límite.
     */
    @Test
    public void testRestauraCorrienteSobregirada() {
        CuentaCorriente cuenta = new CuentaCorriente("CTA-0009", asociado, -300,
                LocalDate.of(2026, 4, 1), true, 500);
        assertEquals(-300, cuenta.getSaldo(), 0.001);
    }

    /**
     * Una cuenta corriente no se puede restaurar por debajo de su límite de
     * sobregiro.
     */
    @Test(expected = IllegalArgumentException.class)
    public void testNoRestauraCorrientePasadaDelLimite() {
        new CuentaCorriente("CTA-0010", asociado, -900, LocalDate.of(2026, 4, 1), true, 500);
    }

    /**
     * Un aporte restaurado conserva su fecha original.
     */
    @Test
    public void testRestauraAporteConSuFecha() {
        LocalDate fecha = LocalDate.of(2026, 1, 20);
        Aporte aporte = new Aporte("APO-0003", 1500, TipoAporte.DEPOSITO, asociado, fecha);
        assertEquals(fecha, aporte.getFecha());
        assertEquals(1500, aporte.getMonto(), 0.001);
    }

    /**
     * Un préstamo restaurado conserva su estado, su fecha y sus cuotas.
     */
    @Test
    public void testRestauraPrestamoConCuotas() {
        LocalDate fecha = LocalDate.of(2026, 5, 10);
        ArrayList<Cuota> cuotas = new ArrayList<>();
        cuotas.add(new Cuota(1, 500, fecha.plusMonths(1), true, false));
        cuotas.add(new Cuota(2, 500, fecha.plusMonths(2), false, false));
        Prestamo prestamo = new Prestamo("PRE-0004", 900, 2, asociado, fecha,
                EstadoPrestamo.ACTIVO, cuotas);
        assertEquals(fecha, prestamo.getFechaSolicitud());
        assertEquals(2, prestamo.getCuotas().size());
        assertTrue(prestamo.getCuotas().get(0).isPagada());
        assertFalse(prestamo.getCuotas().get(1).isPagada());
    }

    /**
     * Un préstamo restaurado debe tener ninguna cuota o una por cada mes del
     * plazo.
     */
    @Test(expected = IllegalArgumentException.class)
    public void testNoRestauraPrestamoConCuotasIncompletas() {
        ArrayList<Cuota> cuotas = new ArrayList<>();
        cuotas.add(new Cuota(1, 500, LocalDate.of(2026, 6, 10)));
        new Prestamo("PRE-0005", 900, 3, asociado, LocalDate.of(2026, 5, 10),
                EstadoPrestamo.ACTIVO, cuotas);
    }
}
