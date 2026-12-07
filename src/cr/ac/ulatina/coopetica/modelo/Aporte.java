/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package cr.ac.ulatina.coopetica.modelo;

import java.time.LocalDate;

/**
 *
 * @author Eduard Ulate Movimiento de aportes de un asociado: un depósito o un
 * retiro. El monto siempre es positivo; el tipo indica si suma o resta al
 * saldo.
 */
public class Aporte {

    private final String numero;
    private final double monto;
    private final LocalDate fecha;
    private final TipoAporte tipo;
    private final Asociado asociado;

    /**
     * Crea un movimiento de aportes con la fecha de hoy.
     *
     * @param numero identificador único del movimiento
     * @param monto monto del movimiento, mayor que cero
     * @param tipo depósito o retiro
     * @param asociado asociado que realiza el movimiento
     * @throws IllegalArgumentException si algún dato es inválido
     */
    public Aporte(String numero, double monto, TipoAporte tipo, Asociado asociado) {
        this(numero, monto, tipo, asociado, LocalDate.now());
    }

    /**
     * Restaura un movimiento que ya existía, por ejemplo al cargarlo desde un
     * archivo.
     *
     * @param numero identificador único del movimiento
     * @param monto monto del movimiento, mayor que cero
     * @param tipo depósito o retiro
     * @param asociado asociado que realizó el movimiento
     * @param fecha fecha en que se registró
     * @throws IllegalArgumentException si algún dato es inválido
     */
    public Aporte(String numero, double monto, TipoAporte tipo, Asociado asociado, LocalDate fecha) {
        if (numero == null || numero.trim().isEmpty()) {
            throw new IllegalArgumentException("El número de aporte es obligatorio.");
        }
        if (Double.isNaN(monto) || monto <= 0) {
            throw new IllegalArgumentException("El monto debe ser mayor que cero.");
        }
        if (tipo == null) {
            throw new IllegalArgumentException("El tipo de aporte es obligatorio.");
        }
        if (asociado == null) {
            throw new IllegalArgumentException("El aporte debe pertenecer a un asociado.");
        }
        if (fecha == null) {
            throw new IllegalArgumentException("La fecha del aporte es obligatoria.");
        }
        this.numero = numero.trim();
        this.monto = monto;
        this.fecha = fecha;
        this.tipo = tipo;
        this.asociado = asociado;
    }

    /**
     * Obtiene el número del movimiento.
     *
     * @return número del aporte
     */
    public String getNumero() {
        return numero;
    }

    /**
     * Obtiene el monto del movimiento.
     *
     * @return monto, siempre positivo
     */
    public double getMonto() {
        return monto;
    }

    /**
     * Obtiene la fecha del movimiento.
     *
     * @return fecha en que se registró
     */
    public LocalDate getFecha() {
        return fecha;
    }

    /**
     * Obtiene el tipo de movimiento.
     *
     * @return depósito o retiro
     */
    public TipoAporte getTipo() {
        return tipo;
    }

    /**
     * Obtiene el asociado dueño del movimiento.
     *
     * @return asociado
     */
    public Asociado getAsociado() {
        return asociado;
    }

    /**
     * Devuelve la información del movimiento.
     *
     * @return descripción del aporte en texto
     */
    @Override
    public String toString() {
        return "Aporte{numero='" + numero + "', monto=" + monto + ", fecha=" + fecha
                + ", tipo=" + tipo + ", asociado=" + asociado.getCedula() + "}";
    }
}
