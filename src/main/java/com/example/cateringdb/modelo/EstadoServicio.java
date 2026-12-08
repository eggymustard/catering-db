package com.example.cateringdb.modelo;

import java.util.List;

public class EstadoServicio {

    public static final String COTIZADO = "Cotizado";
    public static final String CONFIRMADO = "Confirmado";
    public static final String EN_PREPARACION = "En preparacion";
    public static final String REALIZADO = "Realizado";

    public static final List<String> ORDEN = List.of(COTIZADO,CONFIRMADO,EN_PREPARACION,REALIZADO);

    private EstadoServicio(){}

    public static boolean esValido(String estado)
    {
        return ORDEN.contains(estado);
    }

    public static boolean esUltimo(String estado)
    {
        return ORDEN.indexOf(estado) == ORDEN.size() -1;
    }

    public static String siguiente(String estado)
    {
        int posicion = ORDEN.indexOf(estado);
        if(posicion == -1)
        {
            throw new IllegalArgumentException("El estado " + estado + " no existe.");
        }
        if (esUltimo(estado))
        {
            throw new IllegalArgumentException("El servicio ya está " + estado + " y no puede avanzar.");
        }
        return ORDEN.get(posicion + 1);
    }
}
