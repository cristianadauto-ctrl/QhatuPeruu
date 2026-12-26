# QhatuPerú

Sistema web de gestión comercial: artículos, proveedores, órdenes de compra, guías de envío, tiendas, usuarios con roles y reportes. Hecho en Java con Servlets, JSP y MySQL, sin framework.

![Panel de inicio](docs/panel.webp)

## Qué hace

- **Compras y envíos que mueven el stock.** Recibir una orden suma existencias y emitir una guía las descuenta. La cabecera, el detalle y el stock se guardan en una sola transacción: si algo falla, no queda nada a medias.
- **Entregas parciales.** Cada artículo lleva cantidad pedida y recibida, y de ahí sale su estado: pendiente, parcial o completo.
- **Permisos por rol.** El jefe de compras, el almacenero o el auditor ven solo sus módulos, y el servidor lo comprueba en cada petición.
- **Cinco reportes** listos para imprimir.

| Nueva orden | Acceso denegado |
| --- | --- |
| ![Formulario de orden de compra](docs/compra.webp) | ![Un almacenero intenta abrir usuarios](docs/denegado.webp) |

## Probarlo

Con Docker:

```bash
cp .env.example .env      # cambia las dos claves
docker compose up --build
```

Abre http://localhost:8080 y entra con una de estas cuentas de prueba:

| Usuario | Clave | Rol |
| --- | --- | --- |
| `admin_gral` | `admin123` | Administrador |
| `compras_jefe` | `compras123` | Jefe de Compras |
| `almacen_01` | `almacen123` | Almacenero |
| `auditor_1` | `auditor123` | Auditor |

Sin Docker necesitas Java 17 o superior, Tomcat 10.1 y MySQL 8. Ejecuta `base-de-datos/qhatu.sql` (borra la base `QhatuPERU` si ya existe), define `DB_USUARIO` y `DB_CLAVE`, y despliega el resultado de `mvn package`. También puedes cambiar `DB_HOST`, `DB_PUERTO`, `DB_NOMBRE` y `DB_SSL`.

## Cómo está organizado

```
QhatuPeruu/src/main/java/pe/qhatu
├── controlador   un servlet por módulo
├── dao           consultas y transacciones
├── modelo        datos
└── util          sesión, permisos, CSRF, claves y validación
QhatuPeruu/src/main/webapp/WEB-INF/vistas   JSP
base-de-datos/qhatu.sql                     tablas y datos de ejemplo
```

`FiltroSesion` es la única puerta de entrada: revisa el token CSRF, la sesión y el permiso antes de llegar a cualquier servlet.

## Seguridad

- Claves con BCrypt. Una cuenta antigua en texto plano se cifra sola en su primer ingreso.
- Consultas con parámetros, textos escapados en las vistas y token CSRF en todos los formularios.
- La sesión cambia de identificador al entrar y su cookie es `HttpOnly` y `SameSite`.
- La conexión se configura con variables de entorno.

## Errores que encontré al revisarlo

La primera versión funcionaba a simple vista. Al probarla con más cuidado aparecieron fallas que ya están corregidas:

| Falla | Causa | Arreglo |
| --- | --- | --- |
| Se podía ver la lista de usuarios sin iniciar sesión con `/resources/../usuarios` | El filtro comparaba la dirección sin resolver | Usa la ruta ya resuelta por el servidor |
| No se podía crear una orden ni una guía nueva | El formulario enviaba un número y el servidor lo tomaba como edición | El número se asigna al guardar |
| Borrar un registro hacía chocar el siguiente código | Se calculaba contando filas | Se toma el mayor más uno |
| Borrar una línea borraba también sus artículos | `ON DELETE CASCADE` | Avisa y no borra |

## Pruebas

`mvn verify` corre las pruebas unitarias. En cada cambio, GitHub Actions las ejecuta y además levanta la aplicación completa con Docker.
