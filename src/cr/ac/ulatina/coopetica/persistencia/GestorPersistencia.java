/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package cr.ac.ulatina.coopetica.persistencia;

import cr.ac.ulatina.coopetica.modelo.Aporte;
import cr.ac.ulatina.coopetica.modelo.Asociado;
import cr.ac.ulatina.coopetica.modelo.Cuenta;
import cr.ac.ulatina.coopetica.modelo.CuentaAhorro;
import cr.ac.ulatina.coopetica.modelo.CuentaCorriente;
import cr.ac.ulatina.coopetica.modelo.Cuota;
import cr.ac.ulatina.coopetica.modelo.EstadoPrestamo;
import cr.ac.ulatina.coopetica.modelo.Prestamo;
import cr.ac.ulatina.coopetica.modelo.TipoAporte;
import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 *
 * @author Eduard Ulate Guarda y recupera la información del sistema en archivos
 * de texto. Es un Singleton: existe un único gestor para todo el programa. Cada
 * registro es una línea con los campos separados por punto y coma.
 */
public class GestorPersistencia {

    /**
     * Carpeta donde se guardan los archivos mientras no se indique otra.
     */
    public static final String CARPETA_DEFECTO = "datos";

    private static final String SEPARADOR = ";";
    private static final String ARCHIVO_CUENTAS = "cuentas.txt";
    private static final String ARCHIVO_APORTES = "aportes.txt";
    private static final String ARCHIVO_PRESTAMOS = "prestamos.txt";
    private static final String ARCHIVO_CUOTAS = "cuotas.txt";

    private static GestorPersistencia instancia;

    private String carpetaDatos;

    private GestorPersistencia() {
        this.carpetaDatos = CARPETA_DEFECTO;
    }

    /**
     * Obtiene el único gestor de persistencia, creándolo la primera vez.
     *
     * @return la instancia única del gestor
     */
    public static GestorPersistencia getInstancia() {
        if (instancia == null) {
            instancia = new GestorPersistencia();
        }
        return instancia;
    }

    /**
     * Obtiene la carpeta donde se guardan los archivos.
     *
     * @return ruta de la carpeta de datos
     */
    public String getCarpetaDatos() {
        return carpetaDatos;
    }

    /**
     * Cambia la carpeta donde se guardan los archivos. Se usa en las pruebas
     * para no escribir en la carpeta real.
     *
     * @param carpeta ruta de la carpeta, no vacía
     * @throws IllegalArgumentException si la ruta es nula o vacía
     */
    public void setCarpetaDatos(String carpeta) {
        if (carpeta == null || carpeta.trim().isEmpty()) {
            throw new IllegalArgumentException("La carpeta de datos es obligatoria.");
        }
        this.carpetaDatos = carpeta.trim();
    }

    /**
     * Guarda las cuentas, una por línea. Formato:
     * tipo;numeroCuenta;cedulaTitular;saldo;fechaApertura;activa;tasaOLimite
     *
     * @param cuentas cuentas a guardar
     * @throws IOException si no se puede escribir el archivo
     * @throws IllegalArgumentException si la lista es nula o hay una cuenta de
     * tipo desconocido
     */
    public void guardarCuentas(List<Cuenta> cuentas) throws IOException {
        if (cuentas == null) {
            throw new IllegalArgumentException("La lista de cuentas no puede ser nula.");
        }
        List<String> lineas = new ArrayList<>();
        for (Cuenta cuenta : cuentas) {
            String tipo;
            double parametro;
            if (cuenta instanceof CuentaAhorro) {
                tipo = "AHORRO";
                parametro = ((CuentaAhorro) cuenta).getTasaInteres();
            } else if (cuenta instanceof CuentaCorriente) {
                tipo = "CORRIENTE";
                parametro = ((CuentaCorriente) cuenta).getLimiteSobregiro();
            } else {
                throw new IllegalArgumentException("Tipo de cuenta desconocido: "
                        + cuenta.getClass().getSimpleName());
            }
            lineas.add(String.join(SEPARADOR, tipo, cuenta.getNumeroCuenta(),
                    cuenta.getTitular().getCedula(), String.valueOf(cuenta.getSaldo()),
                    cuenta.getFechaApertura().toString(), String.valueOf(cuenta.isActiva()),
                    String.valueOf(parametro)));
        }
        escribir(ARCHIVO_CUENTAS, lineas);
    }

    /**
     * Carga las cuentas guardadas, enlazando cada una con su asociado por la
     * cédula.
     *
     * @param asociados asociados ya cargados, para enlazar los titulares
     * @return lista de cuentas; vacía si el archivo no existe
     * @throws IOException si el archivo no se puede leer o tiene datos
     * inválidos
     */
    public ArrayList<Cuenta> cargarCuentas(List<Asociado> asociados) throws IOException {
        if (asociados == null) {
            throw new IllegalArgumentException("La lista de asociados no puede ser nula.");
        }
        ArrayList<Cuenta> cuentas = new ArrayList<>();
        List<String[]> registros = leer(ARCHIVO_CUENTAS, 7);
        for (int i = 0; i < registros.size(); i++) {
            String[] r = registros.get(i);
            try {
                Asociado titular = buscarAsociado(asociados, r[2]);
                double saldo = Double.parseDouble(r[3]);
                LocalDate fecha = LocalDate.parse(r[4]);
                boolean activa = parsearBooleano(r[5]);
                double parametro = Double.parseDouble(r[6]);
                if (r[0].equals("AHORRO")) {
                    cuentas.add(new CuentaAhorro(r[1], titular, saldo, fecha, activa, parametro));
                } else if (r[0].equals("CORRIENTE")) {
                    cuentas.add(new CuentaCorriente(r[1], titular, saldo, fecha, activa, parametro));
                } else {
                    throw new IllegalArgumentException("Tipo de cuenta desconocido: " + r[0]);
                }
            } catch (RuntimeException e) {
                throw registroInvalido(ARCHIVO_CUENTAS, i, e);
            }
        }
        return cuentas;
    }

    private void escribir(String archivo, List<String> lineas) throws IOException {
        File carpeta = new File(carpetaDatos);
        if (!carpeta.exists() && !carpeta.mkdirs()) {
            throw new IOException("No se pudo crear la carpeta " + carpetaDatos);
        }
        File destino = new File(carpeta, archivo);
        try (BufferedWriter escritor = new BufferedWriter(
                new FileWriter(destino, StandardCharsets.UTF_8))) {
            for (String linea : lineas) {
                escritor.write(linea);
                escritor.newLine();
            }
        }
    }

    private List<String[]> leer(String archivo, int camposEsperados) throws IOException {
        List<String[]> registros = new ArrayList<>();
        File origen = new File(carpetaDatos, archivo);
        if (!origen.exists()) {
            return registros;
        }
        try (BufferedReader lector = new BufferedReader(
                new FileReader(origen, StandardCharsets.UTF_8))) {
            String linea;
            int numeroLinea = 0;
            while ((linea = lector.readLine()) != null) {
                numeroLinea++;
                if (linea.trim().isEmpty()) {
                    continue;
                }
                String[] campos = linea.split(SEPARADOR, -1);
                if (campos.length != camposEsperados) {
                    throw new IOException(archivo + ", línea " + numeroLinea + ": se esperaban "
                            + camposEsperados + " campos y hay " + campos.length + ".");
                }
                registros.add(campos);
            }
        }
        return registros;
    }

    private Asociado buscarAsociado(List<Asociado> asociados, String cedula) {
        for (Asociado asociado : asociados) {
            if (asociado.getCedula().equals(cedula)) {
                return asociado;
            }
        }
        throw new IllegalArgumentException("No existe un asociado con la cédula " + cedula + ".");
    }

    private boolean parsearBooleano(String texto) {
        if (texto.equals("true")) {
            return true;
        }
        if (texto.equals("false")) {
            return false;
        }
        throw new IllegalArgumentException("Se esperaba true o false y llegó '" + texto + "'.");
    }

    private IOException registroInvalido(String archivo, int indice, RuntimeException causa) {
        return new IOException("Registro " + (indice + 1) + " inválido en " + archivo
                + ": " + causa.getMessage(), causa);
    }

    /**
     * Guarda los aportes, uno por línea. Formato:
     * numero;cedulaAsociado;tipo;monto;fecha
     *
     * @param aportes aportes a guardar
     * @throws IOException si no se puede escribir el archivo
     * @throws IllegalArgumentException si la lista es nula
     */
    public void guardarAportes(List<Aporte> aportes) throws IOException {
        if (aportes == null) {
            throw new IllegalArgumentException("La lista de aportes no puede ser nula.");
        }
        List<String> lineas = new ArrayList<>();
        for (Aporte aporte : aportes) {
            lineas.add(String.join(SEPARADOR, aporte.getNumero(),
                    aporte.getAsociado().getCedula(), aporte.getTipo().name(),
                    String.valueOf(aporte.getMonto()), aporte.getFecha().toString()));
        }
        escribir(ARCHIVO_APORTES, lineas);
    }

    /**
     * Carga los aportes guardados, enlazando cada uno con su asociado por la
     * cédula.
     *
     * @param asociados asociados ya cargados, para enlazar los movimientos
     * @return lista de aportes; vacía si el archivo no existe
     * @throws IOException si el archivo no se puede leer o tiene datos
     * inválidos
     */
    public ArrayList<Aporte> cargarAportes(List<Asociado> asociados) throws IOException {
        if (asociados == null) {
            throw new IllegalArgumentException("La lista de asociados no puede ser nula.");
        }
        ArrayList<Aporte> aportes = new ArrayList<>();
        List<String[]> registros = leer(ARCHIVO_APORTES, 5);
        for (int i = 0; i < registros.size(); i++) {
            String[] r = registros.get(i);
            try {
                Asociado asociado = buscarAsociado(asociados, r[1]);
                TipoAporte tipo = TipoAporte.valueOf(r[2]);
                double monto = Double.parseDouble(r[3]);
                LocalDate fecha = LocalDate.parse(r[4]);
                aportes.add(new Aporte(r[0], monto, tipo, asociado, fecha));
            } catch (RuntimeException e) {
                throw registroInvalido(ARCHIVO_APORTES, i, e);
            }
        }
        return aportes;
    }

    
    
}
