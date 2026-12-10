package cr.ac.ulatina.coopetica.modelo;

import java.time.LocalDate;
import java.util.ArrayList;

/**
 * Préstamo de un asociado. Es dueño de sus cuotas: si se
 * cancela, sus cuotas se anulan.
 *
 * @author Eduard Ulate
 */
public class Prestamo {

    /** Plazo máximo permitido para un préstamo, en meses (30 años). */
    public static final int PLAZO_MAXIMO = 360;

    private final String numeroPrestamo;
    private final double monto;
    private final int plazoMeses;
    private final LocalDate fechaSolicitud;
    private final Asociado asociado;
    private final ArrayList<Cuota> cuotas;
    private EstadoPrestamo estado;

    /**
     * Crea un préstamo activo, todavía sin cuotas.
     *
     * @param numeroPrestamo identificador único del préstamo
     * @param monto monto solicitado, mayor que cero
     * @param plazoMeses cantidad de meses, de 1 a PLAZO_MAXIMO
     * @param asociado asociado que solicita el préstamo
     * @throws IllegalArgumentException si algún dato es inválido
     */
    public Prestamo(String numeroPrestamo, double monto, int plazoMeses, Asociado asociado) {
        this(numeroPrestamo, monto, plazoMeses, asociado, LocalDate.now(),
                EstadoPrestamo.ACTIVO, new ArrayList<>());
    }

    /**
     * Restaura un préstamo que ya existía, por ejemplo al cargarlo desde un
     * archivo. Las cuotas recibidas se copian a la lista propia del préstamo.
     *
     * @param numeroPrestamo identificador único del préstamo
     * @param monto monto solicitado, mayor que cero
     * @param plazoMeses cantidad de meses, de 1 a PLAZO_MAXIMO
     * @param asociado asociado dueño del préstamo
     * @param fechaSolicitud fecha en que se solicitó
     * @param estado estado guardado del préstamo
     * @param cuotas cuotas guardadas; deben ser ninguna o exactamente una por
     * mes del plazo
     * @throws IllegalArgumentException si algún dato es inválido
     */
    public Prestamo(String numeroPrestamo, double monto, int plazoMeses, Asociado asociado,
            LocalDate fechaSolicitud, EstadoPrestamo estado, ArrayList<Cuota> cuotas) {
        if (numeroPrestamo == null || numeroPrestamo.trim().isEmpty()) {
            throw new IllegalArgumentException("El número de préstamo es obligatorio.");
        }
        if (Double.isNaN(monto) || monto <= 0) {
            throw new IllegalArgumentException("El monto del préstamo debe ser mayor que cero.");
        }
        if (plazoMeses < 1) {
            throw new IllegalArgumentException("El plazo debe ser de al menos un mes.");
        }
        if (plazoMeses > PLAZO_MAXIMO) {
            throw new IllegalArgumentException(
                    "El plazo no puede ser mayor que " + PLAZO_MAXIMO + " meses.");
        }
        if (asociado == null) {
            throw new IllegalArgumentException("El préstamo debe pertenecer a un asociado.");
        }
        if (fechaSolicitud == null) {
            throw new IllegalArgumentException("La fecha de solicitud es obligatoria.");
        }
        if (estado == null) {
            throw new IllegalArgumentException("El estado del préstamo es obligatorio.");
        }
        if (cuotas == null) {
            throw new IllegalArgumentException("La lista de cuotas es obligatoria.");
        }
        if (!cuotas.isEmpty() && cuotas.size() != plazoMeses) {
            throw new IllegalArgumentException("El préstamo debe tener una cuota por cada mes del plazo.");
        }
        this.numeroPrestamo = numeroPrestamo.trim();
        this.monto = monto;
        this.plazoMeses = plazoMeses;
        this.fechaSolicitud = fechaSolicitud;
        this.asociado = asociado;
        this.estado = estado;
        this.cuotas = new ArrayList<>(cuotas);
    }

    /**
     * Obtiene el número del préstamo.
     *
     * @return número del préstamo
     */
    public String getNumeroPrestamo() {
        return numeroPrestamo;
    }

    /**
     * Obtiene el monto solicitado.
     *
     * @return monto del préstamo
     */
    public double getMonto() {
        return monto;
    }

    /**
     * Obtiene el plazo del préstamo.
     *
     * @return plazo en meses
     */
    public int getPlazoMeses() {
        return plazoMeses;
    }

    /**
     * Obtiene la fecha en que se solicitó.
     *
     * @return fecha de solicitud
     */
    public LocalDate getFechaSolicitud() {
        return fechaSolicitud;
    }

    /**
     * Obtiene el asociado que solicitó el préstamo.
     *
     * @return asociado
     */
    public Asociado getAsociado() {
        return asociado;
    }

    /**
     * Obtiene el estado actual del préstamo.
     *
     * @return activo, cancelado o finalizado
     */
    public EstadoPrestamo getEstado() {
        return estado;
    }

    /**
     * Obtiene una copia de la lista de cuotas.
     *
     * @return copia de las cuotas del préstamo
     */
    public ArrayList<Cuota> getCuotas() {
        return new ArrayList<>(cuotas);
    }

    /**
     * Genera una cuota por cada mes del plazo. La primera vence un mes después
     * de la solicitud. La última cuota absorbe la diferencia por redondeo para
     * que la suma sea exactamente el monto total.
     *
     * @param montoTotal monto total a pagar, incluyendo el interés
     * @throws IllegalArgumentException si el monto total no es mayor que cero
     * @throws IllegalStateException si el préstamo no está activo o ya tiene
     * cuotas
     */
    public void generarCuotas(double montoTotal) {
        if (estado != EstadoPrestamo.ACTIVO) {
            throw new IllegalStateException("Solo un préstamo activo puede generar cuotas.");
        }
        if (!cuotas.isEmpty()) {
            throw new IllegalStateException("El préstamo ya tiene cuotas generadas.");
        }
        if (Double.isNaN(montoTotal) || montoTotal <= 0) {
            throw new IllegalArgumentException("El monto total debe ser mayor que cero.");
        }
        double montoCuota = Math.round(montoTotal / plazoMeses * 100.0) / 100.0;
        double acumulado = 0;
        for (int numero = 1; numero <= plazoMeses; numero++) {
            double montoActual = montoCuota;
            if (numero == plazoMeses) {
                montoActual = Math.round((montoTotal - acumulado) * 100.0) / 100.0;
            }
            cuotas.add(new Cuota(numero, montoActual, fechaSolicitud.plusMonths(numero)));
            acumulado += montoActual;
        }
    }

    /**
     * Cancela el préstamo y anula todas sus cuotas.
     *
     * @throws IllegalStateException si el préstamo no está activo
     */
    public void cancelar() {
        if (estado != EstadoPrestamo.ACTIVO) {
            throw new IllegalStateException("Solo un préstamo activo puede cancelarse.");
        }
        for (Cuota cuota : cuotas) {
            cuota.anular();
        }
        estado = EstadoPrestamo.CANCELADO;
    }

    /**
     * Pasa el préstamo a finalizado si tiene cuotas y todas están pagadas. No
     * hace nada en cualquier otro caso.
     */
    public void verificarFinalizacion() {
        if (estado != EstadoPrestamo.ACTIVO || cuotas.isEmpty()) {
            return;
        }
        for (Cuota cuota : cuotas) {
            if (!cuota.isPagada()) {
                return;
            }
        }
        estado = EstadoPrestamo.FINALIZADO;
    }

    /**
     * Devuelve la información del préstamo.
     *
     * @return descripción del préstamo en texto
     */
    @Override
    public String toString() {
        return "Prestamo{numeroPrestamo='" + numeroPrestamo + "', monto=" + monto
                + ", plazoMeses=" + plazoMeses + ", fechaSolicitud=" + fechaSolicitud
                + ", estado=" + estado + ", asociado=" + asociado.getCedula()
                + ", cuotas=" + cuotas.size() + "}";
    }
}
