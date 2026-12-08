/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package cr.ac.ulatina.coopetica.servicio;

import cr.ac.ulatina.coopetica.modelo.Aporte;
import cr.ac.ulatina.coopetica.modelo.Asociado;
import cr.ac.ulatina.coopetica.modelo.Sucursal;
import cr.ac.ulatina.coopetica.modelo.TipoAporte;
import org.junit.Before;
import org.junit.Test;
import static org.junit.Assert.*;

/**
 *
 * @author Eduard Ulate Pruebas unitarias del servicio de aportes.
 */
public class ServicioAporteTest {

    private ServicioAporte servicio;
    private Asociado ana;
    private Asociado carlos;

    /**
     * Prepara el servicio y dos asociados antes de cada prueba.
     */
    @Before
    public void setUp() {
        servicio = new ServicioAporte();
        Sucursal sucursal = new Sucursal("S001", "Sucursal Central");
        ana = new Asociado("A001", "123456789", "Ana", "Mora",
                "88887777", "ana@gmail.com", sucursal);
        carlos = new Asociado("A002", "222333444", "Carlos", "Rojas",
                "88889999", "carlos@gmail.com", sucursal);
    }

    /**
     * Un depósito aumenta el saldo de aportes.
     */
    @Test
    public void testDepositoAumentaSaldo() {
        servicio.registrarDeposito(ana, 10000);
        assertEquals(10000, servicio.consultarSaldoAportes(ana), 0.001);
    }

    /**
     * Un retiro válido disminuye el saldo de aportes.
     */
    @Test
    public void testRetiroDisminuyeSaldo() {
        servicio.registrarDeposito(ana, 10000);
        Aporte retiro = servicio.registrarRetiro(ana, 4000);
        assertEquals(TipoAporte.RETIRO, retiro.getTipo());
        assertEquals(6000, servicio.consultarSaldoAportes(ana), 0.001);
    }

    /**
     * Un retiro no puede dejar el saldo en negativo y no registra nada.
     */
    @Test
    public void testRetiroNoPermiteSaldoNegativo() {
        servicio.registrarDeposito(ana, 1000);
        try {
            servicio.registrarRetiro(ana, 5000);
            fail("Debió lanzar IllegalStateException");
        } catch (IllegalStateException esperado) {
            assertEquals(1000, servicio.consultarSaldoAportes(ana), 0.001);
            assertEquals(1, servicio.listarAportesDeAsociado(ana).size());
        }
    }

    /**
     * No se permite depositar un monto cero.
     */
    @Test(expected = IllegalArgumentException.class)
    public void testNoPermiteDepositoCero() {
        servicio.registrarDeposito(ana, 0);
    }

    /**
     * No se permite retirar un monto negativo.
     */
    @Test(expected = IllegalArgumentException.class)
    public void testNoPermiteRetiroNegativo() {
        servicio.registrarDeposito(ana, 1000);
        servicio.registrarRetiro(ana, -50);
    }

    /**
     * Cada asociado tiene su propio saldo de aportes.
     */
    @Test
    public void testSaldosIndependientesPorAsociado() {
        servicio.registrarDeposito(ana, 3000);
        servicio.registrarDeposito(carlos, 8000);
        assertEquals(3000, servicio.consultarSaldoAportes(ana), 0.001);
        assertEquals(8000, servicio.consultarSaldoAportes(carlos), 0.001);
        assertEquals(2, servicio.listarAportes().size());
    }
}
