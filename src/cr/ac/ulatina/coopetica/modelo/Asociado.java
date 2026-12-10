package cr.ac.ulatina.coopetica.modelo;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * Representa a una persona asociada a CoopeTica R.L.
 *
 * Cada asociado pertenece a una única sucursal y puede tener
 * aportes, cuentas y préstamos asociados.
 *
 * @author Keilly Brenes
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
     * Crea un asociado con sus datos personales y su sucursal.
     *
     * @param numeroAsociado número consecutivo del asociado (ASO-0001)
     * @param cedula cédula, solo números; identifica al asociado
     * @param nombre nombre, obligatorio
     * @param apellidos apellidos, obligatorios
     * @param telefono teléfono, opcional
     * @param correo correo electrónico, opcional
     * @param sucursal sucursal a la que pertenece, obligatoria
     * @throws IllegalArgumentException si un dato obligatorio falta, la cédula
     * tiene caracteres que no son números o algún texto contiene punto y coma
     */
    public Asociado(String numeroAsociado, String cedula,
            String nombre, String apellidos, String telefono,
            String correo, Sucursal sucursal) {

        this.numeroAsociado = validarObligatorio(numeroAsociado, "número de asociado");
        this.cedula = validarCedula(cedula);
        this.nombre = validarObligatorio(nombre, "nombre");
        this.apellidos = validarObligatorio(apellidos, "apellidos");
        this.telefono = validarOpcional(telefono, "teléfono");
        this.correo = validarOpcional(correo, "correo");

        if (sucursal == null) {
            throw new IllegalArgumentException(
                    "El asociado debe pertenecer a una sucursal.");
        }
        this.sucursal = sucursal;

        this.aportes = new ArrayList<>();
        this.cuentas = new ArrayList<>();
        this.prestamos = new ArrayList<>();
    }

    /**
     * Obtiene el número de asociado.
     *
     * @return número de asociado
     */
    public String getNumeroAsociado() {
        return numeroAsociado;
    }

    /**
     * Obtiene la cédula del asociado.
     *
     * @return cédula
     */
    public String getCedula() {
        return cedula;
    }

    /**
     * Obtiene el nombre del asociado.
     *
     * @return nombre
     */
    public String getNombre() {
        return nombre;
    }

    /**
     * Modifica el nombre del asociado.
     *
     * @param nombre nombre nuevo, obligatorio
     * @throws IllegalArgumentException si está vacío o contiene punto y coma
     */
    public void setNombre(String nombre) {
        this.nombre = validarObligatorio(nombre, "nombre");
    }

    /**
     * Obtiene los apellidos del asociado.
     *
     * @return apellidos
     */
    public String getApellidos() {
        return apellidos;
    }

    /**
     * Modifica los apellidos del asociado.
     *
     * @param apellidos apellidos nuevos, obligatorios
     * @throws IllegalArgumentException si están vacíos o contienen punto y coma
     */
    public void setApellidos(String apellidos) {
        this.apellidos = validarObligatorio(apellidos, "apellidos");
    }

    /**
     * Obtiene el teléfono del asociado.
     *
     * @return teléfono, puede ser vacío o nulo
     */
    public String getTelefono() {
        return telefono;
    }

    /**
     * Modifica el teléfono del asociado.
     *
     * @param telefono teléfono nuevo, opcional
     * @throws IllegalArgumentException si contiene punto y coma
     */
    public void setTelefono(String telefono) {
        this.telefono = validarOpcional(telefono, "teléfono");
    }

    /**
     * Obtiene el correo del asociado.
     *
     * @return correo, puede ser vacío o nulo
     */
    public String getCorreo() {
        return correo;
    }

    /**
     * Modifica el correo del asociado.
     *
     * @param correo correo nuevo, opcional
     * @throws IllegalArgumentException si contiene punto y coma
     */
    public void setCorreo(String correo) {
        this.correo = validarOpcional(correo, "correo");
    }

    /**
     * Obtiene la sucursal del asociado.
     *
     * @return sucursal
     */
    public Sucursal getSucursal() {
        return sucursal;
    }

    /**
     * Cambia la sucursal del asociado.
     *
     * @param sucursal sucursal nueva, obligatoria
     * @throws IllegalArgumentException si es nula
     */
    public void setSucursal(Sucursal sucursal) {
        if (sucursal == null) {
            throw new IllegalArgumentException(
                    "La sucursal es obligatoria.");
        }
        this.sucursal = sucursal;
    }

    // Gestión de aportes

    /**
     * Agrega un aporte a la lista del asociado.
     *
     * @param aporte aporte que pertenece a este asociado
     * @throws IllegalArgumentException si es nulo o pertenece a otro asociado
     */
    public void agregarAporte(Aporte aporte) {
        if (aporte == null || !this.equals(aporte.getAsociado())) {
            throw new IllegalArgumentException(
                    "El aporte debe pertenecer a este asociado.");
        }
        aportes.add(aporte);
    }

    /**
     * Obtiene una copia de la lista de aportes.
     *
     * @return aportes del asociado
     */
    public List<Aporte> getAportes() {
        return new ArrayList<>(aportes);
    }

    // Gestión de cuentas

    /**
     * Agrega una cuenta a la lista del asociado.
     *
     * @param cuenta cuenta cuyo titular es este asociado
     * @throws IllegalArgumentException si es nula o pertenece a otro asociado
     */
    public void agregarCuenta(Cuenta cuenta) {
        if (cuenta == null || !this.equals(cuenta.getTitular())) {
            throw new IllegalArgumentException(
                    "La cuenta debe pertenecer a este asociado.");
        }
        cuentas.add(cuenta);
    }

    /**
     * Obtiene una copia de la lista de cuentas.
     *
     * @return cuentas del asociado
     */
    public List<Cuenta> getCuentas() {
        return new ArrayList<>(cuentas);
    }

    // Gestión de préstamos

    /**
     * Agrega un préstamo a la lista del asociado.
     *
     * @param prestamo préstamo que pertenece a este asociado
     * @throws IllegalArgumentException si es nulo o pertenece a otro asociado
     */
    public void agregarPrestamo(Prestamo prestamo) {
        if (prestamo == null || !this.equals(prestamo.getAsociado())) {
            throw new IllegalArgumentException(
                    "El préstamo debe pertenecer a este asociado.");
        }
        prestamos.add(prestamo);
    }

    /**
     * Obtiene una copia de la lista de préstamos.
     *
     * @return préstamos del asociado
     */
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

    /**
     * Valida un texto obligatorio. No se permite el punto y coma porque es el
     * separador de los archivos de datos.
     *
     * @param valor texto a validar
     * @param campo nombre del campo en minúscula, para el mensaje de error
     * @return el texto sin espacios al inicio ni al final
     * @throws IllegalArgumentException si está vacío o contiene punto y coma
     */
    private static String validarObligatorio(String valor, String campo) {
        if (valor == null || valor.trim().isEmpty()) {
            throw new IllegalArgumentException("El campo " + campo + " es obligatorio.");
        }
        return validarOpcional(valor, campo);
    }

    /**
     * Valida un texto opcional: puede ser nulo o vacío, pero no puede
     * contener punto y coma.
     *
     * @param valor texto a validar
     * @param campo nombre del campo en minúscula, para el mensaje de error
     * @return el texto sin espacios al inicio ni al final, o null si era nulo
     * @throws IllegalArgumentException si contiene punto y coma
     */
    private static String validarOpcional(String valor, String campo) {
        if (valor == null) {
            return null;
        }
        if (valor.contains(";")) {
            throw new IllegalArgumentException(
                    "El campo " + campo + " no puede contener punto y coma (;).");
        }
        return valor.trim();
    }

    /**
     * Valida que la cédula sea obligatoria y tenga solo números.
     *
     * @param cedula cédula a validar
     * @return la cédula sin espacios al inicio ni al final
     * @throws IllegalArgumentException si está vacía o tiene otros caracteres
     */
    private static String validarCedula(String cedula) {
        String valor = validarObligatorio(cedula, "cédula");
        if (!valor.matches("\\d+")) {
            throw new IllegalArgumentException(
                    "La cédula solo puede contener números, sin guiones ni espacios.");
        }
        return valor;
    }

    /**
     * Dos asociados son iguales si tienen la misma cédula.
     *
     * @param objeto objeto a comparar
     * @return true si es un asociado con la misma cédula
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
     * Código hash calculado con la cédula, coherente con equals.
     *
     * @return código hash
     */
    @Override
    public int hashCode() {
        return Objects.hash(cedula);
    }

    /**
     * Representación en texto del asociado.
     *
     * @return datos del asociado y nombre de su sucursal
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
