package com.example.cateringdb.modelo;

public class ClientePersona extends Cliente {

    private String nombre;
    private String apellido;

    public ClientePersona(String rut, String telefono, String correo, String nombre, String apellido) {
        super(rut, telefono, correo);
        setNombre(nombre);
        setApellido(apellido);
    }

    @Override
    public String getNombreParaMostrar() {
        return nombre + " " + apellido;
    }

    @Override
    public int getPlazoPagoDias() {
        return 0;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        if (nombre == null || nombre.isBlank()) {
            throw new IllegalArgumentException("El nombre es obligatorio.");
        }
        this.nombre = nombre.trim();
    }

    public String getApellido() {
        return apellido;
    }

    public void setApellido(String apellido) {
        if (apellido == null || apellido.isBlank()) {
            throw new IllegalArgumentException("El apellido es obligatorio.");
        }
        this.apellido = apellido.trim();
    }
}
