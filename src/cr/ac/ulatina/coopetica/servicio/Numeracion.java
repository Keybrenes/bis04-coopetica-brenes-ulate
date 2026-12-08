/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package cr.ac.ulatina.coopetica.servicio;

/**
 *
 * @author Eduard Ulate Utilidad para recuperar el consecutivo de códigos como
 * CTA-0007, APO-0003 o PRE-0004.
 */
final class Numeracion {

    private Numeracion() {
    }

    /**
     * Extrae la parte numérica de un código con formato PREFIJO-0000.
     *
     * @param codigo código del que se quiere el número
     * @return el número del código, o 0 si el código no tiene un número válido
     */
    static int extraerNumero(String codigo) {
        if (codigo == null) {
            return 0;
        }
        int guion = codigo.lastIndexOf('-');
        if (guion < 0) {
            return 0;
        }
        try {
            return Integer.parseInt(codigo.substring(guion + 1).trim());
        } catch (NumberFormatException e) {
            return 0;
        }
    }
}
