/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package cr.ac.ulatina.coopetica.servicio;

import cr.ac.ulatina.coopetica.modelo.Cuota;
import cr.ac.ulatina.coopetica.modelo.Prestamo;
import java.util.ArrayList;
import java.util.Iterator;

/**
 *
 * @author Eduard Ulate Consulta las cuotas de un préstamo y registra su pago.
 */
public class ServicioCuota {

    /**
     * Obtiene todas las cuotas de un préstamo.
     *
     * @param prestamo préstamo a consultar
     * @return copia de la lista de cuotas del préstamo
     * @throws IllegalArgumentException si el préstamo es nulo
     */
    public ArrayList<Cuota> listarCuotas(Prestamo prestamo) {
        validarPrestamo(prestamo);
        return prestamo.getCuotas();
    }

    /**
     * Obtiene las cuotas de un préstamo que todavía están por pagar. No incluye
     * las pagadas ni las anuladas.
     *
     * @param prestamo préstamo a consultar
     * @return lista con las cuotas pendientes
     * @throws IllegalArgumentException si el préstamo es nulo
     */
    public ArrayList<Cuota> listarCuotasPendientes(Prestamo prestamo) {
        validarPrestamo(prestamo);
        ArrayList<Cuota> pendientes = new ArrayList<>();
        for (Cuota cuota : prestamo.getCuotas()) {
            if (!cuota.isPagada() && !cuota.isAnulada()) {
                pendientes.add(cuota);
            }
        }
        return pendientes;
    }

    /**
     * Marca una cuota como pagada.
     *
     * @param cuota cuota a pagar
     * @throws IllegalArgumentException si la cuota es nula
     * @throws IllegalStateException si la cuota está anulada o ya estaba pagada
     */
    public void marcarCuotaPagada(Cuota cuota) {
        if (cuota == null) {
            throw new IllegalArgumentException("La cuota no puede ser nula.");
        }
        cuota.marcarPagada();
    }

    /**
     * Paga la cuota de un préstamo a partir de su número y, si era la última
     * pendiente, el préstamo pasa a finalizado.
     *
     * @param prestamo préstamo al que pertenece la cuota
     * @param numeroCuota número de la cuota a pagar
     * @throws IllegalArgumentException si el préstamo es nulo o no tiene esa
     * cuota
     * @throws IllegalStateException si la cuota está anulada o ya estaba pagada
     */
    public void pagarCuota(Prestamo prestamo, int numeroCuota) {
        validarPrestamo(prestamo);
        Cuota cuota = buscarCuota(prestamo, numeroCuota);
        if (cuota == null) {
            throw new IllegalArgumentException("El préstamo no tiene la cuota " + numeroCuota + ".");
        }
        marcarCuotaPagada(cuota);
        prestamo.verificarFinalizacion();
    }

    private Cuota buscarCuota(Prestamo prestamo, int numeroCuota) {
        Iterator<Cuota> iterador = prestamo.getCuotas().iterator();
        while (iterador.hasNext()) {
            Cuota cuota = iterador.next();
            if (cuota.getNumeroCuota() == numeroCuota) {
                return cuota;
            }
        }
        return null;
    }

    private void validarPrestamo(Prestamo prestamo) {
        if (prestamo == null) {
            throw new IllegalArgumentException("El préstamo no puede ser nulo.");
        }
    }
}
