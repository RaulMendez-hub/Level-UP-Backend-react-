# Level-Up Gamer · Backend

API REST de la tienda **Level-Up Gamer**, hecha con **Spring Boot 3.5**, **Spring Security + JWT**, **JPA/Hibernate** y **MySQL**. Documentada con **Swagger (OpenAPI)** y consumida por el frontend React (`level-up-react`) mediante `fetch`.

## Tecnologías

| Parte | Tecnología |
|---|---|
| Lenguaje / build | Java 17 (compila también con 21), Maven |
| Web | Spring Web, Bean Validation |
| Datos | Spring Data JPA (Hibernate 6), MySQL 8.4 (Docker), H2 solo para pruebas |
| Seguridad | Spring Security 6 (sin sesión, `@PreAuthorize`), JWT con jjwt 0.12, contraseñas con BCrypt |
| Documentación | springdoc-openapi 2.8 (Swagger UI) |
| Pruebas | JUnit 5, Mockito, MockMvc |

> Nota de versiones: la línea 3.5 de Spring Boot terminó su soporte open source en junio de 2026 y la 3.5.16 es su último parche. Para un proyecto nuevo conviene migrar a Boot 4.x; para esta entrega se dejó 3.5.16 porque es la que se pudo verificar al armar el proyecto.

## Cómo ejecutarlo

Requisitos: **JDK 17 o superior**, **Maven 3.9+** y **Docker** (para MySQL).

```bash
# 1) Base de datos MySQL (puerto 3306, base levelup_db, usuario levelup / levelup123)
docker compose up -d

# 2) Backend en http://localhost:8080
mvn spring-boot:run

# 3) Pruebas (usan H2 en memoria, no necesitan MySQL)
mvn test
```

Al arrancar por primera vez, `DataInitializer` crea las categorías, los 29 productos, 3 eventos y 9 noticias del frontend, y tres usuarios de prueba. Para no cargar datos de ejemplo: `SEED_ENABLED=false`.

- Swagger UI: <http://localhost:8080/swagger-ui.html> (botón **Authorize** → pegar el token del login).
- Documento OpenAPI: <http://localhost:8080/v3/api-docs>
- Estado del servidor y la base de datos: `GET /api/v1/status`

### Usuarios de prueba

| Rol | Correo | Contraseña |
|---|---|---|
| Administrador | `admin@levelup.cl` | `admin1234` |
| Vendedor | `vendedor@levelup.cl` | `vendedor1234` |
| Cliente | `cliente@levelup.cl` | `cliente1234` |

Cambiarlos o desactivar el seed antes de publicar el sistema en un servidor real.

## Configuración (variables de entorno)

| Variable | Por defecto | Para qué sirve |
|---|---|---|
| `DB_URL` | `jdbc:mysql://localhost:3306/levelup_db?...` | Conexión a la base de datos |
| `DB_USERNAME` / `DB_PASSWORD` | `levelup` / `levelup123` | Credenciales de la base |
| `DDL_AUTO` | `update` | Hibernate crea o actualiza las tablas (usar `validate` en producción) |
| `JWT_SECRET` | clave de desarrollo | **Cámbiala**: mínimo 32 caracteres |
| `JWT_EXPIRATION_MINUTES` | `120` | Duración del token |
| `CORS_ORIGINS` | `http://localhost:5173,http://localhost:3000` | Orígenes del frontend permitidos |
| `SEED_ENABLED` | `true` | Carga datos de ejemplo si la base está vacía |

### Usar Oracle Cloud en vez de MySQL (opcional)

1. En `pom.xml`, descomentar la dependencia `ojdbc11`.
2. Descargar el *wallet* de la base Autonomous Database y descomprimirlo en una carpeta.
3. Ejecutar con el perfil `oracle`:

```bash
ORACLE_TNS_ALIAS=minombre_high ORACLE_WALLET_DIR=/ruta/al/wallet DB_USERNAME=... DB_PASSWORD=... \
  mvn spring-boot:run -Dspring-boot.run.profiles=oracle
```

## Modelo de datos

```mermaid
erDiagram
    CATEGORIAS ||--o{ PRODUCTOS : "clasifica"
    USUARIOS   ||--o{ PEDIDOS   : "realiza"
    PEDIDOS    ||--|{ ITEMS_PEDIDO : "contiene"

    CATEGORIAS { bigint id PK  varchar clave UK  varchar nombre }
    PRODUCTOS  { bigint id PK  bigint categoria_id FK  varchar nombre  text descripcion  bigint precio  varchar imagen }
    USUARIOS   { bigint id PK  varchar run UK  varchar nombre  varchar apellidos  varchar email UK  varchar password  varchar rol  boolean activo  date fecha_nacimiento }
    PEDIDOS    { bigint id PK  bigint usuario_id FK  timestamp fecha  varchar estado  bigint subtotal  bigint descuento  bigint total  varchar entrega_nombre  varchar entrega_region }
    ITEMS_PEDIDO { bigint id PK  bigint pedido_id FK  bigint producto_id  varchar nombre  bigint precio_unitario  int cantidad  bigint subtotal }
    EVENTOS    { bigint id PK  varchar nombre  date fecha_inicio  date fecha_fin  varchar lugar }
    NOTICIAS   { bigint id PK  varchar titulo  text descripcion  varchar imagen }
```

Decisiones de diseño:

- `ITEMS_PEDIDO` **no** tiene clave foránea hacia `PRODUCTOS`: guarda una copia del nombre y del precio al momento de la compra, así un pedido antiguo no cambia si luego se edita o elimina el producto.
- Los precios son enteros en pesos chilenos (`bigint`), sin decimales.
- El carro de compras vive en el navegador; el servidor solo recibe el pedido ya confirmado.

## Roles y permisos

| Recurso | Público | Cliente | Vendedor | Administrador |
|---|:-:|:-:|:-:|:-:|
| Ver productos, categorías, eventos y noticias (`GET`) | ✔ | ✔ | ✔ | ✔ |
| Crear, editar y eliminar productos, eventos y noticias | ✘ | ✘ | ✘ | ✔ |
| Crear un pedido (comprar) | ✘ | ✔ | ✘ | ✔ |
| Ver mis pedidos / el detalle de un pedido propio | ✘ | ✔ | ✘ | ✔ |
| **Ver la lista de pedidos y su detalle (todos)** | ✘ | ✘ | **✔** | ✔ |
| Cambiar el estado de un pedido | ✘ | ✘ | ✘ | ✔ |
| Editar mi perfil y mi contraseña | ✘ | ✔ | ✔ | ✔ |
| Gestionar usuarios | ✘ | ✘ | ✘ | ✔ |

El **vendedor** solo consulta productos (lista y detalle) y pedidos (lista y detalle); el menú del frontend no le muestra nada más. Aunque alguien escriba la URL a mano, el backend responde `403` con el mismo formato de error. El **cliente** solo usa la tienda.

Un detalle de pedido ajeno devuelve `404` (no `403`) para no revelar qué pedidos existen.

## API (versión 1, prefijo `/api/v1`)

| Método y ruta | Quién | Descripción |
|---|---|---|
| `POST /auth/login` | público | Devuelve el token JWT y el usuario |
| `POST /auth/registro` | público | Crea una cuenta de cliente y devuelve el token |
| `GET /auth/me` | autenticado | Usuario del token |
| `GET /categorias` | público | Lista de categorías |
| `GET /productos?categoria=&q=` | público | Lista con filtros opcionales |
| `GET /productos/{id}` | público | Detalle |
| `POST /productos`, `PUT /productos/{id}`, `DELETE /productos/{id}` | administrador | CRUD de productos |
| `GET /eventos`, `GET /noticias` (y `/{id}`) | público | Consulta |
| `POST/PUT/DELETE /eventos`, `/noticias` | administrador | Mantenedores |
| `POST /pedidos` | cliente, administrador | Crea el pedido (el servidor calcula precios y descuento) |
| `GET /pedidos` | administrador, vendedor | Todos los pedidos |
| `GET /pedidos/mis-pedidos` | autenticado | Pedidos del usuario del token |
| `GET /pedidos/{id}` | dueño, administrador, vendedor | Detalle |
| `PATCH /pedidos/{id}/estado` | administrador | Cambia el estado |
| `PUT /usuarios/me`, `PUT /usuarios/me/password` | autenticado | Perfil y contraseña |
| `GET/POST/PUT/DELETE /usuarios` | administrador | Gestión de usuarios |
| `GET /status` | público | Comprueba la conexión a la base de datos |

Todos los errores tienen el mismo formato: `{ timestamp, status, error, message, path, errores }`, donde `errores` trae un mensaje por campo cuando falla una validación. Códigos usados: `400` datos inválidos o regla de negocio, `401` sin token o credenciales incorrectas, `403` sin permiso, `404` no existe, `409` conflicto (correo o RUN repetido), `503` base de datos caída.

## Reglas de negocio

| Regla | Detalle |
|---|---|
| Descuento Duoc | 20 % en cada pedido si el correo termina en `@duoc.cl` o `@profesor.duoc.cl` |
| Registro | Solo correos `@duoc.cl`, `@profesor.duoc.cl` o `@gmail.com`; mayor de 18 años; RUN de 7 a 9 caracteres sin puntos ni guion; región válida; correo y RUN no repetidos |
| Contraseña | Entre 6 y 72 caracteres (el texto original del frontend decía 4 a 10; se actualizó) |
| Pedido | Al menos un producto, máximo 100 unidades por producto; las líneas repetidas se suman; precio y total los calcula el servidor |
| Estados del pedido | `recibido → preparando → enviado → entregado`; se puede `cancelar` mientras no esté enviado |
| Usuarios (admin) | Un administrador no puede quitarse su propio rol, desactivarse ni eliminarse |
| Productos | Precio entero ≥ 0; al eliminar un producto los pedidos antiguos conservan su copia |

## Pruebas

`mvn test` ejecuta:

- **Unitarias** (Mockito): `PedidoServiceTest`, `AuthServiceTest`, `ProductoServiceTest`, `PoliticaDescuentoTest`, `EstadoPedidoTest`, `JwtServiceTest`.
- **Integración** (`SeguridadIntegracionTest`, MockMvc + H2): catálogo público, login y `/me`, matriz de `401`/`403` por rol, registro, errores de validación, flujo completo de compra, descuento Duoc y transiciones de estado.

## Integración con el frontend

El frontend (`level-up-react`) usa `fetch` en `src/api/`:

- `http.ts`: cliente común; agrega `Authorization: Bearer <token>`, convierte los errores del servidor y cierra la sesión si el token venció.
- `servicios.ts`: una función por endpoint (auth, productos, eventos, noticias, pedidos, usuarios).
- En desarrollo, Vite reenvía `/api` a `http://localhost:8080` (ver `vite.config.ts`), por lo que no hay problemas de CORS. Para otro servidor, crear `.env` con `VITE_API_URL=https://mi-servidor`.

Para probar todo junto: levantar MySQL y el backend, y en el frontend ejecutar `npm install` y `npm run dev`.

## Trabajo en equipo con GitHub

```bash
git init
git branch -M main
git add .
git commit -m "chore: proyecto Spring Boot con Maven y docker-compose"
git remote add origin https://github.com/<usuario>/levelup-backend.git
git push -u origin main
```

Flujo sugerido: una rama por tarea (`feature/<tarea>`), *pull request* revisado por otra persona y mensajes con prefijo *conventional commits* (`feat:`, `fix:`, `test:`, `docs:`, `chore:`). Secuencia de commits sugerida:

1. `chore: proyecto Spring Boot, dependencias y docker-compose con MySQL`
2. `feat: entidades, repositorios y datos de ejemplo`
3. `feat: servicios de catálogo (productos, categorías, eventos, noticias)`
4. `feat: autenticación con JWT y roles`
5. `feat: pedidos con descuento Duoc y estados`
6. `feat: controladores REST v1 y documentación Swagger`
7. `test: pruebas unitarias y de integración`
8. `docs: README`

Reparto sugerido para un equipo de tres:

| Integrante | Tareas |
|---|---|
| 1 | Base de datos, entidades, repositorios, seed, docker-compose |
| 2 | Seguridad (JWT, roles), usuarios, registro y login, pruebas de seguridad |
| 3 | Catálogo, pedidos, Swagger, integración y pruebas del frontend |

## Limitaciones conocidas

- Los **puntos LevelUp** y los **códigos de referido** que menciona el diseño del cliente no están implementados (no estaban en los casos de uso de esta entrega); se quitó del formulario de registro el campo de referido que no hacía nada.
- Las comunas se escriben libremente; la validación estricta de región/comuna queda como mejora.
- Las imágenes de los productos son archivos del frontend; el backend solo guarda su nombre. Subir imágenes desde el panel de administración sería la siguiente mejora.
