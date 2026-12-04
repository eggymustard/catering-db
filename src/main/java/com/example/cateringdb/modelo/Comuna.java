package com.example.cateringdb.modelo;

import java.util.List;

public class Comuna {

    public static final String SANTIAGO = "Santiago";
    public static final String PROVIDENCIA = "Providencia";
    public static final String NUNOA = "Ñuñoa";
    public static final String LAS_CONDES = "Las Condes";
    public static final String MAIPU = "Maipú";
    public static final String LA_FLORIDA = "La Florida";

    public static final List<String> TODAS =
            List.of(SANTIAGO, PROVIDENCIA, NUNOA, LAS_CONDES, MAIPU, LA_FLORIDA);

    private Comuna() {
    }

    public static boolean esValida(String comuna) {
        return TODAS.contains(comuna);
    }
}
