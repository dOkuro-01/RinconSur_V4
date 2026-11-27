# Arquitectura técnica — Rincón Sur V4

## Contexto

La app modela la coordinación de una fila virtual y la asignación de probadores en una tienda de vestuario. El cliente entra por QR y se asigna una cabina disponible; el trabajador administra cabinas, atenciones, alertas e informes. Se conservan las pantallas y funciones existentes de CameraX, ZXing, ubicación aproximada y almacenamiento Room.

## Capas Android

- `view/ui`: pantallas Compose y controles.
- `viewmodels`: estado observable y acciones de pantalla.
- `repository`: reglas de dominio y traducción de errores de servicios.
- `repository/data`: entidades y DAO Room para SQLite local.
- `network`: interfaces Retrofit separadas para el microservicio propio y la API externa.
- `camera`/`location`: acceso a funciones nativas del dispositivo.

El historial de turnos y los QR continúan usando Room. El panel de eventos remotos usa `EventosViewModel → EventosRepository → ApiServicio → Spring Boot → EventoRepository/JPA → H2`. La UI identifica los registros remotos y maneja carga, validación, errores HTTP 400/404 y actualización tras crear/editar/eliminar. Nager.Date usa su propio repositorio y no escribe en Room ni H2.

## Microservicio y almacenamiento

Spring Boot 3.3.5 expone `GET /api/health` y CRUD de `/api/eventos`. Se conservan la entidad `Evento` y H2; las solicitudes validan tipo/detalle y la actualización conserva la fecha original. H2 usa el archivo `jdbc:h2:file:./rincon-sur-api` y esquema JPA `update`.

El emulador se conecta a `10.0.2.2:8080`; para un teléfono se pasa `-PRINCONSUR_API_BASE_URL=http://<IP-LAN>:8080/` al compilar. Las credenciales H2 están vacías para esta configuración académica local; deben cambiarse antes de exponer el backend fuera de una red de evaluación.

## API externa

`ServicioFeriados` consulta Nager.Date v4: `GET https://nagerholidays.com/api/v4/Holidays/CL/{year}`. `FeriadosRepository` obtiene año actual y siguiente, filtra `countryCode=CL` y tipo `Public`, analiza fechas ISO y elige la más próxima. `FeriadosViewModel` expone carga, resultado, lista vacía y error. No transmite datos del dispositivo.

## Pruebas y cobertura

Android: JUnit 4, MockK, `kotlinx-coroutines-test`, MockWebServer y JaCoCo. Incluye pruebas de ViewModels, repositorios de servicios remotos, validaciones, reglas de fila y lectura QR. Reporte local: `app/build/reports/coverage/test/debug/`.

Backend: JUnit 5 y MockMvc con H2 en memoria aislada. La integración crea, consulta, actualiza, elimina, valida campos y comprueba 404. JaCoCo publica en `backend/target/site/jacoco/`.

## Firma release

`app/build.gradle.kts` busca `signing.properties` fuera del repositorio en `%USERPROFILE%\.rinconsur\` (o la ruta indicada por `RINCONSUR_SIGNING_PROPERTIES`). La llave JKS y sus secretos se mantienen localmente. La APK usa esta clave release si está configurada; no usa la clave debug.
