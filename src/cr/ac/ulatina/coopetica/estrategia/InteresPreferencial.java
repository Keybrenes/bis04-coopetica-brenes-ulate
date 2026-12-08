/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package cr.ac.ulatina.coopetica.estrategia;

/**
 *
 * @author Eduard Ulate Interés preferencial: la tasa anual se aplica sobre el
 * saldo pendiente, que baja cada mes al pagarse una parte del capital
 */
public class InteresPreferencial implements EstrategiaInteres {

    private final double tasa;

    /**
     * Crea la política con una tasa anual.
     *
     * @param tasa tasa de interés anual como decimal (0.12 es 12 %), no
     * negativa
     * @throws IllegalArgumentException si la tasa es negativa
     */
    public InteresPreferencial(double tasa) {
        if (Double.isNaN(tasa) || tasa < 0) {
            throw new IllegalArgumentException("La tasa no puede ser negativa.");
        }
        this.tasa = tasa;
    }

    /**
     * Obtiene la tasa anual.
     *
     * @return tasa anual como decimal
     */
    public double getTasa() {
        return tasa;
    }

    /**
     * Calcula el interés sobre saldos con pagos iguales de capital: el saldo
     * promedio es monto por (plazo + 1) entre (2 por plazo).
     *
     * @param monto monto del préstamo, mayor que cero
     * @param plazoMeses plazo en meses, 1 o más
     * @return interés total, redondeado a dos decimales
     */
    @Override
    public double calcularInteres(double monto, int plazoMeses) {
        if (Double.isNaN(monto) || monto <= 0) {
            throw new IllegalArgumentException("El monto debe ser mayor que cero.");
        }
        if (plazoMeses < 1) {
            throw new IllegalArgumentException("El plazo debe ser de al menos un mes.");
        }
        double interes = monto * tasa / 12 * (plazoMeses + 1) / 2.0;
        return Math.round(interes * 100.0) / 100.0;
    }

    /**
     * Devuelve la información de la política.
     *
     * @return descripción en texto
     */
    @Override
    public String toString() {
        return "InteresPreferencial{tasa=" + tasa + "}";
    }
}
