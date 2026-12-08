package com.example.cateringdb.modelo;

public abstract class Cliente {

    private String rut;
    private String telefono;
    private String correo;

    public Cliente(String rut, String telefono, String correo) {
        setRut(rut);
        setTelefono(telefono);
        setCorreo(correo);
    }

    // ---- Métodos abstractos: cada hijo los escribe a su manera ----
    public abstract String getNombreParaMostrar();

    public abstract int getPlazoPagoDias();

    // ---- Getters ----
    public String getRut() {
        return rut;
    }

    public String getTelefono() {
        return telefono;
    }

    public String getCorreo() {
        return correo;
    }

    // ---- Setters con validación ----
    private void setRut(String rut) {
        if (rut == null || rut.isBlank()) {
            throw new IllegalArgumentException("El RUT es obligatorio.");
        }
        String limpio = rut.trim().toUpperCase();
        if (!limpio.matches("\\d{7,8}-[\\dK]")) {
            throw new IllegalArgumentException("El RUT debe tener el formato 12345678-5 (sin puntos y con guion).");
        }
        String numero = limpio.substring(0, limpio.indexOf('-'));
        char dv = limpio.charAt(limpio.length() - 1);
        if (calcularDigitoVerificador(numero) != dv) {
            throw new IllegalArgumentException("El dígito verificador del RUT no es válido.");
        }
        this.rut = limpio;
    }

    public void setTelefono(String telefono) {
        if (telefono == null || !telefono.trim().matches("\\d{9}")) {
            throw new IllegalArgumentException("El teléfono debe tener 9 dígitos (ej: 912345678).");
        }
        this.telefono = telefono.trim();
    }

    public void setCorreo(String correo) {
        if (correo == null || !correo.trim().matches("[\\w.+-]+@[\\w-]+(\\.[\\w-]+)+")) {
            throw new IllegalArgumentException("El correo no tiene un formato válido (ej: nombre@correo.cl).");
        }
        this.correo = correo.trim().toLowerCase();
    }

    // ---- Cálculo del dígito verificador (módulo 11) ----
    private static char calcularDigitoVerificador(String numero) {
        int suma = 0;
        int multiplicador = 2;
        for (int i = numero.length() - 1; i >= 0; i--) {
            suma += Character.getNumericValue(numero.charAt(i)) * multiplicador;
            multiplicador = (multiplicador == 7) ? 2 : multiplicador + 1;
        }
        int resultado = 11 - (suma % 11);
        if (resultado == 11) {
            return '0';
        } else if (resultado == 10) {
            return 'K';
        } else {
            return (char) ('0' + resultado);
        }
    }

    @Override
    public String toString() {
        return getNombreParaMostrar() + " (" + rut + ")";
    }
}
