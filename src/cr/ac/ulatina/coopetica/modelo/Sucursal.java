/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package cr.ac.ulatina.coopetica.modelo;

/**
 *
 * @author keybr
 */
public class Sucursal {
    
    private String codigo;
    private String nombre;
    
    /**
     * Constructor de la clase sucursal.
     * @param codigo codigo de la sucursal 
     * @param nombre nombre de la sucursal.
     * 
     */
    
    public Sucursal(String codigo, String nombre) {
        if (codigo == null || codigo.trim().isEmpty()){
        throw new IllegalArgumentException("El código de la sucursal es obligatorio");
    }
        if (nombre == null || nombre.trim().isEmpty()){
        throw new IllegalArgumentException("El nombre de la sucursal es obligatorio");
    }
        
        this.codigo = codigo.trim();
        this.nombre = nombre.trim();
    }
    
    /** Obtiene el codigo de la sucursal
     *@return codigo de la sucursal
     */
    
    public String getCodigo(){
        return codigo;
    }
    
    /** Obtiene el nombre de la sucursal
     *@return nombre de la sucursal
     */
    
    public String getNombre(){
        return nombre;  
        }
    
    /**
     * Modifica el nombre de la sucursal
     * 
     * @param nombre nombre nuevo de la sucursal
     */
    
    public void setNombre(String nombre){
        if(nombre == null || nombre.trim().isEmpty()){
        throw new IllegalArgumentException("El nombre de la sucursal es obligatorio");
    }
        this.nombre = nombre.trim();
    }
    
    /**
     * @return codigo y nombre de la sucursal
     */
    
    @Override
    public String toString() {
        return "Sucursal{" +
                "codigo='" + codigo + '\'' +
                ", nombre='" + nombre + '\'' +
                '}';

    }

}
