package cr.ac.ulatina.coopetica.estrategia;

/**
 * Política para calcular el interés total de un préstamo.
 * Cada implementación define su propia forma de calcularlo.
 *
 * @author Eduard Ulate
 */
public interface EstrategiaInteres {
    
/**
     * Calcula el interés total que genera un préstamo.
     *
     * @param monto monto del préstamo, mayor que cero
     * @param plazoMeses plazo en meses, 1 o más
     * @return interés total del préstamo, redondeado a dos decimales
     */
    double calcularInteres(double monto, int plazoMeses);
}