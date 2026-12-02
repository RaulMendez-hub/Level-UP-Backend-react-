package cl.levelup.backend.domain;

import java.util.List;

/** Regiones de Chile aceptadas en los formularios de registro y entrega. */
public final class Regiones {

    public static final List<String> TODAS = List.of(
            "Arica y Parinacota",
            "Tarapacá",
            "Antofagasta",
            "Atacama",
            "Coquimbo",
            "Valparaíso",
            "Metropolitana de Santiago",
            "Libertador General Bernardo O’Higgins",
            "Maule",
            "Ñuble",
            "Biobío",
            "La Araucanía",
            "Los Ríos",
            "Los Lagos",
            "Aysén del General Carlos Ibáñez del Campo",
            "Magallanes y de la Antártica Chilena");

    private Regiones() {
    }

    /** Compara ignorando espacios laterales y el tipo de apóstrofo (’ o '). */
    public static boolean esValida(String region) {
        if (region == null) {
            return false;
        }
        String buscada = normalizar(region);
        return TODAS.stream().anyMatch(r -> normalizar(r).equals(buscada));
    }

    private static String normalizar(String texto) {
        return texto.trim().replace('’', '\'');
    }
}
