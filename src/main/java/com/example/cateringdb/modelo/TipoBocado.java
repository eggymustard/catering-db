package com.example.cateringdb.modelo;

import java.util.List;

public class TipoBocado {

    public static final String CANAPES = "Canapés";
    public static final String MINIS = "Minis";
    public static final String TAPADITOS = "Tapaditos";
    public static final String BROCHETAS = "Brochetas";

    public static final List<String> TODOS = List.of(CANAPES,MINIS,TAPADITOS,BROCHETAS);

    private TipoBocado(){}

    public static boolean esValido(String tipo)
    {
        return TODOS.contains(tipo);
    }


    public static int precioPorBocado(String tipo)
    {
      if (CANAPES.equals(tipo))
      {
          return 200;
      }
      else if (MINIS.equals(tipo))
      {
        return 600;
      } else if (TAPADITOS.equals(tipo))
      {
        return 700;
      } else if (BROCHETAS.equals(tipo))
      {
        return 750;
      }
      else
      {
          throw new IllegalArgumentException("Tipo de bocado no valido "+ tipo);
      }
    }
}
