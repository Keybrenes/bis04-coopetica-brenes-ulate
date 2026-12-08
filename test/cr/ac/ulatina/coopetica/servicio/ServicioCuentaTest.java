/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package cr.ac.ulatina.coopetica.servicio;

import cr.ac.ulatina.coopetica.modelo.Asociado;
import cr.ac.ulatina.coopetica.modelo.Cuenta;
import cr.ac.ulatina.coopetica.modelo.CuentaAhorro;
import cr.ac.ulatina.coopetica.modelo.CuentaCorriente;
import cr.ac.ulatina.coopetica.modelo.Sucursal;
import org.junit.Before;
import org.junit.Test;
import static org.junit.Assert.*;

/**
 *
 * @author Eduard Ulate Pruebas unitarias del servicio de cuentas.
 */
public class ServicioCuentaTest {

    private ServicioCuenta servicio;
    private Asociado ana;
    private Asociado carlos;

    /**
     * Prepara el servicio y dos asociados antes de cada prueba.
     */
    @Before
    public void setUp() {
        servicio = new ServicioCuenta();
        Sucursal sucursal = new Sucursal("S001", "Sucursal Central");
        ana = new Asociado("A001", "123456789", "Ana", "Mora",
                "88887777", "ana@gmail.com", sucursal);
        carlos = new Asociado("A002", "222333444", "Carlos", "Rojas",
                "88889999", "carlos@gmail.com", sucursal);
    }

    /**
     * Un asociado puede tener varias cuentas de distinto tipo.
     */
    @Test
    public void testAsociadoConVariasCuentas() {
        servicio.abrirCuentaAhorro(ana);
        servicio.abrirCuentaCorriente(ana);
        assertEquals(2, servicio.listarCuentasDeAsociado(ana).size());
    }

    /**
     * Las cuentas reciben números distintos y se pueden buscar.
     */
    @Test
    public void testBuscarPorNumero() {
        CuentaAhorro primera = servicio.abrirCuentaAhorro(ana);
        CuentaCorriente segunda = servicio.abrirCuentaCorriente(carlos);
        assertNotEquals(primera.getNumeroCuenta(), segunda.getNumeroCuenta());
        assertSame(segunda, servicio.buscarPorNumero(segunda.getNumeroCuenta()));
        assertNull(servicio.buscarPorNumero("NO-EXISTE"));
    }

    /**
     * Cada asociado solo ve sus propias cuentas.
     */
    @Test
    public void testListarSoloCuentasDelAsociado() {
        servicio.abrirCuentaAhorro(ana);
        servicio.abrirCuentaAhorro(carlos);
        assertEquals(1, servicio.listarCuentasDeAsociado(ana).size());
        assertEquals(2, servicio.listarCuentas().size());
    }

    /**
     * Depositar y retirar a través del servicio actualiza el saldo.
     */
    @Test
    public void testDepositoYRetiroPorServicio() {
        Cuenta cuenta = servicio.abrirCuentaAhorro(ana);
        servicio.realizarDeposito(cuenta, 5000);
        servicio.realizarRetiro(cuenta, 2000);
        assertEquals(3000, cuenta.consultarSaldo(), 0.001);
    }

    /**
     * No se puede abrir una cuenta sin asociado.
     */
    @Test(expected = IllegalArgumentException.class)
    public void testNoAbrirCuentaSinAsociado() {
        servicio.abrirCuentaAhorro(null);
    }
}
