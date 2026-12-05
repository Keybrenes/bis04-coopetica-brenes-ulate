/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/UnitTests/JUnit4TestClass.java to edit this template
 */
package cr.ac.ulatina.coopetica.servicio;

import cr.ac.ulatina.coopetica.modelo.Asociado;
import cr.ac.ulatina.coopetica.modelo.Sucursal;

import org.junit.Before;
import org.junit.Test;
import static org.junit.Assert.*;

/**
 * Pruebas unitarias del servicio de asociados.
 *
 * @author
 */
public class ServicioAsociadosTest {

    private ServicioAsociados servicio;
    private Sucursal sucursal;

    /**
     * Prepara los objetos necesarios antes de cada prueba.
     */
    @Before
    public void setUp() {
        servicio = new ServicioAsociados();
        sucursal = new Sucursal("S001", "Sucursal Central");
    }

    /**
     * Comprueba que se pueda registrar un asociado.
     */
    @Test
    public void testRegistrarAsociado() {
        Asociado asociado = new Asociado(
                "A001",
                "123456789",
                "Ana",
                "Mora",
                "88887777",
                "ana@gmail.com",
                sucursal
        );

        servicio.registrarAsociado(asociado);

        assertEquals(1, servicio.cantidadAsociados());
    }

    /**
     * Comprueba que se pueda buscar un asociado por cédula.
     */
    @Test
    public void testBuscarPorCedula() {
        Asociado asociado = new Asociado(
                "A002",
                "222333444",
                "Carlos",
                "Rojas",
                "88889999",
                "carlos@gmail.com",
                sucursal
        );

        servicio.registrarAsociado(asociado);

        Asociado encontrado =
                servicio.buscarPorCedula("222333444");

        assertNotNull(encontrado);
        assertEquals("Carlos", encontrado.getNombre());
    }

    /**
     * Comprueba que no se permita registrar cédulas duplicadas.
     */
    @Test(expected = IllegalArgumentException.class)
    public void testNoPermitirCedulasDuplicadas() {
        Asociado primero = new Asociado(
                "A003", "111222333", "Laura", "Vargas",
                "88881111", "laura@gmail.com", sucursal
        );

        Asociado segundo = new Asociado(
                "A004", "111222333", "Pedro", "Solano",
                "88882222", "pedro@gmail.com", sucursal
        );

        servicio.registrarAsociado(primero);
        servicio.registrarAsociado(segundo);
    }

    /**
     * Comprueba que se pueda eliminar un asociado.
     */
    @Test
    public void testEliminarAsociado() {
        Asociado asociado = new Asociado(
                "A005", "555666777", "María", "Jiménez",
                "88883333", "maria@gmail.com", sucursal
        );

        servicio.registrarAsociado(asociado);

        boolean eliminado =
                servicio.eliminarAsociado("555666777");

        assertTrue(eliminado);
        assertEquals(0, servicio.cantidadAsociados());
    }

    /**
     * Comprueba que el listado devuelva los asociados registrados.
     */
    @Test
    public void testListarAsociados() {
        Asociado asociado = new Asociado(
                "A006", "999888777", "Sofía", "Castro",
                "88884444", "sofia@gmail.com", sucursal
        );

        servicio.registrarAsociado(asociado);

        assertEquals(1, servicio.listarAsociados().size());
    }
}