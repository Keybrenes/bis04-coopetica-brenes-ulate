/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package cr.ac.ulatina.coopetica.modelo;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * Representa a una persona asociada a CoopeTica R.L.
 *
 * Cada asociado pertenece a una única sucursal y puede tener
 * diferentes movimientos de aportes, cuentas y préstamos.
 *
 * @author
 */
public class Asociado {

    private final String numeroAsociado;
    private final String cedula;
    private String nombre;
    private String apellidos;
    private String telefono;
    private String correo;
    private Sucursal sucursal;

    private final List<Aporte> aportes;
    private final List<Cuenta> cuentas;
    private final List<Prestamo> prestamos;

    /**
     * Crea un asociado.
     *
     * @param numeroAsociado número identificador del asociado
     * @param cedula cédula del asociado
     * @param nombre nombre del asociado
     * @param apellidos apellidos del asociado
     * @param telefono teléfono del asociado
     * @param correo correo electrónico del asociado
     * @param sucursal sucursal a la que pertenece
     */
    public Asociado(String numeroAsociado, String cedula,
            String nombre, String apellidos, String telefono,
            String correo, Sucursal sucursal) {

        if (numeroAsociado == null || numeroAsociado.trim().isEmpty()) {
            throw new IllegalArgumentException(
                    "El número de asociado es obligatorio.");
        }

        if (cedula == null || cedula.trim().isEmpty()) {
            throw new IllegalArgumentException(
                    "La cédula es obligatoria.");
        }

        if (nombre == null || nombre.trim().isEmpty()) {
            throw new IllegalArgumentException(
                    "El nombre es obligatorio.");
        }

        if (apellidos == null || apellidos.trim().isEmpty()) {
            throw new IllegalArgumentException(
                    "Los apellidos son obligatorios.");
        }

        if (sucursal == null) {
            throw new IllegalArgumentException(
                    "El asociado debe pertenecer a una sucursal.");
        }

        this.numeroAsociado = numeroAsociado.trim();
        this.cedula = cedula.trim();
        this.nombre = nombre.trim();
        this.apellidos = apellidos.trim();
        this.telefono = telefono;
        this.correo = correo;
        this.sucursal = sucursal;

        this.aportes = new ArrayList<>();
        this.cuentas = new ArrayList<>();
        this.prestamos = new ArrayList<>();
    }

    public String getNumeroAsociado() {
        return numeroAsociado;
    }

    public String getCedula() {
        return cedula;
    }

    public String getNombre() {
        return nombre;
    }

    public String getApellidos() {
        return apellidos;
    }

    public String getTelefono() {
        return telefono;
    }

    public String getCorreo() {
        return correo;
    }

    public Sucursal getSucursal() {
        return sucursal;
    }

    public void setNombre(String nombre) {
        if (nombre == null || nombre.trim().isEmpty()) {
            throw new IllegalArgumentException(
                    "El nombre es obligatorio.");
        }
        this.nombre = nombre.trim();
    }

    public void setApellidos(String apellidos) {
        if (apellidos == null || apellidos.trim().isEmpty()) {
            throw new IllegalArgumentException(
                    "Los apellidos son obligatorios.");
        }
        this.apellidos = apellidos.trim();
    }

    public void setTelefono(String telefono) {
        this.telefono = telefono;
    }

    public void setCorreo(String correo) {
        this.correo = correo;
    }

    public void setSucursal(Sucursal sucursal) {
        if (sucursal == null) {
            throw new IllegalArgumentException(
                    "La sucursal no puede ser nula.");
        }
        this.sucursal = sucursal;
    }

    /**
     * Agrega un aporte al asociado.
     *
     * @param aporte movimiento de aporte
     */
    public void agregarAporte(Aporte aporte) {
        if (aporte == null) {
            throw new IllegalArgumentException(
                    "El aporte no puede ser nulo.");
        }

        if (!aporte.getAsociado().equals(this)) {
            throw new IllegalArgumentException(
                    "El aporte pertenece a otro asociado.");
        }

        aportes.add(aporte);
    }

    /**
     * Obtiene los aportes del asociado.
     *
     * @return lista de aportes
     */
    public List<Aporte> getAportes() {
        return new ArrayList<>(aportes);
    }

    /**
     * Agrega una cuenta al asociado.
     *
     * @param cuenta cuenta del asociado
     */
    public void agregarCuenta(Cuenta cuenta) {
        if (cuenta == null) {
            throw new IllegalArgumentException(
                    "La cuenta no puede ser nula.");
        }

        if (!cuenta.getTitular().equals(this)) {
            throw new IllegalArgumentException(
                    "La cuenta pertenece a otro asociado.");
        }

        cuentas.add(cuenta);
    }

    /**
     * Obtiene las cuentas del asociado.
     *
     * @return lista de cuentas
     */
    public List<Cuenta> getCuentas() {
        return new ArrayList<>(cuentas);
    }

    /**
     * Agrega un préstamo al asociado.
     *
     * @param prestamo préstamo del asociado
     */
    public void agregarPrestamo(Prestamo prestamo) {
        if (prestamo == null) {
            throw new IllegalArgumentException(
                    "El préstamo no puede ser nulo.");
        }

        if (!prestamo.getAsociado().equals(this)) {
            throw new IllegalArgumentException(
                    "El préstamo pertenece a otro asociado.");
        }

        prestamos.add(prestamo);
    }

    /**
     * Obtiene los préstamos del asociado.
     *
     * @return copia de la lista de préstamos
     */
    public List<Prestamo> getPrestamos() {
        return new ArrayList<>(prestamos);
    }

    /**
     * Comprueba si el asociado tiene un préstamo activo.
     *
     * @return true si tiene al menos un préstamo activo
     */
    public boolean tienePrestamoActivo() {
        for (Prestamo prestamo : prestamos) {
            if (prestamo.getEstado() == EstadoPrestamo.ACTIVO) {
                return true;
            }
        }
        return false;
    }

    /**
     * Compara asociados utilizando su cédula.
     *
     * @param objeto objeto a comparar
     * @return true si tienen la misma cédula
     */
    @Override
    public boolean equals(Object objeto) {
        if (this == objeto) {
            return true;
        }

        if (objeto == null || getClass() != objeto.getClass()) {
            return false;
        }

        Asociado otro = (Asociado) objeto;
        return cedula.equals(otro.cedula);
    }

    /**
     * Genera el código hash del asociado.
     *
     * @return código hash basado en la cédula
     */
    @Override
    public int hashCode() {
        return Objects.hash(cedula);
    }

    /**
     * Devuelve la información del asociado.
     *
     * @return descripción del asociado
     */
    @Override
    public String toString() {
        return "Asociado{"
                + "numeroAsociado='" + numeroAsociado + '\''
                + ", cedula='" + cedula + '\''
                + ", nombre='" + nombre + '\''
                + ", apellidos='" + apellidos + '\''
                + ", telefono='" + telefono + '\''
                + ", correo='" + correo + '\''
                + ", sucursal=" + sucursal.getNombre()
                + '}';
    }
}