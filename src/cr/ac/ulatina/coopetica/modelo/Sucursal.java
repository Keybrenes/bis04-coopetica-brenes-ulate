package cr.ac.ulatina.coopetica.modelo;

/**
 * Sucursal de CoopeTica R.L. Cada asociado pertenece a una sucursal.
 *
 * @author Keilly Brenes
 */
public class Sucursal {

    private String codigo;
    private String nombre;

    /**
     * Constructor de la clase sucursal.
     *
     * @param codigo código de la sucursal
     * @param nombre nombre de la sucursal
     * @throws IllegalArgumentException si algún dato está vacío o contiene
     * punto y coma
     */
    public Sucursal(String codigo, String nombre) {
        this.codigo = validarTexto(codigo, "El código de la sucursal");
        this.nombre = validarTexto(nombre, "El nombre de la sucursal");
    }

    /**
     * Obtiene el código de la sucursal.
     *
     * @return código de la sucursal
     */
    public String getCodigo() {
        return codigo;
    }

    /**
     * Obtiene el nombre de la sucursal.
     *
     * @return nombre de la sucursal
     */
    public String getNombre() {
        return nombre;
    }

    /**
     * Modifica el nombre de la sucursal.
     *
     * @param nombre nombre nuevo de la sucursal
     * @throws IllegalArgumentException si está vacío o contiene punto y coma
     */
    public void setNombre(String nombre) {
        this.nombre = validarTexto(nombre, "El nombre de la sucursal");
    }

    /**
     * Valida un texto obligatorio. No se permite el punto y coma porque es el
     * separador de los archivos de datos: si se guardara, el archivo no se
     * podría volver a leer.
     *
     * @param valor texto a validar
     * @param campo nombre del campo, para el mensaje de error
     * @return el texto sin espacios al inicio ni al final
     * @throws IllegalArgumentException si está vacío o contiene punto y coma
     */
    private static String validarTexto(String valor, String campo) {
        if (valor == null || valor.trim().isEmpty()) {
            throw new IllegalArgumentException(campo + " es obligatorio.");
        }
        if (valor.contains(";")) {
            throw new IllegalArgumentException(campo + " no puede contener punto y coma (;).");
        }
        return valor.trim();
    }

    /**
     * Representación en texto de la sucursal.
     *
     * @return código y nombre de la sucursal
     */
    @Override
    public String toString() {
        return "Sucursal{"
                + "codigo='" + codigo + '\''
                + ", nombre='" + nombre + '\''
                + '}';
    }
}
