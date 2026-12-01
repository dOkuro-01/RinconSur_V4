# Propuesta de tablero Trello — Rincón Sur V4

Este documento es una propuesta para crear el tablero real. **No es un tablero creado ni evidencia de actividad en Trello.** Las tareas marcadas como implementadas describen cambios en código/documentación; el equipo deberá crear y mover las tarjetas en su tablero.

## Columnas propuestas

1. Pendiente
2. En curso
3. En revisión
4. Listo

## Tareas implementadas en el proyecto

- Completar CRUD de eventos Spring Boot con validación y códigos HTTP.
- Conectar Retrofit y pantalla de gestión CRUD a Spring Boot/MySQL, separado de Room.
- Consultar feriados de Chile desde Nager.Date con estados de carga y error.
- Habilitar edición/eliminación de atenciones cerradas, preservando turnos en curso.
- Añadir pruebas unitarias de ViewModels, repositorios, Retrofit, lógica y validaciones.
- Configurar JaCoCo y firma release con JKS privado.
- Actualizar README y documentación técnica.

## Tareas pendientes de comprobación

- Ejecutar y revisar pruebas Android y Spring Boot y anotar resultados reales.
- Revisar reportes JaCoCo y registrar porcentajes medidos.
- Levantar MySQL en Laragon, Spring Boot y verificar CRUD/persistencia después de reiniciarlo.
- Conectar emulador/teléfono Android y completar CRUD desde la interfaz.
- Probar Nager.Date en app online y sin conexión.
- Instalar APK release en el dispositivo de defensa y recorrer flujos originales.
- Respaldar de forma segura la llave JKS y sus credenciales.
- Crear tablero Trello, asignar responsables/fechas y adjuntar solo evidencia auténtica.

## Distribución sugerida, por confirmar

- **David Fuentes:** backend CRUD/MySQL, configuración release e integración.
- **Krishna Aranguiz:** Android UI, pruebas de cámara/ubicación y recorrido manual.
- **Ambos:** pruebas unitarias y end-to-end, revisión de persistencia, documentación y defensa.

La distribución es sugerida, no un registro de trabajo realizado. Ajustarla en el tablero con el acuerdo del equipo.
