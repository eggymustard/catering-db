package com.example.cateringdb.modelo;

import java.time.LocalDate;

public class Buffet extends ServicioBanqueteria {

    public static final String PREFIJO = "BUF";

    private int cantidadEstaciones;
    private boolean incluyePostres;

    public Buffet(String codigo, LocalDate fechaEvento, int cantidadInvitados, String comuna,
                  Cliente cliente, int cantidadEstaciones, boolean incluyePostres) {
        super(codigo, fechaEvento, cantidadInvitados, comuna, cliente);
        setCantidadEstaciones(cantidadEstaciones);
        this.incluyePostres = incluyePostres;
    }

    public Buffet(String codigo, LocalDate fechaEvento, int cantidadInvitados, String comuna,
                  Cliente cliente, String estado, int cantidadEstaciones, boolean incluyePostres) {
        super(codigo, fechaEvento, cantidadInvitados, comuna, cliente, estado);
        setCantidadEstaciones(cantidadEstaciones);
        this.incluyePostres = incluyePostres;
    }

    @Override
    public String getTipo() {
        return TipoServicio.BUFFET;
    }

    @Override
    public String getPrefijo() {
        return PREFIJO;
    }

    @Override
    public int calcularCosto() {
        int costo = getCantidadInvitados() * 12000 + cantidadEstaciones * 60000;
        if (incluyePostres) {
            costo += getCantidadInvitados() * 2000;
        }
        return costo;
    }

    public int getCantidadEstaciones() {
        return cantidadEstaciones;
    }

    public void setCantidadEstaciones(int cantidadEstaciones) {
        if (cantidadEstaciones < 2 || cantidadEstaciones > 8) {
            throw new IllegalArgumentException("La cantidad de estaciones debe estar entre 2 y 8.");
        }
        this.cantidadEstaciones = cantidadEstaciones;
    }

    public boolean isIncluyePostres() {
        return incluyePostres;
    }

    public void setIncluyePostres(boolean incluyePostres) {
        this.incluyePostres = incluyePostres;
    }
}
