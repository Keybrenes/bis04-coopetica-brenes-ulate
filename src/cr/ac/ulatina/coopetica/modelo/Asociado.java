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
 * aportes, cuentas y préstamos asociados.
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

    // Registros relacionados con el asociado
    private final List<Aporte> aportes;
    private final List<Cuenta> cuentas;
    private final List<Prestamo> prestamos;

    /**
     * Constructor de la clase Asociado.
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

    public void setNombre(String nombre) {
        if (nombre == null || nombre.trim().isEmpty()) {
            throw new IllegalArgumentException(
                    "El nombre es obligatorio.");
        }
        this.nombre = nombre.trim();
    }

    public String getApellidos() {
        return apellidos;
    }

    public void setApellidos(String apellidos) {
        if (apellidos == null || apellidos.trim().isEmpty()) {
            throw new IllegalArgumentException(
                    "Los apellidos son obligatorios.");
        }
        this.apellidos = apellidos.trim();
    }

    public String getTelefono() {
        return telefono;
    }

    public void setTelefono(String telefono) {
        this.telefono = telefono;
    }

    public String getCorreo() {
        return correo;
    }

    public void setCorreo(String correo) {
        this.correo = correo;
    }

    public Sucursal getSucursal() {
        return sucursal;
    }

    public void setSucursal(Sucursal sucursal) {
        if (sucursal == null) {
            throw new IllegalArgumentException(
                    "La sucursal es obligatoria.");
        }
        this.sucursal = sucursal;
    }

    // Gestión de aportes

    public void agregarAporte(Aporte aporte) {
        if (aporte == null || !this.equals(aporte.getAsociado())) {
            throw new IllegalArgumentException(
                    "El aporte debe pertenecer a este asociado.");
        }
        aportes.add(aporte);
    }

    public List<Aporte> getAportes() {
        return new ArrayList<>(aportes);
    }

    // Gestión de cuentas

    public void agregarCuenta(Cuenta cuenta) {
        if (cuenta == null || !this.equals(cuenta.getTitular())) {
            throw new IllegalArgumentException(
                    "La cuenta debe pertenecer a este asociado.");
        }
        cuentas.add(cuenta);
    }

    public List<Cuenta> getCuentas() {
        return new ArrayList<>(cuentas);
    }

    // Gestión de préstamos

    public void agregarPrestamo(Prestamo prestamo) {
        if (prestamo == null || !this.equals(prestamo.getAsociado())) {
            throw new IllegalArgumentException(
                    "El préstamo debe pertenecer a este asociado.");
        }
        prestamos.add(prestamo);
    }

    public List<Prestamo> getPrestamos() {
        return new ArrayList<>(prestamos);
    }

    /**
     * Indica si el asociado tiene al menos un préstamo activo.
     *
     * @return true si tiene un préstamo activo
     */
    public boolean tienePrestamoActivo() {
        for (Prestamo prestamo : prestamos) {
            if (prestamo.getEstado() == EstadoPrestamo.ACTIVO) {
                return true;
            }
        }
        return false;
    }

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

    @Override
    public int hashCode() {
        return Objects.hash(cedula);
    }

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