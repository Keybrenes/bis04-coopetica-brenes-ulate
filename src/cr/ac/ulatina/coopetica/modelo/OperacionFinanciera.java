/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Interface.java to edit this template
 */
package cr.ac.ulatina.coopetica.modelo;

/**
 *
 * @author Eduard Ulate
 * Operaciones financieras básicas que puede realizar un producto de la cooperativa.
 */
public interface OperacionFinanciera {

    /**
     * Deposita un monto en el producto.
     *
     * @param monto monto a depositar, debe ser mayor que cero
     */
    void depositar(double monto);

    /**
     * Retira un monto del producto.
     *
     * @param monto monto a retirar, debe ser mayor que cero
     */
    void retirar(double monto);

    /**
     * Consulta el saldo actual.
     *
     * @return saldo actual
     */
    double consultarSaldo();
}
