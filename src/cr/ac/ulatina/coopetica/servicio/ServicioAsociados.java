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
 * Administra el registro, búsqueda, listado y eliminación de asociados.
 */
public class ServicioAsociados {

    private final List<Asociado> asociados;
    private int contador;

    /**
     * Crea el servicio con la lista de asociados vacía.
     */
    public ServicioAsociados() {
        this.asociados = new ArrayList<>();
        this.contador = 0;
    }

    /**
     * Registra un asociado generando automáticamente su número.
     *
     * @param cedula cédula del asociado
     * @param nombre nombre del asociado
     * @param apellidos apellidos del asociado
     * @param telefono teléfono del asociado
     * @param correo correo del asociado
     * @param sucursal sucursal a la que pertenece
     * @return asociado registrado
     */
    public Asociado registrarAsociado(
            String cedula,
            String nombre,
            String apellidos,
            String telefono,
            String correo,
            Sucursal sucursal) {

        String numero = String.format("ASO-%04d", contador + 1);

        Asociado asociado = new Asociado(
                numero,
                cedula,
                nombre,
                apellidos,
                telefono,
                correo,
                sucursal
        );

        registrarAsociado(asociado);

        return asociado;
    }

    /**
     * Registra un asociado existente.
     *
     * @param asociado asociado que se desea registrar
     * @throws IllegalArgumentException si es nulo o ya está registrado
     */
    public void registrarAsociado(Asociado asociado) {

        if (asociado == null) {
            throw new IllegalArgumentException(
                    "El asociado no puede ser nulo.");
        }

        if (buscarPorCedula(asociado.getCedula()) != null) {
            throw new IllegalArgumentException(
                    "Ya existe un asociado con esa cédula.");
        }

        for (Asociado existente : asociados) {
            if (existente.getNumeroAsociado().equalsIgnoreCase(
                    asociado.getNumeroAsociado())) {

                throw new IllegalArgumentException(
                        "Ya existe un asociado con ese número.");
            }
        }

        asociados.add(asociado);

        contador = Math.max(
                contador,
                Numeracion.extraerNumero(asociado.getNumeroAsociado())
        );
    }

    /**
     * Busca un asociado por su cédula.
     *
     * @param cedula cédula del asociado
     * @return asociado encontrado o null si no existe
     */
    public Asociado buscarPorCedula(String cedula) {

        if (cedula == null || cedula.trim().isEmpty()) {
            return null;
        }

        for (Asociado asociado : asociados) {
            if (asociado.getCedula().equals(cedula.trim())) {
                return asociado;
            }
        }

        return null;
    }

    /**
     * Obtiene una copia de todos los asociados registrados.
     *
     * @return lista de asociados
     */
    public List<Asociado> listarAsociados() {
        return new ArrayList<>(asociados);
    }

    /**
     * Elimina un asociado únicamente si no tiene operaciones relacionadas.
     *
     * @param cedula cédula del asociado
     * @return true si se eliminó, false si no existe
     * @throws IllegalStateException si tiene cuentas, aportes o préstamos
     */
    public boolean eliminarAsociado(String cedula) {

        Asociado asociado = buscarPorCedula(cedula);

        if (asociado == null) {
            return false;
        }

        if (!asociado.getCuentas().isEmpty()
                || !asociado.getAportes().isEmpty()
                || !asociado.getPrestamos().isEmpty()) {

            throw new IllegalStateException(
                    "No se puede eliminar el asociado porque tiene "
                    + "cuentas, aportes o préstamos registrados.");
        }

        asociados.remove(asociado);
        return true;
    }

    /**
     * Obtiene la cantidad de asociados registrados.
     *
     * @return cantidad de asociados
     */
    public int cantidadAsociados() {
        return asociados.size();
    }

    /**
     * Recupera el contador de asociados a partir de los números registrados.
     *
     * @return siguiente número consecutivo disponible
     */
    public int siguienteConsecutivo() {
        return contador + 1;
    }
    
    /**
     * Carga los asociados recuperados desde el archivo de persistencia.
     * Recupera también el contador para evitar repetir números.
     *
     * @param asociadosCargados lista de asociados recuperados
     * @throws IllegalArgumentException si la lista es nula o contiene
     * asociados inválidos o duplicados
     */
    public void cargarAsociados(List<Asociado> asociadosCargados) {

        if (asociadosCargados == null) {
            throw new IllegalArgumentException(
                    "La lista de asociados no puede ser nula.");
        }

        asociados.clear();
        contador = 0;

        for (Asociado asociado : asociadosCargados) {
            registrarAsociado(asociado);
        }
    }
}
