package com.example.cateringdb.modelo;

import java.util.List;

public class TipoServicio {

    public static final String COCTEL = "Cóctel";
    public static final String BUFFET = "Buffet";
    public static final String MENU_SERVIDO = "Menu servido";

    public static final List<String> TODOS = List.of(COCTEL, BUFFET, MENU_SERVIDO);

    private TipoServicio(){}

    public static boolean esValido(String tipo)
    {
        return TODOS.contains(tipo);
    }


}
