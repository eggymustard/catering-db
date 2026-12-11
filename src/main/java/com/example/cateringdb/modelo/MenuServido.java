package com.example.cateringdb.modelo;

import java.time.LocalDate;

public class MenuServido extends ServicioBanqueteria implements ConGarzones {

    public static final String PREFIJO = "MEN";

    private int cantidadTiempos;
    private String tipoMenu;

    public MenuServido(String codigo, LocalDate fechaEvento, int cantidadInvitados, String comuna,
                       Cliente cliente, int cantidadTiempos, String tipoMenu) {
        super(codigo, fechaEvento, cantidadInvitados, comuna, cliente);
        setCantidadTiempos(cantidadTiempos);
        setTipoMenu(tipoMenu);
    }

    public MenuServido(String codigo, LocalDate fechaEvento, int cantidadInvitados, String comuna,
                       Cliente cliente, String estado, int cantidadTiempos, String tipoMenu) {
        super(codigo, fechaEvento, cantidadInvitados, comuna, cliente, estado);
        setCantidadTiempos(cantidadTiempos);
        setTipoMenu(tipoMenu);
    }

    @Override
    public String getTipo() {
        return TipoServicio.MENU_SERVIDO;
    }

    @Override
    public String getPrefijo() {
        return PREFIJO;
    }

    @Override
    public int calcularCosto() {
        return getCantidadInvitados() * cantidadTiempos * TipoMenu.precioPorTiempo(tipoMenu);
    }

    @Override
    public int calcularGarzones() {
        return (int) Math.ceil(getCantidadInvitados() / 10.0);
    }

    public int getCantidadTiempos() {
        return cantidadTiempos;
    }

    public void setCantidadTiempos(int cantidadTiempos) {
        if (cantidadTiempos < 2 || cantidadTiempos > 5) {
            throw new IllegalArgumentException("La cantidad de tiempos debe estar entre 2 y 5.");
        }
        this.cantidadTiempos = cantidadTiempos;
    }

    public String getTipoMenu() {
        return tipoMenu;
    }

    public void setTipoMenu(String tipoMenu) {
        if (!TipoMenu.esValido(tipoMenu)) {
            throw new IllegalArgumentException("Debe seleccionar un tipo de menú de la lista.");
        }
        this.tipoMenu = tipoMenu;
    }
}
