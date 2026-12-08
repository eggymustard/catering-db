package com.example.cateringdb.modelo;

public class ClienteEmpresa extends Cliente {

    private String razonSocial;
    private String nombreContacto;

    public ClienteEmpresa(String rut, String telefono, String correo, String razonSocial, String nombreContacto) {
        super(rut, telefono, correo);
        setRazonSocial(razonSocial);
        setNombreContacto(nombreContacto);
    }

    @Override
    public String getNombreParaMostrar() {
        return razonSocial;
    }

    @Override
    public int getPlazoPagoDias() {
        return 30;
    }

    public String getRazonSocial() {
        return razonSocial;
    }

    public void setRazonSocial(String razonSocial) {
        if (razonSocial == null || razonSocial.isBlank()) {
            throw new IllegalArgumentException("La razón social es obligatoria.");
        }
        this.razonSocial = razonSocial.trim();
    }

    public String getNombreContacto() {
        return nombreContacto;
    }

    public void setNombreContacto(String nombreContacto) {
        if (nombreContacto == null || nombreContacto.isBlank()) {
            throw new IllegalArgumentException("El nombre de contacto es obligatorio.");
        }
        this.nombreContacto = nombreContacto.trim();
    }
}
