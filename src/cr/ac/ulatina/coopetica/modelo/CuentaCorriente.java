/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package cr.ac.ulatina.coopetica.modelo;

import java.time.LocalDate;

/**
 *
 * @author Eduard Ulate Cuenta corriente que permite sobregiro hasta un límite.
 */
public class CuentaCorriente extends Cuenta implements OperacionFinanciera {

    private final double limiteSobregiro;

    /**
     * Crea una cuenta corriente nueva.
     *
     * @param numeroCuenta número único de la cuenta
     * @param titular asociado dueño de la cuenta
     * @param limiteSobregiro monto máximo que se puede sobregirar, no negativo
     */
    public CuentaCorriente(String numeroCuenta, Asociado titular, double limiteSobregiro) {
        this(numeroCuenta, titular, 0, LocalDate.now(), true, limiteSobregiro);
    }

    /**
     * Restaura una cuenta corriente que ya existía, por ejemplo desde un
     * archivo.
     *
     * @param numeroCuenta número único de la cuenta
     * @param titular asociado dueño de la cuenta
     * @param saldo saldo guardado, que puede estar sobregirado hasta el límite
     * @param fechaApertura fecha en que se abrió la cuenta
     * @param activa si la cuenta estaba activa
     * @param limiteSobregiro monto máximo que se puede sobregirar, no negativo
     * @throws IllegalArgumentException si algún dato es inválido
     */
    public CuentaCorriente(String numeroCuenta, Asociado titular, double saldo,
            LocalDate fechaApertura, boolean activa, double limiteSobregiro) {
        super(numeroCuenta, titular, saldo, fechaApertura, activa);
        if (Double.isNaN(limiteSobregiro) || limiteSobregiro < 0) {
            throw new IllegalArgumentException("El límite de sobregiro no puede ser negativo.");
        }
        if (saldo < -limiteSobregiro) {
            throw new IllegalArgumentException("El saldo supera el límite de sobregiro.");
        }
        this.limiteSobregiro = limiteSobregiro;
    }

    /**
     * Obtiene el límite de sobregiro.
     *
     * @return límite de sobregiro permitido
     */
    public double getLimiteSobregiro() {
        return limiteSobregiro;
    }

    /**
     * Retira un monto permitiendo que el saldo quede negativo hasta el límite.
     *
     * @param monto monto a retirar, mayor que cero
     * @throws IllegalStateException si se supera el límite de sobregiro
     */
    @Override
    public void retirar(double monto) {
        validarMonto(monto);
        if (monto > getSaldo() + limiteSobregiro) {
            throw new IllegalStateException("Se supera el límite de sobregiro.");
        }
        setSaldo(getSaldo() - monto);
    }

    /**
     * Devuelve la información de la cuenta corriente.
     *
     * @return descripción de la cuenta en texto
     */
    @Override
    public String toString() {
        return "CuentaCorriente{" + super.toString() + ", limiteSobregiro=" + limiteSobregiro + "}";
    }
}
