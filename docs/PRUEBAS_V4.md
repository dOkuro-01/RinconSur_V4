# Rincón Sur V4 · Guía de pruebas para defensa y GitHub

**Estado:** pruebas automatizadas y CRUD contra MySQL/Laragon comprobados el 1 dic 2026. El recorrido de la aplicación en teléfono/emulador aún debe evidenciarse por el equipo. No registrar aprobaciones no comprobadas.

## 1) Compilación

En la carpeta raíz `RinconSur_V4` ejecutar:

```powershell
.\gradlew.bat clean testDebugUnitTest assembleDebug
```

Anotar resultado real: `BUILD SUCCESSFUL`, o copiar error con número de línea.

Generar cobertura Android:

```powershell
.\gradlew.bat :app:createDebugUnitTestCoverageReport
```

Abrir `app/build/reports/coverage/test/debug/index.html` y registrar el porcentaje desde el informe.

## 2) Pruebas del recurso nativo 1: CameraX

- [ ] La cámara abre dentro de la pantalla Rincón Sur y solicita permiso Android `CAMERA`.
- [ ] Al denegar permiso, la aplicación permanece abierta y permite volver a solicitarlo.
- [ ] El escáner reconoce el **QR físico** `QR_V4_PlazaNorte_Falabella_Hombre.png` sin presionar botón de fotografía.
- [ ] Se muestran *Mall Plaza Norte*, *Falabella*, *Hombre*, *Plaza Norte*.
- [ ] Con `QR_V4_LaFlorida_TiendaDemo_Mujer.png` cambian automáticamente sucursal y sección.
- [ ] Con un QR externo sin prefijo `RINCONSUR` muestra advertencia y no registra una sucursal falsa.
- [ ] La cámara deja de analizar al cambiar de pantalla; se puede volver a abrir sin error.

## 3) Pruebas del recurso nativo 2: ubicación

- [ ] Después del QR, el botón `Obtener ubicación actual (opcional)` solicita permiso aproximado.
- [ ] Si se concede y el proveedor está disponible, se muestran coordenadas.
- [ ] Si se deniega, se informa el motivo y **se puede guardar el QR** igualmente.
- [ ] El historial muestra latitud/longitud del QR guardado, o `No registradas`.

## 4) Datos, MVVM y formularios

- [ ] Guardar un QR en SQLite y confirmar que aparece en Historial.
- [ ] Buscar por tienda y sección: resultado entregado por DAO.
- [ ] Como trabajador (`trabajador` / `1234`), editar la sección y confirmar el cambio.
- [ ] Como trabajador, eliminar un registro (probar primero **cancelar** eliminación).
- [ ] Cerrar y volver a abrir la app; comprobar que registros restantes se conservan.
- [ ] En historial de probadores, modificar probador/horarios/estado de una atención cerrada y eliminar otra; comprobar que no se ofrezcan acciones para turnos activos/en espera.
- [ ] Introducir RUT ficticio inválido y observar mensaje de validación.
- [ ] Introducir RUT ficticio válido, solicitar turno y comprobar asignación automática o fila virtual.
- [ ] Liberar una cabina desde Trabajador y comprobar que la fila se actualiza.
- [ ] Ver las animaciones de navegación y cambios de formulario.
- [ ] Mostrar carpetas `camera`, `location`, `view`, `viewmodels`, `repository`, `data`.

## 5) APIs, MySQL/Laragon y release

- [x] Iniciar `backend/` con `.\mvnw.cmd spring-boot:run`; confirmar `GET /api/health`.
- [x] Iniciar MySQL desde Laragon, crear el esquema `rinconsur` e iniciar Spring Boot.
- [x] Probar `GET`, `POST`, `PUT` y `DELETE /api/eventos`; confirmar el registro directamente en MySQL mientras existe y verificar su eliminación. Para comprobar persistencia después de reiniciar, repetir la prueba manual.
- [ ] Desde Perfil del trabajador, crear/listar/modificar/eliminar un evento remoto y comprobar que no cambian los datos de Room.
- [ ] Desconectar backend, comprobar el mensaje de error, volver a iniciarlo y actualizar lista.
- [ ] Consultar Nager.Date desde Reportes con y sin conexión.
- [ ] Ejecutar `.\mvnw.cmd test` en backend y abrir `backend/target/site/jacoco/index.html`.
- [ ] Ejecutar `apksigner verify --print-certs` y `adb install -r` sobre la APK release firmada con JKS privado.

Resultados reproducibles de esta sesión local: `docs/VERIFICACION_LOCAL_2026-12-01.md`. Las pruebas automatizadas Retrofit apuntan a MockWebServer; la conexión Android al backend real desde un emulador sigue pendiente porque Windows Hypervisor Platform no está habilitada. También se puede verificar con un teléfono físico en la misma red, usando la IP LAN del computador.

## 6) Checklist de entrega

- [ ] README con integrantes reales y número de equipo.
- [ ] Proyecto compilado sin errores y probado en teléfono real.
- [ ] Repositorio público con `.gitignore` y commits auténticos y descriptivos.
- [ ] Tablero de Trello (o equivalente) con planificación compartida.
- [ ] Evidencia de pruebas reales en la defensa (no afirmar que un QR simulado es escaneo).
- [ ] Entrega en GitHub y AVA antes del plazo.

## Posibles limitaciones conocidas

- La app conserva datos **localmente**. No hay sincronización entre dispositivos.
- La ubicación aproximada puede no estar disponible con GPS o proveedor de red desactivado.
- La app soporta sucursales reconocidas por `ProcesadorQr`; códigos de otras cadenas no ingresan al sistema.
- La cuenta de trabajador de prueba no ofrece seguridad de producción.
