/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package cr.ac.ulatina.coopetica.servicio;

import cr.ac.ulatina.coopetica.modelo.Asociado;
import cr.ac.ulatina.coopetica.modelo.Sucursal;
import java.util.ArrayList;
import java.util.List;

/**
 * Administra el registro, búsqueda y eliminación de sucursales.
 */
public class ServicioSucursales {

    private final List<Sucursal> sucursales;
    private int contador;

    /**
     * Crea el servicio con la lista de sucursales vacía.
     */
    public ServicioSucursales() {
        this.sucursales = new ArrayList<>();
        this.contador = 0;
    }

    /**
     * Registra una nueva sucursal con un código generado automáticamente.
     *
     * @param nombre nombre de la sucursal
     * @return sucursal registrada
     */
    public Sucursal registrarSucursal(String nombre) {

        if (nombre == null || nombre.trim().isEmpty()) {
            throw new IllegalArgumentException(
                    "El nombre de la sucursal es obligatorio.");
        }

        String codigo = siguienteCodigo();

        Sucursal sucursal = new Sucursal(codigo, nombre);

        sucursales.add(sucursal);
        contador++;

        return sucursal;
    }

    /**
     * Busca una sucursal por su código.
     *
     * @param codigo código de la sucursal
     * @return sucursal encontrada o null si no existe
     */
    public Sucursal buscarPorCodigo(String codigo) {

        if (codigo == null || codigo.trim().isEmpty()) {
            return null;
        }

        for (Sucursal sucursal : sucursales) {
            if (sucursal.getCodigo().equalsIgnoreCase(codigo.trim())) {
                return sucursal;
            }
        }

        return null;
    }

    /**
     * Obtiene todas las sucursales registradas.
     *
     * @return copia de la lista de sucursales
     */
    public List<Sucursal> listarSucursales() {
        return new ArrayList<>(sucursales);
    }

    /**
     * Elimina una sucursal si no tiene asociados vinculados.
     *
     * @param codigo código de la sucursal
     * @param servicioAsociados servicio de asociados
     * @return true si se eliminó, false si no existe
     */
    public boolean eliminarSucursal(
            String codigo,
            ServicioAsociados servicioAsociados) {

        if (servicioAsociados == null) {
            throw new IllegalArgumentException(
                    "El servicio de asociados no puede ser nulo.");
        }

        Sucursal sucursal = buscarPorCodigo(codigo);

        if (sucursal == null) {
            return false;
        }

        for (Asociado asociado : servicioAsociados.listarAsociados()) {
            if (asociado.getSucursal().getCodigo()
                    .equalsIgnoreCase(sucursal.getCodigo())) {

                throw new IllegalStateException(
                        "No se puede eliminar la sucursal porque tiene asociados registrados.");
            }
        }

        sucursales.remove(sucursal);
        return true;
    }

    /**
     * Reemplaza las sucursales por las cargadas desde un archivo
     * y recupera el consecutivo.
     *
     * @param sucursalesCargadas sucursales restauradas
     */
    public void cargarSucursales(List<Sucursal> sucursalesCargadas) {

        if (sucursalesCargadas == null) {
            throw new IllegalArgumentException(
                    "La lista de sucursales no puede ser nula.");
        }

        sucursales.clear();
        contador = 0;

        for (Sucursal sucursal : sucursalesCargadas) {

            if (sucursal == null) {
                throw new IllegalArgumentException(
                        "La lista contiene una sucursal nula.");
            }

            if (buscarPorCodigo(sucursal.getCodigo()) != null) {
                throw new IllegalArgumentException(
                        "La lista contiene códigos de sucursal duplicados.");
            }

            sucursales.add(sucursal);

            contador = Math.max(
                    contador,
                    Numeracion.extraerNumero(sucursal.getCodigo())
            );
        }
    }

    /**
     * Genera el siguiente código consecutivo.
     *
     * @return código con formato SUC-0001
     */
    private String siguienteCodigo() {
        return String.format("SUC-%04d", contador + 1);
    }
}