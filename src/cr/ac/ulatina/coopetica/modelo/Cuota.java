/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package cr.ac.ulatina.coopetica.modelo;

import java.time.LocalDate;

/**
 *
 * @author Eduard Ulate Cuota mensual de un préstamo. No existe fuera de su
 * préstamo.
 */
public class Cuota {

    private final int numeroCuota;
    private final double monto;
    private final LocalDate fechaVencimiento;
    private boolean pagada;
    private boolean anulada;

    /**
     * Crea una cuota pendiente de pago.
     *
     * @param numeroCuota número de la cuota dentro del préstamo, desde 1
     * @param monto monto de la cuota, mayor que cero
     * @param fechaVencimiento fecha límite de pago
     * @throws IllegalArgumentException si algún dato es inválido
     */
    public Cuota(int numeroCuota, double monto, LocalDate fechaVencimiento) {
        this(numeroCuota, monto, fechaVencimiento, false, false);
    }

    /**
     * Restaura una cuota que ya existía, por ejemplo al cargarla desde un
     * archivo.
     *
     * @param numeroCuota número de la cuota dentro del préstamo, desde 1
     * @param monto monto de la cuota, mayor que cero
     * @param fechaVencimiento fecha límite de pago
     * @param pagada si la cuota ya estaba pagada
     * @param anulada si la cuota ya estaba anulada
     * @throws IllegalArgumentException si algún dato es inválido
     */
    public Cuota(int numeroCuota, double monto, LocalDate fechaVencimiento,
            boolean pagada, boolean anulada) {
        if (numeroCuota < 1) {
            throw new IllegalArgumentException("El número de cuota debe ser 1 o mayor.");
        }
        if (Double.isNaN(monto) || monto <= 0) {
            throw new IllegalArgumentException("El monto de la cuota debe ser mayor que cero.");
        }
        if (fechaVencimiento == null) {
            throw new IllegalArgumentException("La fecha de vencimiento es obligatoria.");
        }
        this.numeroCuota = numeroCuota;
        this.monto = monto;
        this.fechaVencimiento = fechaVencimiento;
        this.pagada = pagada;
        this.anulada = anulada;
    }

    /**
     * Obtiene el número de la cuota.
     *
     * @return número de la cuota
     */
    public int getNumeroCuota() {
        return numeroCuota;
    }

    /**
     * Obtiene el monto de la cuota.
     *
     * @return monto de la cuota
     */
    public double getMonto() {
        return monto;
    }

    /**
     * Obtiene la fecha de vencimiento.
     *
     * @return fecha límite de pago
     */
    public LocalDate getFechaVencimiento() {
        return fechaVencimiento;
    }

    /**
     * Indica si la cuota ya fue pagada.
     *
     * @return true si está pagada
     */
    public boolean isPagada() {
        return pagada;
    }

    /**
     * Indica si la cuota fue anulada junto con su préstamo.
     *
     * @return true si está anulada
     */
    public boolean isAnulada() {
        return anulada;
    }

    /**
     * Marca la cuota como pagada.
     *
     * @throws IllegalStateException si la cuota está anulada o ya estaba pagada
     */
    public void marcarPagada() {
        if (anulada) {
            throw new IllegalStateException("No se puede pagar una cuota anulada.");
        }
        if (pagada) {
            throw new IllegalStateException("La cuota ya estaba pagada.");
        }
        pagada = true;
    }

    /**
     * Anula la cuota. Lo hace su préstamo cuando se cancela.
     */
    public void anular() {
        anulada = true;
    }

    /**
     * Devuelve la información de la cuota.
     *
     * @return descripción de la cuota en texto
     */
    @Override
    public String toString() {
        return "Cuota{numeroCuota=" + numeroCuota + ", monto=" + monto
                + ", fechaVencimiento=" + fechaVencimiento
                + ", pagada=" + pagada + ", anulada=" + anulada + "}";
    }
}
