package com.example.cateringdb.modelo;

import java.time.LocalDate;

public abstract class ServicioBanqueteria {

    public static final int MIN_INVITADOS = 10;
    public static final int MAX_INVITADOS = 500;

    private final String codigo;
    private LocalDate fechaEvento;
    private int cantidadInvitados;
    private String comuna;
    private String estado;
    private Cliente cliente;

    public ServicioBanqueteria(String codigo, LocalDate fechaEvento, int cantidadInvitados,
                               String comuna, Cliente cliente) {
        this.codigo = validarCodigo(codigo);
        if (fechaEvento == null || fechaEvento.isBefore(LocalDate.now())) {
            throw new IllegalArgumentException("La fecha del evento es obligatoria y no puede ser anterior a hoy.");
        }
        this.fechaEvento = fechaEvento;
        setCantidadInvitados(cantidadInvitados);
        setComuna(comuna);
        setCliente(cliente);
        this.estado = EstadoServicio.COTIZADO;
    }

    public ServicioBanqueteria(String codigo, LocalDate fechaEvento, int cantidadInvitados,
                               String comuna, Cliente cliente, String estado) {
        this.codigo = validarCodigo(codigo);
        setFechaEvento(fechaEvento);
        setCantidadInvitados(cantidadInvitados);
        setComuna(comuna);
        setCliente(cliente);
        setEstado(estado);
    }

    public abstract String getTipo();

    public abstract String getPrefijo();

    public abstract int calcularCosto();

    public int calcularCosto(int porcentajeDescuento) {
        if (porcentajeDescuento < 0 || porcentajeDescuento > 100) {
            throw new IllegalArgumentException("El descuento debe estar entre 0 y 100.");
        }
        return calcularCosto() * (100 - porcentajeDescuento) / 100;
    }

    public void avanzarEstado() {
        this.estado = EstadoServicio.siguiente(estado);
    }

    public String getCodigo() {
        return codigo;
    }

    public LocalDate getFechaEvento() {
        return fechaEvento;
    }

    public int getCantidadInvitados() {
        return cantidadInvitados;
    }

    public String getComuna() {
        return comuna;
    }

    public String getEstado() {
        return estado;
    }

    public Cliente getCliente() {
        return cliente;
    }

    public void setFechaEvento(LocalDate fechaEvento) {
        if (fechaEvento == null) {
            throw new IllegalArgumentException("La fecha del evento es obligatoria.");
        }
        this.fechaEvento = fechaEvento;
    }

    public void setCantidadInvitados(int cantidadInvitados) {
        if (cantidadInvitados < MIN_INVITADOS || cantidadInvitados > MAX_INVITADOS) {
            throw new IllegalArgumentException("La cantidad de invitados debe estar entre "
                    + MIN_INVITADOS + " y " + MAX_INVITADOS + ".");
        }
        this.cantidadInvitados = cantidadInvitados;
    }

    public void setComuna(String comuna) {
        if (!Comuna.esValida(comuna)) {
            throw new IllegalArgumentException("Debe seleccionar una comuna de la lista.");
        }
        this.comuna = comuna;
    }

    public void setEstado(String estado) {
        if (!EstadoServicio.esValido(estado)) {
            throw new IllegalArgumentException("El estado " + estado + " no existe.");
        }
        this.estado = estado;
    }

    public void setCliente(Cliente cliente) {
        if (cliente == null) {
            throw new IllegalArgumentException("Debe seleccionar o registrar un cliente.");
        }
        this.cliente = cliente;
    }

    private String validarCodigo(String codigo) {
        if (codigo == null || codigo.isBlank()) {
            throw new IllegalArgumentException("El código del servicio es obligatorio.");
        }
        String limpio = codigo.trim().toUpperCase();
        if (!limpio.matches(getPrefijo() + "-\\d{4}")) {
            throw new IllegalArgumentException("El código de un servicio " + getTipo()
                    + " debe tener el formato " + getPrefijo() + "-0000 (ej: " + getPrefijo() + "-0001).");
        }
        return limpio;
    }

    @Override
    public String toString() {
        return codigo + " - " + getTipo() + " - " + cliente.getNombreParaMostrar();
    }
}
