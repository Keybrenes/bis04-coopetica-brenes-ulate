/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package cr.ac.ulatina.coopetica.servicio;

import cr.ac.ulatina.coopetica.estrategia.InteresSimple;
import cr.ac.ulatina.coopetica.modelo.Aporte;
import cr.ac.ulatina.coopetica.modelo.Asociado;
import cr.ac.ulatina.coopetica.modelo.Cuenta;
import cr.ac.ulatina.coopetica.modelo.CuentaAhorro;
import cr.ac.ulatina.coopetica.modelo.Prestamo;
import cr.ac.ulatina.coopetica.modelo.Sucursal;
import cr.ac.ulatina.coopetica.modelo.TipoAporte;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import org.junit.Before;
import org.junit.Test;
import static org.junit.Assert.*;

/**
 *
 * @author Eduard Ulate Pruebas de que los servicios mantienen sincronizadas las
 * listas del asociado.
 */
public class IntegracionAsociadoTest {

    private Asociado ana;
    private ServicioCuenta servicioCuenta;
    private ServicioAporte servicioAporte;
    private ServicioPrestamo servicioPrestamo;

    /**
     * Prepara un asociado y los tres servicios antes de cada prueba.
     */
    @Before
    public void setUp() {
        Sucursal sucursal = new Sucursal("S001", "Sucursal Central");
        ana = new Asociado("A001", "123456789", "Ana", "Mora",
                "88887777", "ana@gmail.com", sucursal);
        servicioCuenta = new ServicioCuenta();
        servicioAporte = new ServicioAporte();
        servicioPrestamo = new ServicioPrestamo();
        servicioPrestamo.setEstrategia(new InteresSimple(0.12));
    }

    /**
     * Al abrir una cuenta, el asociado la recibe en su lista.
     */
    @Test
    public void testAbrirCuentaLaAgregaAlAsociado() {
        Cuenta cuenta = servicioCuenta.abrirCuentaAhorro(ana);
        assertEquals(1, ana.getCuentas().size());
        assertSame(cuenta, ana.getCuentas().get(0));
    }

    /**
     * Al registrar un aporte, el asociado lo recibe en su lista.
     */
    @Test
    public void testRegistrarAporteLoAgregaAlAsociado() {
        Aporte aporte = servicioAporte.registrarDeposito(ana, 5000);
        assertEquals(1, ana.getAportes().size());
        assertSame(aporte, ana.getAportes().get(0));
    }

    /**
     * La regla del préstamo único se apoya en tienePrestamoActivo del asociado.
     */
    @Test
    public void testSolicitarPrestamoActivaLaReglaDelAsociado() {
        assertFalse(ana.tienePrestamoActivo());
        servicioPrestamo.solicitarPrestamo(ana, 120000, 6);
        assertTrue(ana.tienePrestamoActivo());
        assertEquals(1, ana.getPrestamos().size());
        try {
            servicioPrestamo.solicitarPrestamo(ana, 50000, 3);
            fail("Debía rechazar un segundo préstamo activo");
        } catch (IllegalStateException e) {
            assertEquals("El asociado ya tiene un préstamo activo.", e.getMessage());
        }
    }

    /**
     * Cancelar el préstamo libera al asociado para pedir otro.
     */
    @Test
    public void testCancelarPrestamoPermitePedirOtro() {
        Prestamo primero = servicioPrestamo.solicitarPrestamo(ana, 120000, 6);
        servicioPrestamo.cancelarPrestamo(primero);
        assertFalse(ana.tienePrestamoActivo());
        Prestamo segundo = servicioPrestamo.solicitarPrestamo(ana, 80000, 4);
        assertEquals(2, ana.getPrestamos().size());
        assertSame(segundo, servicioPrestamo.buscarPrestamoActivo(ana));
    }

    /**
     * Al cargar préstamos desde archivo, el asociado vuelve a tener su préstamo
     * activo y la regla sigue aplicando.
     */
    @Test
    public void testCargarPrestamosRestauraLaListaDelAsociado() {
        Prestamo original = new Prestamo("PRE-0001", 120000, 6, ana);
        original.generarCuotas(130000);
        List<Prestamo> cargados = new ArrayList<>();
        cargados.add(original);
        servicioPrestamo.cargarPrestamos(cargados);
        assertTrue(ana.tienePrestamoActivo());
        try {
            servicioPrestamo.solicitarPrestamo(ana, 50000, 3);
            fail("Debía rechazar un segundo préstamo activo");
        } catch (IllegalStateException e) {
            assertEquals("El asociado ya tiene un préstamo activo.", e.getMessage());
        }
    }

    /**
     * Al cargar cuentas y aportes desde archivo, el asociado recupera sus
     * listas.
     */
    @Test
    public void testCargarCuentasYAportesRestauraLasListasDelAsociado() {
        List<Cuenta> cuentas = new ArrayList<>();
        cuentas.add(new CuentaAhorro("CTA-0001", ana, 1000, LocalDate.of(2026, 12, 1), true, 0.03));
        servicioCuenta.cargarCuentas(cuentas);
        List<Aporte> aportes = new ArrayList<>();
        aportes.add(new Aporte("APO-0001", 5000, TipoAporte.DEPOSITO, ana, LocalDate.of(2026, 12, 2)));
        servicioAporte.cargarAportes(aportes);
        assertEquals(1, ana.getCuentas().size());
        assertEquals(1, ana.getAportes().size());
        assertEquals("CTA-0002", servicioCuenta.abrirCuentaAhorro(ana).getNumeroCuenta());
    }
}
