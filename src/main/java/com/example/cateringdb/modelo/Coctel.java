package com.example.cateringdb.modelo;

import java.time.LocalDate;

public class Coctel extends ServicioBanqueteria implements ConGarzones {

    public static final String PREFIJO = "COC";

    private int bocadosPorPersona;
    private String tipoBocado;

    public Coctel(String codigo, LocalDate fechaEvento, int cantidadInvitados, String comuna,
                  Cliente cliente, int bocadosPorPersona, String tipoBocado) {
        super(codigo, fechaEvento, cantidadInvitados, comuna, cliente);
        setBocadosPorPersona(bocadosPorPersona);
        setTipoBocado(tipoBocado);
    }

    public Coctel(String codigo, LocalDate fechaEvento, int cantidadInvitados, String comuna,
                  Cliente cliente, String estado, int bocadosPorPersona, String tipoBocado) {
        super(codigo, fechaEvento, cantidadInvitados, comuna, cliente, estado);
        setBocadosPorPersona(bocadosPorPersona);
        setTipoBocado(tipoBocado);
    }

    @Override
    public String getTipo() {
        return TipoServicio.COCTEL;
    }

    @Override
    public String getPrefijo() {
        return PREFIJO;
    }

    @Override
    public int calcularCosto() {
        return getCantidadInvitados() * bocadosPorPersona * TipoBocado.precioPorBocado(tipoBocado);
    }

    @Override
    public int calcularGarzones() {
        return (int) Math.ceil(getCantidadInvitados() / 25.0);
    }

    public int getBocadosPorPersona() {
        return bocadosPorPersona;
    }

    public void setBocadosPorPersona(int bocadosPorPersona) {
        if (bocadosPorPersona < 6 || bocadosPorPersona > 20) {
            throw new IllegalArgumentException("Los bocados por persona deben estar entre 6 y 20.");
        }
        this.bocadosPorPersona = bocadosPorPersona;
    }

    public String getTipoBocado() {
        return tipoBocado;
    }

    public void setTipoBocado(String tipoBocado) {
        if (!TipoBocado.esValido(tipoBocado)) {
            throw new IllegalArgumentException("Debe seleccionar un tipo de bocado de la lista.");
        }
        this.tipoBocado = tipoBocado;
    }
}
