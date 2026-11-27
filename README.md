# Rincón Sur V4

Aplicación Android para organizar la fila virtual y la atención de probadores de una tienda de vestuario. Resuelve el problema de asignar cabinas y coordinar solicitudes de clientes y trabajadores, con escaneo QR, registro de atenciones, alertas y reportes. Proyecto académico DSY1105; los datos de acceso de demostración no deben usarse en producción.

## Integrantes

- David Fuentes
- Krishna Aranguiz

## Funcionalidades

### Cliente

- Lee QR de sucursales admitidas con CameraX y ZXing dentro de la aplicación.
- Guarda historial QR local, lo filtra y lo consulta.
- Puede solicitar ubicación aproximada y guardarla localmente si concede el permiso.
- Solicita turno y recibe asignación automática de probador; consulta espera y alertas.

### Trabajador

- Administra probadores libres, ocupados o en revisión; turnos, atenciones, alertas, colación y horario de fila.
- Consulta reportes por sucursal.
- Modifica y elimina registros QR y atenciones cerradas. Atenciones en curso quedan protegidas.
- Administra registros de eventos en el microservicio remoto con operaciones CRUD. Esta lista viene de Spring Boot/H2 y es independiente de Room/SQLite.
- Consulta el próximo feriado público de Chile desde la API externa Nager.Date. Si el servicio externo no responde, la aplicación informa el error y conserva sus funciones locales.

Acceso de demostración: usuario `trabajador`, contraseña `1234`. La autenticación es local de demostración, no es segura para producción.

## Tecnologías y arquitectura

- Android: Kotlin, Jetpack Compose, Material 3, Navigation Compose, CameraX, ZXing Core, LocationManager.
- Arquitectura Android: MVVM → repositorios → DAO Room/SQLite para operación local. Retrofit se usa por separado para microservicio y API externa.
- Backend: Java 17, Spring Boot 3.3.5, Spring Web, Spring Data JPA, Bean Validation y base H2 persistente en archivo.
- Pruebas: JUnit 4/JUnit 5, MockK, MockWebServer y JaCoCo.
- GitHub: [dOkuro-01/RinconSur_V4](https://github.com/dOkuro-01/RinconSur_V4). La propuesta para tablero Trello está en `docs/TRELLO_PROPUESTA.md`; todavía no es evidencia de un tablero real.

## Microservicio Spring Boot: API CRUD

Base URL por defecto para emulador Android: `http://10.0.2.2:8080/`.

| Método | Ruta | Operación | Respuesta |
| --- | --- | --- | --- |
| `GET` | `/api/health` | Comprueba conexión | `200` con estado y nombre del servicio |
| `GET` | `/api/eventos` | Lista registros | `200` con lista JSON |
| `GET` | `/api/eventos/{id}` | Consulta un registro | `200` o `404` |
| `POST` | `/api/eventos` | Crea un registro | `201` y encabezado `Location` |
| `PUT` | `/api/eventos/{id}` | Actualiza tipo y detalle | `200`, `400` por validación o `404` |
| `DELETE` | `/api/eventos/{id}` | Elimina registro | `204` o `404` |

Cuerpo para crear o actualizar:

```json
{"tipo":"AYUDA","detalle":"Sucursal Plaza Norte"}
```

`tipo` debe tener entre 1 y 80 caracteres; `detalle`, entre 1 y 500. H2 persiste los eventos en `backend/rincon-sur-api.mv.db` (la ruta se resuelve desde el directorio de ejecución). La app presenta estados de carga, validación, error HTTP y pérdida de conexión. Las operaciones locales Room no se redirigen ni se copian automáticamente a H2.

## API externa

Reportes solicita los feriados de Chile a Nager.Date mediante `GET https://nagerholidays.com/api/v4/Holidays/CL/{year}`. Revisa el año actual y el siguiente, filtra la categoría `Public` y muestra la fecha más próxima. No transmite RUT, QR ni coordenadas. Referencia: [documentación REST oficial Nager.Date](https://github.com/nager/Nager.Date/blob/main/doc/examples/rest-api.md).

## Requisitos previos

- Android Studio, JDK 17 y Android SDK 35.
- Dispositivo/emulador Android API 26 o superior.
- Maven 3.9 o compatible para el backend.
- Internet para descargar dependencias de Gradle/Maven y consultar Nager.Date.

## Ejecutar Android

1. Abre la raíz `RinconSur_V4` en Android Studio y espera Gradle Sync.
2. Para emulador, conserva `10.0.2.2`. Para teléfono físico, configura la IP LAN del computador al compilar:

   ```powershell
   .\gradlew.bat -PRINCONSUR_API_BASE_URL=http://192.168.1.20:8080/ :app:assembleDebug
   ```

   Reemplaza la IP de ejemplo por la dirección real del computador; ambos deben estar en la misma red y el firewall debe permitir el puerto 8080.
3. Inicia Spring Boot (siguiente sección) para usar las funciones CRUD remotas. El microservicio es necesario para consultar y administrar eventos del servidor; las funciones Room/SQLite son almacenamiento local independiente y no sustituyen esos endpoints.
4. Ejecuta `app` desde Android Studio. Cámara y ubicación se solicitan al usar esas funciones.

## Ejecutar Spring Boot

Desde la carpeta `backend/`:

```powershell
mvn test
mvn spring-boot:run
```

El servicio escucha en puerto 8080 y conserva datos en H2. Comprueba `http://localhost:8080/api/health`. Maven genera el reporte JaCoCo en `backend/target/site/jacoco/index.html` al ejecutar `mvn test`.

Para un CRUD manual desde PowerShell:

```powershell
$evento = Invoke-RestMethod -Method Post -Uri http://localhost:8080/api/eventos -ContentType 'application/json' -Body '{"tipo":"DEMO","detalle":"Prueba CRUD"}'
Invoke-RestMethod -Uri "http://localhost:8080/api/eventos/$($evento.id)"
Invoke-RestMethod -Method Put -Uri "http://localhost:8080/api/eventos/$($evento.id)" -ContentType 'application/json' -Body '{"tipo":"DEMO","detalle":"Actualizado"}'
Invoke-RestMethod -Method Delete -Uri "http://localhost:8080/api/eventos/$($evento.id)"
```

## Pruebas y cobertura

Desde la raíz del proyecto:

```powershell
.\gradlew.bat clean :app:testDebugUnitTest
.\gradlew.bat :app:createDebugUnitTestCoverageReport
```

El reporte HTML/XML Android queda en `app/build/reports/coverage/test/debug/`. Incluye pruebas de lógica, validaciones, repositorios, ViewModels, respuestas HTTP simuladas, filtros Nager.Date y QR.

Desde `backend/`, `mvn test` ejecuta pruebas MockMvc CRUD contra H2 en memoria aislada para pruebas; el servicio real usa la H2 en archivo. Reporte JaCoCo: `backend/target/site/jacoco/index.html`. Los porcentajes solo deben citarse desde esos reportes, no estimarse.

Última verificación local: 31 pruebas Android y 3 pruebas backend pasaron, sin fallas. El reporte Android registró 207/2.646 líneas (7,82%) para el módulo completo, que incluye interfaz Compose, modelos y código generado; por tanto, todavía no alcanza el objetivo de 80% para la lógica de negocio. El reporte backend registró 30/32 líneas (93,75%). Reportes locales generados: `app/build/reports/coverage/test/debug/index.html` y `backend/target/site/jacoco/index.html`.

## APK release firmada

Gradle lee la clave fuera del repositorio, por defecto desde `%USERPROFILE%\.rinconsur\signing.properties`; la llave debe estar en una ruta privada fuera de OneDrive/Git. La configuración no incluye contraseñas en el código. Si aún no tienes llave, crea una con `keytool` y escribe sus datos en ese archivo local:

```powershell
keytool -genkeypair -alias rinconsur-release -keyalg RSA -keysize 3072 -validity 10000 -storetype JKS -keystore "$env:USERPROFILE\.rinconsur\rinconsur-release.jks"
```

El archivo de propiedades local debe contener las claves `storeFile`, `storePassword`, `keyAlias` y `keyPassword`. Protégelo y no lo subas. Para usar otra ubicación, define la propiedad Gradle `RINCONSUR_SIGNING_PROPERTIES` apuntando a ese archivo.

Genera y verifica la APK:

```powershell
.\gradlew.bat :app:assembleRelease
apksigner verify --print-certs .\app\build\outputs\apk\release\app-release.apk
adb install -r .\app\build\outputs\apk\release\app-release.apk
```

APK resultante: `app/build/outputs/apk/release/app-release.apk`. La copia preparada para entrega está en `entrega/RinconSur-V4-release.apk`, con hash en `entrega/SHA256SUMS.txt`. Guarda una copia segura de la llave y sus contraseñas: futuras actualizaciones deben firmarse con la misma llave. La llave local de evaluación no se incluye en GitHub.

## GitHub y planificación

El repositorio existente y su historial Git se conservan. `.gitignore` excluye archivos locales, builds, APK y llaves. Revisa `git status` antes de cada commit. El [tablero Trello real del equipo](https://trello.com/b/qaFdIwiQ/rincon-sur-evaluacion-2) contiene las tareas y su estado; `docs/TRELLO_PROPUESTA.md` documenta una distribución sugerida, no evidencia de asignación. El historial Git registra commits de David Fuentes y Krishna Aranguiz. La evidencia visual de Trello debe adjuntarse desde el tablero por el equipo.

## Documentación de pruebas

`docs/PRUEBAS_V4.md` contiene una pauta manual para cámara, ubicación, flujos Room, CRUD remoto, API externa, H2 y firma. Una compilación verde no sustituye la verificación en el dispositivo que se usará en la defensa.
