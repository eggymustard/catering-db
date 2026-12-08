package com.example.cateringdb.modelo;

import java.util.List;

public class Comuna {

    public static final String VINA_DEL_MAR = "Viña del Mar";
    public static final String VALPARAISO = "Valparaíso";
    public static final String CONCON = "Concón";
    public static final String QUILPUE = "Quilpué";
    public static final String VILLA_ALEMANA = "Villa Alemana";
    public static final String LIMACHE = "Limache";

    public static final List<String> TODAS =
            List.of(VINA_DEL_MAR, VALPARAISO, CONCON, QUILPUE, VILLA_ALEMANA, LIMACHE);

    private Comuna() {
    }

    public static boolean esValida(String comuna) {
        return TODAS.contains(comuna);
    }
}
