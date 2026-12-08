/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package cr.ac.ulatina.coopetica.servicio;

import cr.ac.ulatina.coopetica.modelo.Asociado;
import cr.ac.ulatina.coopetica.modelo.Cuenta;
import cr.ac.ulatina.coopetica.modelo.CuentaAhorro;
import cr.ac.ulatina.coopetica.modelo.CuentaCorriente;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

/**
 *
 * @author Eduard Ulate Administra la apertura de cuentas y sus operaciones de
 * depósito y retiro.
 */
public class ServicioCuenta {

    /**
     * Tasa de interés anual que se asigna a las cuentas de ahorro nuevas.
     */
    public static final double TASA_AHORRO_DEFECTO = 0.03;

    /**
     * Límite de sobregiro que se asigna a las cuentas corrientes nuevas.
     */
    public static final double LIMITE_SOBREGIRO_DEFECTO = 100000;

    private final List<Cuenta> cuentas;
    private int contador;

    /**
     * Crea el servicio con la lista de cuentas vacía.
     */
    public ServicioCuenta() {
        this.cuentas = new ArrayList<>();
        this.contador = 0;
    }

    /**
     * Abre una cuenta de ahorro para un asociado.
     *
     * @param asociado titular de la cuenta
     * @return la cuenta de ahorro creada
     * @throws IllegalArgumentException si el asociado es nulo
     */
    public CuentaAhorro abrirCuentaAhorro(Asociado asociado) {
        validarAsociado(asociado);
        CuentaAhorro cuenta = new CuentaAhorro(generarNumero(), asociado, TASA_AHORRO_DEFECTO);
        cuentas.add(cuenta);
        asociado.agregarCuenta(cuenta);
        return cuenta;
    }

    /**
     * Abre una cuenta corriente para un asociado.
     *
     * @param asociado titular de la cuenta
     * @return la cuenta corriente creada
     * @throws IllegalArgumentException si el asociado es nulo
     */
    public CuentaCorriente abrirCuentaCorriente(Asociado asociado) {
        validarAsociado(asociado);
        CuentaCorriente cuenta = new CuentaCorriente(generarNumero(), asociado, LIMITE_SOBREGIRO_DEFECTO);
        cuentas.add(cuenta);
        asociado.agregarCuenta(cuenta);
        return cuenta;
    }

    /**
     * Deposita un monto en una cuenta.
     *
     * @param cuenta cuenta destino
     * @param monto monto a depositar, mayor que cero
     */
    public void realizarDeposito(Cuenta cuenta, double monto) {
        validarCuenta(cuenta);
        cuenta.depositar(monto);
    }

    /**
     * Retira un monto de una cuenta aplicando las reglas de su tipo.
     *
     * @param cuenta cuenta origen
     * @param monto monto a retirar, mayor que cero
     */
    public void realizarRetiro(Cuenta cuenta, double monto) {
        validarCuenta(cuenta);
        cuenta.retirar(monto);
    }

    /**
     * Busca una cuenta por su número.
     *
     * @param numeroCuenta número de la cuenta
     * @return la cuenta encontrada o null si no existe
     */
    public Cuenta buscarPorNumero(String numeroCuenta) {
        if (numeroCuenta == null) {
            return null;
        }
        Iterator<Cuenta> iterador = cuentas.iterator();
        while (iterador.hasNext()) {
            Cuenta cuenta = iterador.next();
            if (cuenta.getNumeroCuenta().equals(numeroCuenta.trim())) {
                return cuenta;
            }
        }
        return null;
    }

    /**
     * Obtiene las cuentas de un asociado.
     *
     * @param asociado titular de las cuentas
     * @return lista con las cuentas del asociado
     */
    public List<Cuenta> listarCuentasDeAsociado(Asociado asociado) {
        List<Cuenta> resultado = new ArrayList<>();
        for (Cuenta cuenta : cuentas) {
            if (cuenta.getTitular().equals(asociado)) {
                resultado.add(cuenta);
            }
        }
        return resultado;
    }

    /**
     * Obtiene todas las cuentas registradas.
     *
     * @return copia de la lista de cuentas
     */
    public List<Cuenta> listarCuentas() {
        return new ArrayList<>(cuentas);
    }

    /**
     * Reemplaza las cuentas del servicio por las cargadas desde un archivo y
     * recupera el consecutivo para que las cuentas nuevas no repitan números.
     *
     * @param cuentasCargadas cuentas ya restauradas
     * @throws IllegalArgumentException si la lista es nula
     */
    public void cargarCuentas(List<Cuenta> cuentasCargadas) {
    if (cuentasCargadas == null) {
        throw new IllegalArgumentException(
                "La lista de cuentas no puede ser nula.");
    }

    cuentas.clear();
    contador = 0;

    for (Cuenta cuenta : cuentasCargadas) {
        if (cuenta == null) {
            throw new IllegalArgumentException(
                    "La lista contiene una cuenta nula.");
        }

        cuentas.add(cuenta);
        cuenta.getTitular().agregarCuenta(cuenta);

        contador = Math.max(
                contador,
                Numeracion.extraerNumero(cuenta.getNumeroCuenta())
        );
    }
}

    private String generarNumero() {
        contador++;
        return String.format("CTA-%04d", contador);
    }

    private void validarAsociado(Asociado asociado) {
        if (asociado == null) {
            throw new IllegalArgumentException("El asociado no puede ser nulo.");
        }
    }

    private void validarCuenta(Cuenta cuenta) {
        if (cuenta == null) {
            throw new IllegalArgumentException("La cuenta no puede ser nula.");
        }
    }
}
