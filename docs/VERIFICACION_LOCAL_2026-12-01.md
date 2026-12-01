# Verificación local de Rincón Sur V4 — 1 dic 2026

## MySQL/Laragon y Spring Boot

- MySQL Community Server 8.4.3 inició en `localhost:3306` desde la instalación Laragon.
- Se creó el esquema `rinconsur` con `backend/database/01_create_database.sql`.
- `backend/mvnw.cmd spring-boot:run` inició Spring Boot 3.3.5 en `localhost:8080`; Hikari obtuvo conexión MySQL y JPA creó/actualizó `eventos`.
- `GET /api/health`: `200`, estado `OK`.
- CRUD HTTP verificado con registros temporales: `POST` creó; `GET` de lista y detalle encontró los datos; `PUT` guardó el cambio; `DELETE` respondió `204`; el siguiente `GET` respondió `404`.
- Verificación directa con el cliente MySQL: una fila temporal existía en `rinconsur.eventos` antes del borrado y el conteo quedó en cero después. No quedan datos de prueba.
- API externa Nager.Date: `GET https://nagerholidays.com/api/v4/Holidays/CL/2026` respondió 18 feriados; los campos `date`, `name`, `countryCode` y `holidayTypes` se recibieron, y los 18 resultados indicaron país `CL` y categoría `Public`.

## Compilaciones y pruebas automatizadas

- Android: `gradlew.bat :app:testDebugUnitTest --rerun-tasks` terminó con `BUILD SUCCESSFUL`. Gradle registró 37 pruebas, 0 fallas y 0 errores.
- Android: `gradlew.bat :app:testDebugUnitTest :app:assembleDebug` terminó con `BUILD SUCCESSFUL`.
- Backend: `mvnw.cmd clean verify` terminó con `BUILD SUCCESS`; 3 pruebas, 0 fallas y 0 errores, usando H2 en memoria aislada para tests.
- JaCoCo backend: 30/32 líneas cubiertas (93,75%); pasó el umbral configurado del 80%.
- Cobertura Android registrada en el informe existente: 130/1.120 líneas (11,61%). No alcanza la meta de 80% de cobertura de lógica.
- La prueba Android `ApiServicioHttpTest` valida Retrofit y sus verbos HTTP contra MockWebServer, no contra el servicio real desde la app instalada.

## Pendiente de comprobación en dispositivo

Se creó el AVD `Medium_Phone` con Android API 37.1. Android Studio indicó que Windows Hypervisor Platform no está habilitada; el inicio con aceleración de software no registró el dispositivo en ADB. No se cambió la configuración del sistema. Por eso no se instaló la APK ni se recorrió la interfaz en emulador. Para cerrar esa comprobación, habilita Hypervisor desde Windows y reinicia el equipo, o conecta un teléfono físico a la misma red, recompila con `RINCONSUR_API_BASE_URL` apuntando a la IP LAN del computador, instala y prueba los eventos desde la pantalla correspondiente.
