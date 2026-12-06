/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package cr.ac.ulatina.coopetica.modelo;

/**
 *
 * @author Eduard Ulate
 * Cuenta de ahorro que genera interes sobre su saldo.
 */
public class CuentaAhorro extends Cuenta implements OperacionFinanciera {

    private final double tasaInteres;

    /**
     * Crea una cuenta de ahorro.
     *
     * @param numeroCuenta número único de la cuenta
     * @param titular asociado dueño de la cuenta
     * @param tasaInteres tasa de interés anual como decimal (0.03 es 3 %), no negativa
     */
    public CuentaAhorro(String numeroCuenta, Asociado titular, double tasaInteres) {
        super(numeroCuenta, titular);
        if (Double.isNaN(tasaInteres) || tasaInteres < 0) {
            throw new IllegalArgumentException("La tasa de interés no puede ser negativa.");
        }
        this.tasaInteres = tasaInteres;
    }

    /**
     * Obtiene la tasa de interés anual.
     *
     * @return tasa de interés anual
     */
    public double getTasaInteres() {
        return tasaInteres;
    }

    /**
     * Calcula el interes de un mes sobre el saldo actual.
     *
     * @return interés mensual
     */
    public double calcularInteres() {
        return getSaldo() * tasaInteres / 12;
    }

    /**
     * Devuelve la información de la cuenta de ahorro.
     *
     * @return descripción de la cuenta en texto
     */
    @Override
    public String toString() {
        return "CuentaAhorro{" + super.toString() + ", tasaInteres=" + tasaInteres + "}";
    }
}