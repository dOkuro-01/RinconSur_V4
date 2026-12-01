# Preparación de entrega EFT — Rincón Sur V4

## Artefactos

- APK firmado: `entrega/RinconSur-V4-release.apk`
- SHA-256: `entrega/SHA256SUMS.txt`
- Instrucciones breves: `entrega/LEEME.txt`
- Tamaño del APK: 13.3 MiB
- Aplicación: `cl.duoc.rinconsur`, versión 4.2 (versionCode 8)
- Firma comprobada: `apksigner verify --verbose --print-certs`; certificado RSA de 3072 bits, APK Signature Scheme v2.

## Estado comprobado

- `:app:assembleRelease`: BUILD SUCCESSFUL.
- La APK resultante se verificó criptográficamente después de compilarse y copiarse a `entrega/`.
- El dispositivo de defensa no estaba conectado a ADB (`adb devices -l` no mostró dispositivos). Por ello falta instalarla y recorrerla en el dispositivo/emulador de entrega.
- El APK necesita el backend Spring Boot y MySQL/Laragon para sus funciones remotas CRUD. El backend se inicia desde `backend/` con `.\mvnw.cmd spring-boot:run`; MySQL conserva los datos del esquema `rinconsur`. Para teléfono real, recompila configurando `RINCONSUR_API_BASE_URL` con una dirección accesible desde ese teléfono. La URL predeterminada `10.0.2.2` corresponde al emulador Android.
- La API externa de feriados Nager.Date necesita Internet.

## Firma y seguridad

El release se firmó con el keystore local `rinconsur-release.jks`, guardado fuera del repositorio. Ni el keystore ni `signing.properties` forman parte de esta entrega ni deben publicarse. Conserva ambos de forma segura: una actualización de esta app debe firmarse con la misma llave para instalarse sobre la versión previa.

## Documentos requeridos

El README documenta integrantes declarados, CRUD y endpoints, API externa, configuración MySQL/Laragon y arranque de Android/backend. El historial Git del repositorio registra commits de los dos integrantes indicados. El tablero de Trello del equipo está en https://trello.com/b/qaFdIwiQ/rincon-sur-evaluacion-2. Adjunta a la entrega académica una captura auténtica del tablero desde Trello; este proyecto no inventa capturas ni actividad.
