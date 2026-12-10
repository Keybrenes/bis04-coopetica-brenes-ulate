package cr.ac.ulatina.coopetica.modelo;

/**
 * Estado en que se encuentra un préstamo.
 *
 * @author Eduard Ulate
 */
public enum EstadoPrestamo {

    /**
     * El préstamo está vigente y tiene cuotas por pagar.
     */
    ACTIVO,
    /**
     * El préstamo fue anulado y sus cuotas también.
     */
    CANCELADO,
    /**
     * El préstamo se terminó de pagar.
     */
    FINALIZADO
}
