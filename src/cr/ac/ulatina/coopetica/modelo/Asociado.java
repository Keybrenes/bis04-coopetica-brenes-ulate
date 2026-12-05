/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package cr.ac.ulatina.coopetica.modelo;

import java.util.Objects;

/**
 * Representa a una persona asociada a CoopeTica R.L.
 *
 * Cada asociado pertenece a una única sucursal.
 */
public class Asociado {

    // Atributos de la clase
    private final String numeroAsociado;
    private final String cedula;
    private String nombre;
    private String apellidos;
    private String telefono;
    private String correo;
    private Sucursal sucursal;

    /**
     * Constructor de la clase Asociado.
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
    }

    /**
     * Obtiene el número del asociado.
     *
     * @return número del asociado
     */
    public String getNumeroAsociado() {
        return numeroAsociado;
    }

    /**
     * Obtiene la cédula del asociado.
     *
     * @return cédula del asociado
     */
    public String getCedula() {
        return cedula;
    }

    /**
     * Obtiene el nombre del asociado.
     *
     * @return nombre del asociado
     */
    public String getNombre() {
        return nombre;
    }

    /**
     * Modifica el nombre del asociado.
     *
     * @param nombre nuevo nombre
     */
    public void setNombre(String nombre) {
        if (nombre == null || nombre.trim().isEmpty()) {
            throw new IllegalArgumentException(
                    "El nombre es obligatorio.");
        }

        this.nombre = nombre.trim();
    }

    /**
     * Obtiene los apellidos del asociado.
     *
     * @return apellidos del asociado
     */
    public String getApellidos() {
        return apellidos;
    }

    /**
     * Modifica los apellidos del asociado.
     *
     * @param apellidos nuevos apellidos
     */
    public void setApellidos(String apellidos) {
        if (apellidos == null || apellidos.trim().isEmpty()) {
            throw new IllegalArgumentException(
                    "Los apellidos son obligatorios.");
        }

        this.apellidos = apellidos.trim();
    }

    /**
     * Obtiene el teléfono del asociado.
     *
     * @return teléfono del asociado
     */
    public String getTelefono() {
        return telefono;
    }

    /**
     * Modifica el teléfono del asociado.
     *
     * @param telefono nuevo teléfono
     */
    public void setTelefono(String telefono) {
        this.telefono = telefono;
    }

    /**
     * Obtiene el correo del asociado.
     *
     * @return correo electrónico
     */
    public String getCorreo() {
        return correo;
    }

    /**
     * Modifica el correo del asociado.
     *
     * @param correo nuevo correo electrónico
     */
    public void setCorreo(String correo) {
        this.correo = correo;
    }

    /**
     * Obtiene la sucursal del asociado.
     *
     * @return sucursal correspondiente
     */
    public Sucursal getSucursal() {
        return sucursal;
    }

    /**
     * Cambia la sucursal del asociado.
     *
     * @param sucursal nueva sucursal
     */
    public void setSucursal(Sucursal sucursal) {
        if (sucursal == null) {
            throw new IllegalArgumentException(
                    "La sucursal es obligatoria.");
        }

        this.sucursal = sucursal;
    }

    /**
     * Compara dos asociados mediante su cédula.
     *
     * @param objeto objeto que se desea comparar
     * @return true si tienen la misma cédula
     */
    @Override
    public boolean equals(Object objeto) {
        if (this == objeto) {
            return true;
        }

        if (!(objeto instanceof Asociado)) {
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
     * @return información del asociado en texto
     */
    @Override
    public String toString() {
        return "Asociado{" +
                "numeroAsociado='" + numeroAsociado + '\'' +
                ", cedula='" + cedula + '\'' +
                ", nombre='" + nombre + '\'' +
                ", apellidos='" + apellidos + '\'' +
                ", telefono='" + telefono + '\'' +
                ", correo='" + correo + '\'' +
                ", sucursal=" + sucursal.getNombre() +
                '}';
    }
}