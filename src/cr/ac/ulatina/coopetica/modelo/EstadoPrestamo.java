/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Enum.java to edit this template
 */
package cr.ac.ulatina.coopetica.modelo;

/**
 *
 * @author Eduard Ulate Estado en que se encuentra un préstamo.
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
