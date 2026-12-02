package cl.levelup.backend.controller;

/** Rutas base de la API. El prefijo /api/v1 es el versionado: una v2 convivirá con esta sin romper al frontend. */
public final class ApiRutas {

    public static final String V1 = "/api/v1";

    public static final String AUTH = V1 + "/auth";
    public static final String PRODUCTOS = V1 + "/productos";
    public static final String CATEGORIAS = V1 + "/categorias";
    public static final String EVENTOS = V1 + "/eventos";
    public static final String NOTICIAS = V1 + "/noticias";
    public static final String PEDIDOS = V1 + "/pedidos";
    public static final String USUARIOS = V1 + "/usuarios";
    public static final String STATUS = V1 + "/status";

    private ApiRutas() {
    }
}
