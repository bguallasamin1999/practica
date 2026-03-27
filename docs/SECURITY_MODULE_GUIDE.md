# Modulo De Seguridad - Guia De Sostenibilidad

## 1. Fuente de verdad para rol de usuario

- En base de datos, la fuente de verdad es `usuario.id_rol`.
- En backend, `Usuario` se relaciona con `Rol` por `@ManyToOne`.
- El campo textual `rol` debe salir desde `sec.rol.codigo` (normalizado a `ROLE_*`) para respuestas y JWT.

## 2. Regla de diseno

- Persistencia: usar `id_rol` unicamente.
- Transporte API (Angular): exponer ambos para conveniencia:
  - `idRol` (tecnico, para integridad/referencias)
  - `rol` (funcional, `ROLE_ADMIN`, `ROLE_SEGURIDAD`, etc.)
- Seguridad Spring: siempre comparar por autoridad normalizada `ROLE_*`.

## 3. Contrato API actual (front-back)

- `POST /api/auth/login` -> `{ token, username, rol }`
- `GET /api/auth/me` -> `{ username, rol }`
- `GET /api/admin/users` -> `[{ id, username, nombres, apellidos, email, telefono, cargo, ultimoLoginAt, idRol, rol, rolNombre, activo }]`
- `GET /api/admin/users/page?q=&rol=&activo=&page=0&size=10&sort=username,asc` -> respuesta paginada para grillas grandes
- `POST /api/users` -> `{ id, username, nombres, apellidos, email, telefono, cargo, ultimoLoginAt, idRol, rol, rolNombre, activo }`
- `PUT /api/users/{id}` -> actualiza `username`, `rol`, `nombres`, `apellidos`, `email`, `telefono`, `cargo`, `activo`
- `PUT /api/admin/users/{id}/role?rol=ROLE_X` -> `{ id, username, nombres, apellidos, email, telefono, cargo, ultimoLoginAt, idRol, rol, rolNombre, activo }`
- `POST /api/auth/register` -> acepta datos extendidos del usuario (`nombres`, `apellidos`, `email`, `telefono`, `cargo`)

## 4. Servicios claves

- `RoleResolverService`:
  - Resuelve `ROLE_X` a entidad `Rol` activa.
  - Convierte `Rol` a autoridad `ROLE_*`.
- `UsuarioServiceImpl`:
  - Crea/actualiza usuarios asignando `Rol` por `id_rol`.
  - Registra `ultimoLoginAt` al autenticar en login.
- `UserAdminService`:
  - Lista y actualiza estado/rol para gestion administrativa.

## 5. Reglas para crecer el modulo

- No duplicar controladores para la misma capacidad.
- No guardar codigo de rol en `usuario` como columna redundante.
- Mantener DTOs de admin estables para Angular (`idRol + rol`).
- Agregar pruebas por caso de uso:
  - crear usuario
  - cambiar rol
  - login con rol
  - permisos por rol en endpoints admin
