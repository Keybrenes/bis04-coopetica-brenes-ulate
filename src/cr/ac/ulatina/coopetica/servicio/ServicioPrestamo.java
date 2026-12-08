/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package cr.ac.ulatina.coopetica.servicio;

import cr.ac.ulatina.coopetica.estrategia.EstrategiaInteres;
import cr.ac.ulatina.coopetica.estrategia.InteresSimple;
import cr.ac.ulatina.coopetica.modelo.Asociado;
import cr.ac.ulatina.coopetica.modelo.EstadoPrestamo;
import cr.ac.ulatina.coopetica.modelo.Prestamo;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

/**
 *
 * @author Eduard Ulate Administra la solicitud y cancelación de préstamos.
 * Calcula el interés con la política de interés que tenga configurada.
 */
public class ServicioPrestamo {

    /**
     * Tasa anual de la política de interés que se usa mientras no se cambie.
     */
    public static final double TASA_DEFECTO = 0.18;

    private final List<Prestamo> prestamos;
    private EstrategiaInteres estrategiaInteres;
    private int contador;

    /**
     * Crea el servicio con interés simple por defecto y sin préstamos.
     */
    public ServicioPrestamo() {
        this.prestamos = new ArrayList<>();
        this.estrategiaInteres = new InteresSimple(TASA_DEFECTO);
        this.contador = 0;
    }

    /**
     * Cambia la política de cálculo de interés para los préstamos nuevos.
     *
     * @param estrategia nueva política de interés
     * @throws IllegalArgumentException si la estrategia es nula
     */
    public void setEstrategia(EstrategiaInteres estrategia) {
        if (estrategia == null) {
            throw new IllegalArgumentException("La estrategia de interés no puede ser nula.");
        }
        this.estrategiaInteres = estrategia;
    }

    /**
     * Obtiene la política de interés vigente.
     *
     * @return política de interés actual
     */
    public EstrategiaInteres getEstrategia() {
        return estrategiaInteres;
    }

    /**
     * Solicita un préstamo para un asociado y genera sus cuotas. Un asociado
     * solo puede tener un préstamo activo a la vez.
     *
     * @param asociado asociado que solicita el préstamo
     * @param monto monto solicitado, mayor que cero
     * @param plazo plazo en meses, 1 o más
     * @return el préstamo creado con sus cuotas
     * @throws IllegalArgumentException si el asociado es nulo o los datos son
     * inválidos
     * @throws IllegalStateException si el asociado ya tiene un préstamo activo
     */
    public Prestamo solicitarPrestamo(Asociado asociado, double monto, int plazo) {
        if (asociado == null) {
            throw new IllegalArgumentException("El asociado no puede ser nulo.");
        }
        if (tieneAlgunPrestamoActivo(asociado)) {
            throw new IllegalStateException("El asociado ya tiene un préstamo activo.");
        }
        Prestamo prestamo = new Prestamo(String.format("PRE-%04d", contador + 1), monto, plazo, asociado);
        generarCuotas(prestamo);
        prestamos.add(prestamo);
        asociado.agregarPrestamo(prestamo);
        contador++;
        return prestamo;
    }

    /**
     * Genera las cuotas de un préstamo sumando al monto el interés de la
     * política vigente.
     *
     * @param prestamo préstamo sin cuotas
     * @throws IllegalArgumentException si el préstamo es nulo
     * @throws IllegalStateException si el préstamo no está activo o ya tiene
     * cuotas
     */
    public void generarCuotas(Prestamo prestamo) {
        if (prestamo == null) {
            throw new IllegalArgumentException("El préstamo no puede ser nulo.");
        }
        double interes = estrategiaInteres.calcularInteres(prestamo.getMonto(), prestamo.getPlazoMeses());
        prestamo.generarCuotas(prestamo.getMonto() + interes);
    }

    /**
     * Cancela un préstamo y anula todas sus cuotas.
     *
     * @param prestamo préstamo a cancelar
     * @throws IllegalArgumentException si el préstamo es nulo
     * @throws IllegalStateException si el préstamo no está activo
     */
    public void cancelarPrestamo(Prestamo prestamo) {
        if (prestamo == null) {
            throw new IllegalArgumentException("El préstamo no puede ser nulo.");
        }
        prestamo.cancelar();
    }

    /**
     * Busca el préstamo activo de un asociado.
     *
     * @param asociado asociado a consultar
     * @return su préstamo activo o null si no tiene
     */
    public Prestamo buscarPrestamoActivo(Asociado asociado) {
        Iterator<Prestamo> iterador = prestamos.iterator();
        while (iterador.hasNext()) {
            Prestamo prestamo = iterador.next();
            if (prestamo.getAsociado().equals(asociado)
                    && prestamo.getEstado() == EstadoPrestamo.ACTIVO) {
                return prestamo;
            }
        }
        return null;
    }

    /**
     * Busca un préstamo por su número.
     *
     * @param numeroPrestamo número del préstamo
     * @return el préstamo o null si no existe
     */
    public Prestamo buscarPorNumero(String numeroPrestamo) {
        if (numeroPrestamo == null) {
            return null;
        }
        for (Prestamo prestamo : prestamos) {
            if (prestamo.getNumeroPrestamo().equals(numeroPrestamo.trim())) {
                return prestamo;
            }
        }
        return null;
    }

    /**
     * Obtiene los préstamos de un asociado, de cualquier estado.
     *
     * @param asociado asociado a consultar
     * @return lista con sus préstamos
     */
    public List<Prestamo> listarPrestamosDeAsociado(Asociado asociado) {
        List<Prestamo> resultado = new ArrayList<>();
        for (Prestamo prestamo : prestamos) {
            if (prestamo.getAsociado().equals(asociado)) {
                resultado.add(prestamo);
            }
        }
        return resultado;
    }

    /**
     * Obtiene todos los préstamos registrados.
     *
     * @return copia de la lista de préstamos
     */
    public List<Prestamo> listarPrestamos() {
        return new ArrayList<>(prestamos);
    }

    /**
     * Reemplaza los préstamos del servicio por los cargados desde un archivo y
     * recupera el consecutivo para que los préstamos nuevos no repitan números.
     * Después de cargar, la regla del préstamo único sigue aplicando a los
     * activos.
     *
     * @param prestamosCargados préstamos ya restaurados, con sus cuotas
     * @throws IllegalArgumentException si la lista es nula
     */
    public void cargarPrestamos(List<Prestamo> prestamosCargados) {
    if (prestamosCargados == null) {
        throw new IllegalArgumentException(
                "La lista de préstamos no puede ser nula.");
    }

    prestamos.clear();
    contador = 0;

    for (Prestamo prestamo : prestamosCargados) {
        if (prestamo == null) {
            throw new IllegalArgumentException(
                    "La lista contiene un préstamo nulo.");
        }

        prestamos.add(prestamo);
        prestamo.getAsociado().agregarPrestamo(prestamo);

        contador = Math.max(
                contador,
                Numeracion.extraerNumero(prestamo.getNumeroPrestamo())
        );
    }
}

    private boolean tieneAlgunPrestamoActivo(Asociado asociado) {
        return buscarPrestamoActivo(asociado) != null;
    }
}
