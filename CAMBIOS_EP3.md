# Correcciones de la retroalimentación EP3 (DSY1104)

## Backend (`backend-entrega`)
| Observación | Corrección |
|---|---|
| `GET /categorias` devuelve JSON inválido | `categoriaRespuestaDTO` (sin lista de productos) + `@JsonIgnore` en las relaciones inversas (categoría→productos, producto→detalles, usuario→boletas, boleta→detalles). Se usa 404 para "no encontrado". |
| Producto sin descripción, imagen, código, descuento ni stock crítico | Nuevos campos en `producto` + `productoSolicitudDTO` validado. El código es único (se genera `P0001…` si no se envía). `GET/PUT/DELETE /productos/{id o código}`. |
| Usuario sin RUN ni dirección | `run` (único, validado con módulo 11 en `validadorRun`), `region`, `comuna`, `direccion` en `usuario` y en el registro. `GET/PUT/DELETE /usuarios/{id o RUN}`. |
| El despacho no se registra | `crearBoletaDTO` acepta `despacho`; se guarda en la boleta y vuelve en la respuesta. |
| Renovación de sesión falla por CORS en el 401 | CORS movido a Spring Security (`corsConfigurationSource`, orígenes en `cors.allowed-origin-patterns` / variable `CORS_ORIGINS`). |
| Rotar el refresh token | Cada refresh lleva `jti` y se registra en `tokens_refresco`; sirve una sola vez y, si se reutiliza, se revocan todas las sesiones del usuario. |
| Límite de descuento del vendedor | VENDEDOR máx. 20 %, ADMIN hasta 100 %. |
| Swagger sin resúmenes | `@Tag`, `@Operation` y `@ApiResponses` en las 28 operaciones. |
| Nuevo | `GET /api/v1/auth/me` (rol real desde la base de datos). |

Variables de entorno: `JWT_SECRET`, `DB_PASSWORD`, y en producción `CORS_ORIGINS` (URL del frontend).
Nota: `ddl-auto=update` agrega las columnas nuevas; los productos/usuarios antiguos quedan con código/RUN vacíos.

## Frontend
- `package-lock.json` regenerado: `npm ci` funciona.
- Las 6 pruebas que fallaban ya pasan (187/187, cobertura 93 %):
  `waitFor(() => expect())` no reintenta con Jasmine (nuevo helper `esperarQue`), `window.confirm`,
  caché de entregas compartida entre pruebas, aviso "sesión expiró" pisado por la redirección de `AdminLayout`, y `MessageChannel` en jsdom.
- Panel admin con `<header>`, `<nav>` y `<main>`; el rol se valida con `/auth/me` antes de mostrar el panel.
- Desborde del catálogo a 390 px corregido (cabecera flex con `flex-wrap`, grillas con `min()`).
- Registro, productos, usuarios y checkout envían los campos nuevos (RUN, dirección, descripción, imagen, descuento, stock crítico, despacho).

## Ajustes de ejecución en local
- Backend en el puerto **8081**; `.env.example` apunta a `http://localhost:8081/api/v1` (cópialo como `.env`).
- Dialecto `MariaDBDialect` (XAMPP): sin esto, confirmar una compra falla con `for update of ...`.
- Perfil `dev` + `SEED_*_PASSWORD` para crear `admin@duoc.cl` y `vendedor@duoc.cl` (ver README del backend).

## Pendiente (no es código)
- Video embebido en alguna página (lo pide la pauta de la EFT).
- Documentos: ERS, cobertura, APIs e Integración (actualizar con los cambios).
- Capturas del manual (`docs/capturas/`).
- IE1.3.1: repartir los commits entre los tres integrantes.
- Probar la demo completa con el backend corriendo (login → renovación → ruta protegida).
