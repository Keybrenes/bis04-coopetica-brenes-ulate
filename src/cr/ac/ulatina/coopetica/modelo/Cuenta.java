/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package cr.ac.ulatina.coopetica.modelo;

import java.time.LocalDate;

/**
 *
 * @author Eduard Ulate
 * Cuenta de un asociado. Clase base abstracta de las cuentas de ahorro y corriente.
 */
public abstract class Cuenta {

    private final String numeroCuenta;
    private final LocalDate fechaApertura;
    private final Asociado titular;
    private double saldo;
    private boolean activa;

    /**
     * Crea una cuenta nueva con saldo cero.
     *
     * @param numeroCuenta número único de la cuenta
     * @param titular asociado dueño de la cuenta
     */
    public Cuenta(String numeroCuenta, Asociado titular) {
        if (numeroCuenta == null || numeroCuenta.trim().isEmpty()) {
            throw new IllegalArgumentException("El número de cuenta es obligatorio.");
        }
        if (titular == null) {
            throw new IllegalArgumentException("La cuenta debe tener un titular.");
        }
        this.numeroCuenta = numeroCuenta.trim();
        this.titular = titular;
        this.fechaApertura = LocalDate.now();
        this.saldo = 0;
        this.activa = true;
    }

    /**
     * Obtiene el número de la cuenta.
     *
     * @return número de la cuenta
     */
    public String getNumeroCuenta() {
        return numeroCuenta;
    }

    /**
     * Obtiene el saldo actual.
     *
     * @return saldo actual
     */
    public double getSaldo() {
        return saldo;
    }

    /**
     * Obtiene la fecha de apertura.
     *
     * @return fecha en que se abrió la cuenta
     */
    public LocalDate getFechaApertura() {
        return fechaApertura;
    }

    /**
     * Obtiene el titular de la cuenta.
     *
     * @return asociado titular
     */
    public Asociado getTitular() {
        return titular;
    }

    /**
     * Indica si la cuenta está activa.
     *
     * @return true si la cuenta está activa
     */
    public boolean isActiva() {
        return activa;
    }

    /**
     * Cambia el saldo. Solo lo usan las subclases para sus reglas propias.
     *
     * @param nuevoSaldo saldo nuevo
     */
    protected void setSaldo(double nuevoSaldo) {
        this.saldo = nuevoSaldo;
    }

    /**
     * Verifica que un monto sea válido para una operación.
     *
     * @param monto monto a validar
     * @throws IllegalArgumentException si el monto es cero, negativo o no es un
     * número
     */
    protected void validarMonto(double monto) {
        if (Double.isNaN(monto) || monto <= 0) {
            throw new IllegalArgumentException("El monto debe ser mayor que cero.");
        }
    }

    /**
     * Deposita un monto en la cuenta.
     *
     * @param monto monto a depositar, mayor que cero
     */
    public void depositar(double monto) {
        validarMonto(monto);
        saldo += monto;
    }

    /**
     * Retira un monto de la cuenta sin dejar el saldo negativo.
     *
     * @param monto monto a retirar, mayor que cero
     * @throws IllegalStateException si el saldo no alcanza
     */
    public void retirar(double monto) {
        validarMonto(monto);
        if (monto > saldo) {
            throw new IllegalStateException("Saldo insuficiente.");
        }
        saldo -= monto;
    }

    /**
     * Consulta el saldo de la cuenta.
     *
     * @return saldo actual de la cuenta
     */
    public double consultarSaldo() {
        return saldo;
    }

    /**
     * Devuelve la información de la cuenta.
     *
     * @return descripción de la cuenta en texto
     */
    @Override
    public String toString() {
        return "Cuenta{numeroCuenta='" + numeroCuenta + "', saldo=" + saldo
                + ", fechaApertura=" + fechaApertura + ", activa=" + activa
                + ", titular=" + titular.getCedula() + "}";
    }
}
