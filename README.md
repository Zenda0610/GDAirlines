# GDAirlines

Proyecto Spring Boot para buscar, comparar, reservar y consultar vuelos. Incluye una interfaz web en español, API REST, Swagger y persistencia en PostgreSQL.

## Ejecutar en Windows

Requisitos: Java 21, PostgreSQL y acceso a las dependencias de Gradle en el primer arranque. Desde una sesión de PostgreSQL con permisos de administración, ejecuta estas sentencias por separado y elige tu propia contraseña:

```sql
CREATE ROLE gdairlines WITH LOGIN PASSWORD 'elige_una_contrasena';
CREATE DATABASE gdairlines OWNER gdairlines;
```

En PowerShell, desde la carpeta del proyecto:

```powershell
$env:DB_PASSWORD = 'la_contrasena_que_elegiste'
$env:SPRING_PROFILES_ACTIVE = 'demo'
.\gradlew.bat bootRun
```

Si tu instancia usa otro puerto, host o usuario, configura `DB_URL` y `DB_USER`. En Linux o macOS, exporta las mismas variables y ejecuta `./gradlew bootRun`.

Abre la web en `http://localhost:8080/` y la documentación en `http://localhost:8080/swagger-ui.html`. En una base vacía, el perfil `demo` crea 70 vuelos repartidos en 14 días desde mañana. Para ver dos alternativas, busca BOG → MDE con la fecha que viene preseleccionada en el primer arranque. El catálogo inicial se conserva en la base. Para repetir la demostración con fechas nuevas, usa una base de demostración nueva y apunta `DB_URL` a ella.

## API

| Método | Ruta | Resultado |
| --- | --- | --- |
| GET | `/api/vuelos?origen=BOG&destino=MDE&fecha=AAAA-MM-DD` | 200 con la lista de vuelos disponibles |
| POST | `/api/reservas` | 201 con código e itinerario confirmado |
| GET | `/api/reservas/{codigo}` | 200 con el itinerario confirmado |

Ejemplo de cuerpo del POST. Toma el ID de la búsqueda:

```json
{"vueloId": 1, "nombre": "Ana Pérez", "correo": "ana@example.com"}
```

El flujo reserva un cupo por solicitud y usa la hora de Colombia y montos en COP.

## Cuentas y administración

- En **Mi cuenta** puedes registrarte e iniciar sesión con correo y contraseña. Las reservas hechas con la sesión iniciada aparecen en **Mis reservas**. Las reservas de invitado o anteriores a esta versión se siguen consultando por código.
- Un administrador puede crear, editar y eliminar vuelos y ver el listado de reservas. Los vuelos con reservas se conservan para proteger el itinerario confirmado.
- Para crear la cuenta inicial de administración en otro equipo, define las variables `GD_ADMIN_CORREO` y `GD_ADMIN_CLAVE` antes de iniciar Spring Boot. Usa un correo que aún no esté registrado y una contraseña de al menos 8 caracteres. Estas variables se usan al crear la cuenta. Cambiar su valor luego no cambia la contraseña guardada.
- Para ejecutar desde IntelliJ IDEA, abre el proyecto como Gradle, selecciona Java 21 y configura la tarea bootRun con las variables de entorno anteriores.

La API usa la cookie de sesión de Spring Security. Para registro, entrada, salida y cambios de datos con sesión, consulta primero `GET /api/cuenta/csrf` y envía el valor devuelto en el encabezado indicado. La entrada recibe `correo` y `password` como formulario URL-encoded. La reserva de un cupo como invitado sigue disponible con JSON en la ruta original.

| Método | Ruta | Uso |
| --- | --- | --- |
| POST | `/api/cuenta/registro` | Crear cuenta de pasajero |
| POST | `/api/cuenta/entrar` | Iniciar sesión |
| POST | `/api/cuenta/salir` | Cerrar sesión |
| GET | `/api/cuenta` | Consultar la cuenta de la sesión |
| GET | `/api/reservas/mias` | Listar reservas de la cuenta |
| GET, POST | `/api/admin/vuelos` | Listar o crear vuelos |
| PUT, DELETE | `/api/admin/vuelos/{id}` | Editar o eliminar un vuelo sin reservas |
| GET | `/api/admin/reservas` | Listar reservas para administración |

Ejecuta `.\gradlew.bat test` para comprobar las reglas de cupos y de asignación de reservas a la cuenta autenticada.

## CORS

El frontend integrado usa el mismo origen que la API. Para un frontend en otro origen, define `GD_CORS_ORIGENES` con los orígenes permitidos separados por comas, por ejemplo `http://localhost:5500,http://localhost:5173`. Incluye el protocolo y el puerto, sin rutas ni barra final. Una lista vacía mantiene bloqueadas las solicitudes de otros orígenes. Si usas sesiones desde otro origen compatible con la cookie, envía las peticiones con `credentials: "include"` y aplica el flujo CSRF descrito arriba.
