package cr.ac.ulatina.coopetica.servicio;

import cr.ac.ulatina.coopetica.modelo.Asociado;
import cr.ac.ulatina.coopetica.modelo.Sucursal;
import org.junit.Before;
import org.junit.Test;
import static org.junit.Assert.*;

/**
 * Pruebas del servicio de sucursales y de las validaciones de texto que
 * protegen los archivos de datos.
 *
 * @author Eduard Ulate
 */
public class ServicioSucursalesTest {

    private ServicioSucursales servicio;
    private ServicioAsociados servicioAsociados;

    /**
     * Crea servicios vacíos antes de cada prueba.
     */
    @Before
    public void setUp() {
        servicio = new ServicioSucursales();
        servicioAsociados = new ServicioAsociados();
    }

    /**
     * Las sucursales reciben códigos consecutivos.
     */
    @Test
    public void testRegistrarAsignaCodigosConsecutivos() {
        Sucursal primera = servicio.registrarSucursal("Heredia");
        Sucursal segunda = servicio.registrarSucursal("Alajuela");

        assertEquals("SUC-0001", primera.getCodigo());
        assertEquals("SUC-0002", segunda.getCodigo());
        assertEquals(2, servicio.listarSucursales().size());
    }

    /**
     * Un nombre con punto y coma se rechaza, porque rompería el archivo.
     */
    @Test(expected = IllegalArgumentException.class)
    public void testNombreConPuntoYComaSeRechaza() {
        servicio.registrarSucursal("San José; Centro");
    }

    /**
     * No se puede eliminar una sucursal que tiene asociados.
     */
    @Test(expected = IllegalStateException.class)
    public void testNoEliminaSucursalConAsociados() {
        Sucursal sucursal = servicio.registrarSucursal("Heredia");
        servicioAsociados.registrarAsociado("101110111", "Juan", "Pérez",
                "88881111", "juan@correo.com", sucursal);

        servicio.eliminarSucursal(sucursal.getCodigo(), servicioAsociados);
    }

    /**
     * Una sucursal sin asociados sí se elimina.
     */
    @Test
    public void testEliminaSucursalSinAsociados() {
        Sucursal sucursal = servicio.registrarSucursal("Heredia");

        assertTrue(servicio.eliminarSucursal(sucursal.getCodigo(), servicioAsociados));
        assertEquals(0, servicio.listarSucursales().size());
    }

    /**
     * Ningún dato de texto del asociado acepta punto y coma.
     */
    @Test
    public void testAsociadoRechazaPuntoYComa() {
        Sucursal sucursal = servicio.registrarSucursal("Heredia");
        String[][] casos = {
            {"Ana;María", "Mora", "8888", "ana@correo.com"},
            {"Ana", "Mora;Rojas", "8888", "ana@correo.com"},
            {"Ana", "Mora", "8888;1", "ana@correo.com"},
            {"Ana", "Mora", "8888", "ana;@correo.com"}
        };
        for (String[] caso : casos) {
            try {
                new Asociado("ASO-0001", "123456789", caso[0], caso[1],
                        caso[2], caso[3], sucursal);
                fail("Debió rechazar el punto y coma en: " + String.join(" | ", caso));
            } catch (IllegalArgumentException e) {
                assertTrue(e.getMessage().contains(";"));
            }
        }
    }

    /**
     * La cédula solo acepta números.
     */
    @Test(expected = IllegalArgumentException.class)
    public void testCedulaConLetrasSeRechaza() {
        Sucursal sucursal = servicio.registrarSucursal("Heredia");
        new Asociado("ASO-0001", "1-1111-1111", "Ana", "Mora", "", "", sucursal);
    }
}
