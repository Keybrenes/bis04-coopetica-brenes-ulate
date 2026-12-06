/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package cr.ac.ulatina.coopetica.modelo;

import org.junit.Before;
import org.junit.Test;
import static org.junit.Assert.*;

/**
 *
 * @author Eduard Ulate
 * Pruebas unitarias de la jerarquia de cuentas.
 */
public class CuentaTest {

    private Asociado asociado;

    /**
     * Crea el asociado titular usado en las pruebas.
     */
    @Before
    public void setUp() {
        Sucursal sucursal = new Sucursal("S001", "Sucursal Central");
        asociado = new Asociado("A001", "123456789", "Ana", "Mora",
                "88887777", "ana@gmail.com", sucursal);
    }

    /**
     * Un depósito válido aumenta el saldo.
     */
    @Test
    public void testDepositarAumentaSaldo() {
        CuentaAhorro cuenta = new CuentaAhorro("C001", asociado, 0.03);
        cuenta.depositar(1000);
        assertEquals(1000, cuenta.consultarSaldo(), 0.001);
    }

    /**
     * No se permite depositar cero.
     */
    @Test(expected = IllegalArgumentException.class)
    public void testNoPermiteDepositoCero() {
        new CuentaAhorro("C002", asociado, 0.03).depositar(0);
    }

    /**
     * Una cuenta de ahorro no deja el saldo en negativo.
     */
    @Test(expected = IllegalStateException.class)
    public void testAhorroNoPermiteSaldoNegativo() {
        CuentaAhorro cuenta = new CuentaAhorro("C003", asociado, 0.03);
        cuenta.depositar(100);
        cuenta.retirar(200);
    }

    /**
     * Una cuenta corriente permite sobregiro dentro del límite.
     */
    @Test
    public void testCorrientePermiteSobregiro() {
        CuentaCorriente cuenta = new CuentaCorriente("C004", asociado, 500);
        cuenta.depositar(100);
        cuenta.retirar(400);
        assertEquals(-300, cuenta.consultarSaldo(), 0.001);
    }

    /**
     * Polimorfismo: la misma llamada se comporta distinto según la cuenta.
     */
    @Test
    public void testPolimorfismoRetirar() {
        Cuenta ahorro = new CuentaAhorro("C005", asociado, 0.03);
        Cuenta corriente = new CuentaCorriente("C006", asociado, 500);
        corriente.retirar(200);
        assertEquals(-200, corriente.consultarSaldo(), 0.001);
        try {
            ahorro.retirar(200);
            fail("Debió lanzar IllegalStateException");
        } catch (IllegalStateException esperado) {
            assertEquals(0, ahorro.consultarSaldo(), 0.001);
        }
    }
}
