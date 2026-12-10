package cr.ac.ulatina.coopetica.modelo;

/**
 * Operaciones financieras básicas que puede realizar un producto de la cooperativa.
 *
 * @author Eduard Ulate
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
