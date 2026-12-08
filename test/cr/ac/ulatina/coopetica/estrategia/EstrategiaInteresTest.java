/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package cr.ac.ulatina.coopetica.estrategia;

import org.junit.Test;
import static org.junit.Assert.*;

/**
 *
 * @author Eduard Ulate Pruebas unitarias de las políticas de cálculo de
 * interés.
 */
public class EstrategiaInteresTest {

    /**
     * El interés simple se calcula sobre el monto completo.
     */
    @Test
    public void testInteresSimple() {
        EstrategiaInteres estrategia = new InteresSimple(0.12);
        assertEquals(14400, estrategia.calcularInteres(120000, 12), 0.001);
    }

    /**
     * El interés preferencial se calcula sobre saldos y es menor con la misma
     * tasa.
     */
    @Test
    public void testInteresPreferencial() {
        EstrategiaInteres estrategia = new InteresPreferencial(0.12);
        assertEquals(7800, estrategia.calcularInteres(120000, 12), 0.001);
    }

    /**
     * Polimorfismo: la misma llamada da resultados distintos según la política.
     */
    @Test
    public void testPoliticasIntercambiables() {
        EstrategiaInteres simple = new InteresSimple(0.12);
        EstrategiaInteres preferencial = new InteresPreferencial(0.12);
        assertTrue(simple.calcularInteres(50000, 6) > preferencial.calcularInteres(50000, 6));
    }

    /**
     * No se acepta un monto cero.
     */
    @Test(expected = IllegalArgumentException.class)
    public void testNoAceptaMontoCero() {
        new InteresSimple(0.12).calcularInteres(0, 12);
    }

    /**
     * No se acepta un plazo menor a un mes.
     */
    @Test(expected = IllegalArgumentException.class)
    public void testNoAceptaPlazoCero() {
        new InteresPreferencial(0.12).calcularInteres(1000, 0);
    }

    /**
     * No se acepta una tasa negativa.
     */
    @Test(expected = IllegalArgumentException.class)
    public void testNoAceptaTasaNegativa() {
        new InteresSimple(-0.05);
    }
}
