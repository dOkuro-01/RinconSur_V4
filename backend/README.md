# Rincón Sur API (Spring Boot + MySQL)

Microservicio para administrar los eventos remotos que consume la app Android mediante Retrofit. Android se conecta por HTTP a este servicio; solo Spring Boot se conecta a MySQL.

## Estructura

```text
src/main/java/cl/duoc/rinconsur/
├── api/          # Controller y DTO de entrada
├── service/      # Lógica de negocio
├── repository/   # Spring Data JPA
└── model/        # Entidades persistidas
src/main/resources/application.properties
database/01_create_database.sql
```

## Requisitos

- JDK 17
- Conexión a Internet en el primer uso (Maven Wrapper descargará Maven 3.10.2)
- MySQL 8.x en Laragon

## Preparar Laragon

1. Inicia **MySQL** desde Laragon.
2. Abre HeidiSQL desde Laragon, conéctate usando el usuario y clave configurados en tu instalación y ejecuta `database/01_create_database.sql`.
3. Por defecto Spring Boot intenta conectarse a `jdbc:mysql://localhost:3306/rinconsur` como `root` sin clave, configuración local usual de Laragon. Si tu instalación usa credenciales distintas, configúralas en la terminal antes de ejecutar:

   ```powershell
   $env:DB_USERNAME = 'usuario_local'
   $env:DB_PASSWORD = 'clave_local'
   # Opcional si MySQL usa otro host, puerto o esquema:
   $env:DB_URL = 'jdbc:mysql://localhost:3306/rinconsur?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC'
   ```

No escribas credenciales privadas en Git ni en archivos compartidos. La tabla `eventos` se crea/actualiza con JPA al iniciar Spring Boot.

## Ejecutar y probar

En una terminal de VS Code abierta en `backend/`:

```powershell
.\mvnw.cmd test
.\mvnw.cmd spring-boot:run
```

`.\mvnw.cmd test` utiliza H2 en memoria para pruebas y no necesita conectarse a MySQL. El servicio ejecutado normalmente usa MySQL. Health check: `http://localhost:8080/api/health`.

## Contrato HTTP

| Método | Ruta | Resultado |
| --- | --- | --- |
| GET | `/api/health` | Estado del servicio |
| GET | `/api/eventos` | Lista eventos |
| GET | `/api/eventos/{id}` | Consulta evento, 404 si no existe |
| POST | `/api/eventos` | Crea evento, responde 201 |
| PUT | `/api/eventos/{id}` | Actualiza evento, 404 si no existe |
| DELETE | `/api/eventos/{id}` | Elimina, responde 204 o 404 |

El DTO recibe `{"tipo":"AYUDA","detalle":"Sucursal"}`. Los límites y errores de validación están definidos por `EventoRequest`.

## Retrofit desde Android

- Emulador Android: `http://10.0.2.2:8080/` (el emulador redirige esta dirección al host).
- Teléfono en la misma red: recompila la app con la IP LAN del computador, por ejemplo `-PRINCONSUR_API_BASE_URL=http://192.168.1.20:8080/`, y permite el puerto 8080 en el firewall de Windows.
- La URL se configura en `app/build.gradle.kts`; Retrofit y las operaciones remotas se encuentran en `app/src/main/java/cl/duoc/rinconsur/network/RegistroApi.kt` y `repository/EventosRepository.kt`.

Room/SQLite permanece local y separado: no se sincroniza automáticamente con la tabla MySQL.
