/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package cr.ac.ulatina.coopetica.servicio;
import cr.ac.ulatina.coopetica.modelo.Asociado;
import java.util.ArrayList;
import java.util.List;
/**
 * Administra el registro y las consultas de asociados
 * de la cooperativa CoopeTica R.L.
 */
public class ServicioAsociados {

    // Lista donde se almacenan los asociados registrados
    private final List<Asociado> asociados;

    /**
     * Constructor del servicio.
     * Inicializa la lista de asociados.
     */
    public ServicioAsociados() {
        this.asociados = new ArrayList<>();
    }

    /**
     * Registra un nuevo asociado.
     *
     * @param asociado asociado que se desea registrar
     * @throws IllegalArgumentException si el asociado es nulo
     * o su cédula ya está registrada
     */
    public void registrarAsociado(Asociado asociado) {

        if (asociado == null) {
            throw new IllegalArgumentException(
                    "El asociado no puede ser nulo.");
        }

        if (buscarPorCedula(asociado.getCedula()) != null) {
            throw new IllegalArgumentException(
                    "Ya existe un asociado con esta cédula.");
        }

        asociados.add(asociado);
    }

    /**
     * Busca un asociado mediante su cédula.
     *
     * @param cedula cédula que se desea buscar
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
     * Obtiene todos los asociados registrados.
     *
     * @return copia de la lista de asociados
     */
    public List<Asociado> listarAsociados() {
        return new ArrayList<>(asociados);
    }

    /**
     * Elimina un asociado mediante su cédula.
     *
     * @param cedula cédula del asociado que se desea eliminar
     * @return true si se eliminó correctamente,
     * false si no se encontró
     */
    public boolean eliminarAsociado(String cedula) {

        Asociado asociado = buscarPorCedula(cedula);

        if (asociado == null) {
            return false;
        }

        return asociados.remove(asociado);
    }

    /**
     * Obtiene la cantidad de asociados registrados.
     *
     * @return cantidad de asociados
     */
    public int cantidadAsociados() {
        return asociados.size();
    }
}
