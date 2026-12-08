/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package cr.ac.ulatina.coopetica.servicio;

import cr.ac.ulatina.coopetica.modelo.Aporte;
import cr.ac.ulatina.coopetica.modelo.Asociado;
import cr.ac.ulatina.coopetica.modelo.Cuenta;
import cr.ac.ulatina.coopetica.modelo.CuentaAhorro;
import cr.ac.ulatina.coopetica.modelo.EstadoPrestamo;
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
 * @author Eduard Ulate Pruebas de la carga de listas guardadas en los
 * servicios.
 */
public class CargaServiciosTest {

    private Asociado ana;
    private Asociado carlos;

    /**
     * Prepara dos asociados antes de cada prueba.
     */
    @Before
    public void setUp() {
        Sucursal sucursal = new Sucursal("S001", "Sucursal Central");
        ana = new Asociado("A001", "123456789", "Ana", "Mora",
                "88887777", "ana@gmail.com", sucursal);
        carlos = new Asociado("A002", "222333444", "Carlos", "Rojas",
                "88889999", "carlos@gmail.com", sucursal);
    }

    /**
     * Después de cargar cuentas, la siguiente continúa el consecutivo.
     */
    @Test
    public void testCuentasContinuanElConsecutivo() {
        List<Cuenta> guardadas = new ArrayList<>();
        guardadas.add(new CuentaAhorro("CTA-0007", ana, 100, LocalDate.of(2026, 1, 5), true, 0.03));
        ServicioCuenta servicio = new ServicioCuenta();
        servicio.cargarCuentas(guardadas);
        assertEquals(1, servicio.listarCuentas().size());
        assertEquals("CTA-0008", servicio.abrirCuentaAhorro(ana).getNumeroCuenta());
    }

    /**
     * Cargar dos veces reemplaza la lista y no la duplica.
     */
    @Test
    public void testCargarReemplazaLaLista() {
        List<Cuenta> guardadas = new ArrayList<>();
        guardadas.add(new CuentaAhorro("CTA-0002", ana, 0, LocalDate.of(2026, 1, 5), true, 0.03));
        ServicioCuenta servicio = new ServicioCuenta();
        servicio.cargarCuentas(guardadas);
        servicio.cargarCuentas(guardadas);
        assertEquals(1, servicio.listarCuentas().size());
    }

    /**
     * Después de cargar aportes, el saldo se recupera y el consecutivo
     * continúa.
     */
    @Test
    public void testAportesRecuperanSaldoYConsecutivo() {
        List<Aporte> guardados = new ArrayList<>();
        guardados.add(new Aporte("APO-0003", 5000, TipoAporte.DEPOSITO, ana, LocalDate.of(2026, 2, 1)));
        ServicioAporte servicio = new ServicioAporte();
        servicio.cargarAportes(guardados);
        assertEquals(5000, servicio.consultarSaldoAportes(ana), 0.001);
        assertEquals("APO-0004", servicio.registrarDeposito(ana, 100).getNumero());
    }

    /**
     * Después de cargar préstamos, el consecutivo continúa y el préstamo único
     * se respeta.
     */
    @Test
    public void testPrestamosRespetanConsecutivoYPrestamoUnico() {
        List<Prestamo> guardados = new ArrayList<>();
        guardados.add(new Prestamo("PRE-0004", 1000, 2, ana, LocalDate.of(2026, 5, 1),
                EstadoPrestamo.ACTIVO, new ArrayList<>()));
        ServicioPrestamo servicio = new ServicioPrestamo();
        servicio.cargarPrestamos(guardados);
        assertEquals("PRE-0005", servicio.solicitarPrestamo(carlos, 2000, 3).getNumeroPrestamo());
        try {
            servicio.solicitarPrestamo(ana, 500, 2);
            fail("Debió lanzar IllegalStateException");
        } catch (IllegalStateException esperado) {
            assertEquals(2, servicio.listarPrestamos().size());
        }
    }

    /**
     * No se acepta cargar una lista nula.
     */
    @Test(expected = IllegalArgumentException.class)
    public void testNoAceptaListaNula() {
        new ServicioAporte().cargarAportes(null);
    }

    /**
     * Un código sin número válido cuenta como cero y no rompe la carga.
     */
    @Test
    public void testCodigoSinNumeroNoRompe() {
        assertEquals(0, Numeracion.extraerNumero("SIN-NUMERO"));
        assertEquals(0, Numeracion.extraerNumero(null));
        assertEquals(12, Numeracion.extraerNumero("CTA-0012"));
    }
}
