package com.example.cateringdb.modelo;

import java.util.List;

public class TipoMenu {

    public static final String TRADICIONAL = "Tradicional";
    public static final String VEGETARIANO = "Vegetariano";
    public static final String GOURMET = "Gourmet";

    public static final List<String> TODOS = List.of(TRADICIONAL, VEGETARIANO, GOURMET);

    private TipoMenu() {
    }

    public static boolean esValido(String tipo) {
        return TODOS.contains(tipo);
    }

    public static int precioPorTiempo(String tipo) {
        if (TRADICIONAL.equals(tipo)) {
            return 9000;
        } else if (VEGETARIANO.equals(tipo)) {
            return 8000;
        } else if (GOURMET.equals(tipo)) {
            return 12000;
        } else {
            throw new IllegalArgumentException("Tipo de menú no válido: " + tipo);
        }
    }
}
