/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package cr.ac.ulatina.coopetica.servicio;

import cr.ac.ulatina.coopetica.modelo.Aporte;
import cr.ac.ulatina.coopetica.modelo.Asociado;
import cr.ac.ulatina.coopetica.modelo.TipoAporte;
import java.util.ArrayList;
import java.util.List;

/**
 *
 * @author Eduard Ulate Administra los depósitos y retiros de aportes de los
 * asociados.
 */
public class ServicioAporte {

    private final List<Aporte> aportes;
    private int contador;

    /**
     * Crea el servicio con la lista de aportes vacía.
     */
    public ServicioAporte() {
        this.aportes = new ArrayList<>();
        this.contador = 0;
    }

    /**
     * Registra un depósito de aportes.
     *
     * @param asociado asociado que deposita
     * @param monto monto a depositar, mayor que cero
     * @return el aporte registrado
     * @throws IllegalArgumentException si el asociado es nulo o el monto no es
     * válido
     */
    public Aporte registrarDeposito(Asociado asociado, double monto) {
        validarAsociado(asociado);
        Aporte aporte = new Aporte(siguienteNumero(), monto, TipoAporte.DEPOSITO, asociado);
        guardar(aporte);
        return aporte;
    }

    /**
     * Registra un retiro de aportes sin dejar el saldo en negativo.
     *
     * @param asociado asociado que retira
     * @param monto monto a retirar, mayor que cero
     * @return el aporte registrado
     * @throws IllegalArgumentException si el asociado es nulo o el monto no es
     * válido
     * @throws IllegalStateException si el saldo de aportes no alcanza
     */
    public Aporte registrarRetiro(Asociado asociado, double monto) {
        validarAsociado(asociado);
        if (monto > consultarSaldoAportes(asociado)) {
            throw new IllegalStateException("El saldo de aportes es insuficiente.");
        }
        Aporte aporte = new Aporte(siguienteNumero(), monto, TipoAporte.RETIRO, asociado);
        guardar(aporte);
        return aporte;
    }

    /**
     * Calcula el saldo de aportes de un asociado: depósitos menos retiros.
     *
     * @param asociado asociado a consultar
     * @return saldo de aportes
     */
    public double consultarSaldoAportes(Asociado asociado) {
        double saldo = 0;
        for (Aporte aporte : aportes) {
            if (aporte.getAsociado().equals(asociado)) {
                if (aporte.getTipo() == TipoAporte.DEPOSITO) {
                    saldo += aporte.getMonto();
                } else {
                    saldo -= aporte.getMonto();
                }
            }
        }
        return saldo;
    }

    /**
     * Obtiene los movimientos de aportes de un asociado.
     *
     * @param asociado asociado a consultar
     * @return lista con sus movimientos
     */
    public List<Aporte> listarAportesDeAsociado(Asociado asociado) {
        List<Aporte> resultado = new ArrayList<>();
        for (Aporte aporte : aportes) {
            if (aporte.getAsociado().equals(asociado)) {
                resultado.add(aporte);
            }
        }
        return resultado;
    }

    /**
     * Obtiene todos los movimientos registrados.
     *
     * @return copia de la lista de aportes
     */
    public List<Aporte> listarAportes() {
        return new ArrayList<>(aportes);
    }

    /**
     * Reemplaza los aportes del servicio por los cargados desde un archivo y
     * recupera el consecutivo para que los aportes nuevos no repitan números.
     *
     * @param aportesCargados aportes ya restaurados
     * @throws IllegalArgumentException si la lista es nula
     */
    public void cargarAportes(List<Aporte> aportesCargados) {
    if (aportesCargados == null) {
        throw new IllegalArgumentException(
                "La lista de aportes no puede ser nula.");
    }

    aportes.clear();
    contador = 0;

    for (Aporte aporte : aportesCargados) {
        if (aporte == null) {
            throw new IllegalArgumentException(
                    "La lista contiene un aporte nulo.");
        }

        aportes.add(aporte);
        aporte.getAsociado().agregarAporte(aporte);

        contador = Math.max(
                contador,
                Numeracion.extraerNumero(aporte.getNumero())
        );
    }
}

    private String siguienteNumero() {
        return String.format("APO-%04d", contador + 1);
    }

    private void guardar(Aporte aporte) {
        aportes.add(aporte);
        aporte.getAsociado().agregarAporte(aporte);
        contador++;
    }

    private void validarAsociado(Asociado asociado) {
        if (asociado == null) {
            throw new IllegalArgumentException("El asociado no puede ser nulo.");
        }
    }
}
