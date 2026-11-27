package cl.duoc.rinconsur.view.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import cl.duoc.rinconsur.repository.models.*
import cl.duoc.rinconsur.view.utils.*
import cl.duoc.rinconsur.view.theme.*
import cl.duoc.rinconsur.viewmodels.EstadoGeneral
import cl.duoc.rinconsur.viewmodels.ProbadoresViewModel
import cl.duoc.rinconsur.viewmodels.FormulariosViewModel
import cl.duoc.rinconsur.viewmodels.EventosViewModel
import cl.duoc.rinconsur.viewmodels.FeriadosViewModel
import cl.duoc.rinconsur.view.utils.EstadoProbadorAnimado
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter
import java.util.Locale

@Composable
fun TrabajadorInicioScreen(vm: ProbadoresViewModel, estado: EstadoGeneral,
                           verAlertas: () -> Unit, verReportes: () -> Unit) {
    val cabinas = estado.cabinasEn(vm.sucursal)
    val alertas = estado.alertasEn(vm.sucursal)
    val hoy = LocalDate.now().atStartOfDay(ZoneId.systemDefault()).toInstant().toEpochMilli()
    val atencionesHoy = estado.turnosEn(vm.sucursal).count { (it.ingreso ?: 0L) >= hoy }
    Contenido {
        Text("Inicio · Resumen", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
        SelectorSucursal(vm.sucursal, vm::cambiarSucursal)
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Contador("Libres", "${cabinas.count { it.estado == "LIBRE" }}", VerdeLibre, Modifier.weight(1f))
            Contador("Ocupados", "${cabinas.count { it.estado == "OCUPADO" }}", RojoOcupado, Modifier.weight(1f))
        }
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Contador("Revisión", "${cabinas.count { it.estado == "REVISION" }}", NaranjaRevision, Modifier.weight(1f))
            Contador("Hoy", "$atencionesHoy", AzulRincon, Modifier.weight(1f))
        }
        Panel("Alertas que requieren atención") {
            if (alertas.isEmpty()) Etiqueta("✓ No tienes alertas pendientes.")
            alertas.take(3).forEach { alerta ->
                Text("⚠ ${alerta.texto}")
                if (alerta.cabina != null) Boton("Liberar probador ${alerta.cabina}",
                    { vm.gestionar(alerta.cabina, "LIBRE") }, secundario = true)
                HorizontalDivider()
            }
            Boton("Ver todas las notificaciones (${alertas.size})", verAlertas, secundario = true)
        }
        Panel("Fila virtual") {
            Text("En espera: ${estado.turnosEn(vm.sucursal).count { it.estado == "ESPERA" }}")
            Text("Admisión: ${if (estado.config(vm.sucursal).abierta) "Abierta" else "Cerrada"}")
            Boton("Consultar reportes", verReportes, secundario = true)
        }
    }
}

@Composable
fun TrabajadorProbadoresScreen(vm: ProbadoresViewModel, estado: EstadoGeneral) {
    val cabinas = estado.cabinasEn(vm.sucursal)
    var detalle by remember { mutableStateOf<Int?>(null) }
    val cabinaSeleccionada = cabinas.firstOrNull { it.numero == detalle }
    Contenido {
        if (cabinaSeleccionada == null) {
            Text("Probadores", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
            SelectorSucursal(vm.sucursal, vm::cambiarSucursal)
            Etiqueta("Verde: libre · Rojo: ocupado · Naranja: revisión")
            cabinas.forEach { cabina ->
                Panel {
                    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                        Column(Modifier.weight(1f)) {
                            Text("Probador ${cabina.numero.toString().padStart(2, '0')}", fontWeight = FontWeight.Bold)
                            EstadoProbadorAnimado(cabina.estado)
                            if (cabina.inicio != null) {
                                val transcurrido = (estado.ahora - cabina.inicio).coerceAtLeast(0L)
                                Etiqueta("En uso: ${transcurrido / MINUTO} min")
                                Etiqueta("Restante: ${(MAX_MINUTOS * MINUTO - transcurrido).coerceAtLeast(0L) / MINUTO} min")
                            }
                        }
                        TextButton(onClick = { detalle = cabina.numero }) { Text("Detalle") }
                    }
                }
            }
        } else {
            TextButton(onClick = { detalle = null }) { Text("← Volver a probadores") }
            Panel("Detalle · Probador ${cabinaSeleccionada.numero}") {
                EstadoProbadorAnimado(cabinaSeleccionada.estado)
                if (cabinaSeleccionada.inicio != null) {
                    val segundos = ((estado.ahora - cabinaSeleccionada.inicio) / 1000).coerceAtLeast(0L)
                    Text("Tiempo utilizado: ${segundos / 60}:${(segundos % 60).toString().padStart(2, '0')}")
                    Text("Tiempo restante: ${(MAX_MINUTOS * 60 - segundos).coerceAtLeast(0L) / 60} minutos")
                }
                if (cabinaSeleccionada.estado == "LIBRE") {
                    Boton("Marcar como ocupado", { vm.gestionar(cabinaSeleccionada.numero, "OCUPADO") })
                    Boton("Poner en revisión", { vm.gestionar(cabinaSeleccionada.numero, "REVISION") }, secundario = true)
                } else {
                    Boton("Liberar manualmente", { vm.gestionar(cabinaSeleccionada.numero, "LIBRE") }, peligro = true)
                    if (cabinaSeleccionada.estado == "OCUPADO") {
                        Boton("Simular minuto 10 para presentación", { vm.simular(cabinaSeleccionada.numero, 10) }, secundario = true)
                        Boton("Simular minuto 12 para presentación", { vm.simular(cabinaSeleccionada.numero, 12) }, secundario = true)
                    }
                }
            }
            Panel("Historial del probador") {
                val historial = estado.turnosEn(vm.sucursal).filter { it.cabina == detalle }.asReversed()
                if (historial.isEmpty()) Etiqueta("Aún sin atenciones.")
                historial.take(15).forEach { t ->
                    Text("#${t.id} · ${t.estado}")
                    Etiqueta("${t.ingreso?.let(::fechaHora) ?: "—"} — ${t.salida?.let(::fechaHora) ?: "En curso"}")
                    if (t.estado in listOf("FINALIZADO", "CANCELADO")) AccionesAtencion(t, vm)
                    HorizontalDivider()
                }
            }
        }
    }
}

@Composable
fun TrabajadorAtencionesScreen(vm: ProbadoresViewModel, estado: EstadoGeneral) {
    val historial = estado.turnosEn(vm.sucursal).filter { it.ingreso != null }.asReversed()
    Contenido {
        Text("Atenciones", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
        SelectorSucursal(vm.sucursal, vm::cambiarSucursal)
        Panel("Historial de ingresos y salidas") {
            if (historial.isEmpty()) Etiqueta("Aún no hay atenciones registradas.")
            historial.forEach { t ->
                Text("Atención #${t.id} · Probador ${t.cabina}", fontWeight = FontWeight.Bold)
                Etiqueta("Ingreso: ${t.ingreso?.let(::fechaHora)}")
                Etiqueta("Salida: ${t.salida?.let(::fechaHora) ?: "En curso"}")
                Etiqueta("Duración: ${if (t.salida != null && t.ingreso != null) "${(t.salida - t.ingreso) / MINUTO} minutos" else "En curso"}")
                if (t.estado in listOf("FINALIZADO", "CANCELADO")) AccionesAtencion(t, vm)
                HorizontalDivider()
            }
        }
    }
}

private val formatoFechaEdicion = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm", Locale("es", "CL"))

private fun fechaHoraEditable(valor: Long?): String = valor?.let {
    java.time.Instant.ofEpochMilli(it).atZone(ZoneId.systemDefault()).format(formatoFechaEdicion)
} ?: ""

private fun convertirFechaEditable(valor: String): Long? = try {
    LocalDateTime.parse(valor.trim(), formatoFechaEdicion).atZone(ZoneId.systemDefault()).toInstant().toEpochMilli()
} catch (_: Exception) { null }

@Composable
private fun AccionesAtencion(turno: Turno, vm: ProbadoresViewModel) {
    var editar by remember(turno.id) { mutableStateOf(false) }
    var confirmarEliminar by remember(turno.id) { mutableStateOf(false) }
    var numeroCabina by remember(turno.id) { mutableStateOf((turno.cabina ?: 1).toString()) }
    var ingreso by remember(turno.id) { mutableStateOf(fechaHoraEditable(turno.ingreso)) }
    var salida by remember(turno.id) { mutableStateOf(fechaHoraEditable(turno.salida)) }
    var estadoRegistro by remember(turno.id) { mutableStateOf(turno.estado) }

    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        OutlinedButton(onClick = { editar = true }, modifier = Modifier.weight(1f)) { Text("Modificar") }
        OutlinedButton(onClick = { confirmarEliminar = true }, modifier = Modifier.weight(1f)) { Text("Eliminar") }
    }
    if (editar) AlertDialog(
        onDismissRequest = { editar = false },
        title = { Text("Modificar atención #${turno.id}") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Etiqueta("Fecha y hora: dd/MM/aaaa HH:mm")
                OutlinedTextField(numeroCabina, { numeroCabina = it.filter(Char::isDigit) },
                    label = { Text("N.º probador (1-10)") }, singleLine = true)
                OutlinedTextField(ingreso, { ingreso = it }, label = { Text("Ingreso") }, singleLine = true)
                OutlinedTextField(salida, { salida = it }, label = { Text("Salida") }, singleLine = true)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf("FINALIZADO", "CANCELADO").forEach { opcion ->
                        FilterChip(selected = estadoRegistro == opcion, onClick = { estadoRegistro = opcion },
                            label = { Text(opcion) })
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = {
                val cabina = numeroCabina.toIntOrNull()
                val inicio = convertirFechaEditable(ingreso)
                val fin = convertirFechaEditable(salida)
                if (cabina != null && inicio != null && fin != null && cabina in 1..10 && fin >= inicio) {
                    vm.modificarAtencion(turno.id, cabina, inicio, fin, estadoRegistro)
                    editar = false
                } else vm.informar("Revisa probador (1-10) y fechas válidas en formato dd/MM/aaaa HH:mm.")
            }) { Text("Guardar") }
        },
        dismissButton = { TextButton(onClick = { editar = false }) { Text("Cancelar") } }
    )
    if (confirmarEliminar) AlertDialog(
        onDismissRequest = { confirmarEliminar = false },
        title = { Text("Eliminar atención #${turno.id}") },
        text = { Text("Se eliminará la atención cerrada y sus alertas asociadas.") },
        confirmButton = {
            TextButton(onClick = { vm.eliminarAtencion(turno.id); confirmarEliminar = false }) { Text("Eliminar") }
        },
        dismissButton = { TextButton(onClick = { confirmarEliminar = false }) { Text("Conservar") } }
    )
}

@Composable
fun TrabajadorReportesScreen(vm: ProbadoresViewModel, estado: EstadoGeneral, feriados: FeriadosViewModel) {
    val feriadoState by feriados.uiState.collectAsState()
    val hoy = LocalDate.now().atStartOfDay(ZoneId.systemDefault()).toInstant().toEpochMilli()
    val atenciones = estado.turnosEn(vm.sucursal).filter { (it.ingreso ?: 0L) >= hoy }
    val terminadas = atenciones.filter { it.salida != null && it.ingreso != null }
    val duracion = if (terminadas.isEmpty()) 0L else terminadas.map { (it.salida!! - it.ingreso!!) / MINUTO }.average().toLong()
    val cantidades = (9..21).associateWith { h -> atenciones.count { t ->
        t.ingreso?.let { Instant.ofEpochMilli(it).atZone(ZoneId.systemDefault()).hour == h } == true
    } }
    Contenido {
        Text("Reportes del turno", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
        SelectorSucursal(vm.sucursal, vm::cambiarSucursal)
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Contador("Atenciones", "${atenciones.size}", Petroleo, Modifier.weight(1f))
            Contador("Tiempo medio", "$duracion min", AzulRincon, Modifier.weight(1f))
        }
        Panel("Horas peak · atenciones por hora") {
            Etiqueta("Gráfico con registros de esta base de datos local.")
            Row(Modifier.fillMaxWidth().height(190.dp).horizontalScroll(rememberScrollState()),
                verticalAlignment = Alignment.Bottom, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                cantidades.forEach { (hora, total) ->
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("$total", style = MaterialTheme.typography.labelSmall)
                        Box(Modifier.width(22.dp).height((12 + total * 22).coerceAtMost(140).dp)
                            .background(Petroleo, RoundedCornerShape(topStart = 4.dp, topEnd = 4.dp)))
                        Text("${hora}h", style = MaterialTheme.typography.labelSmall)
                    }
                }
            }
            val peak = cantidades.maxByOrNull { it.value }
            Etiqueta(if (peak == null || peak.value == 0) "No hay datos para calcular una hora peak." else "Hora peak: ${peak.key}:00 · ${peak.value} atenciones")
        }
        Panel("Feriados de Chile · API externa") {
            Etiqueta("Consulta Nager.Date para apoyar la planificación. No se envían datos del dispositivo.")
            Boton("Consultar próximo feriado", { feriados.consultarProximo() }, secundario = true,
                habilitado = !feriadoState.cargando)
            when {
                feriadoState.cargando -> Etiqueta("Consultando calendario nacional…")
                feriadoState.proximo != null -> {
                    val feriado = feriadoState.proximo!!
                    val fecha = runCatching { LocalDate.parse(feriado.date) }.getOrNull()
                    Text(feriado.name, fontWeight = FontWeight.Bold)
                    Etiqueta(fecha?.format(java.time.format.DateTimeFormatter.ofPattern("dd/MM/yyyy")) ?: feriado.date)
                    Etiqueta(if (feriado.nationalHoliday) "Feriado nacional" else "Feriado regional")
                }
                feriadoState.error != null -> Etiqueta(feriadoState.error!!)
            }
        }
        Etiqueta("No se registran compras ni prendas, porque no son parte de este MVP.")
    }
}

@Composable
fun TrabajadorAlertasScreen(vm: ProbadoresViewModel, estado: EstadoGeneral) {
    val alertas = estado.alertas.filter { it.sucursal == vm.sucursal }
    Contenido {
        Text("Notificaciones", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
        SelectorSucursal(vm.sucursal, vm::cambiarSucursal)
        Panel("Avisos de esta sucursal") {
            if (alertas.isEmpty()) Etiqueta("No hay notificaciones aún.")
            alertas.forEach { a ->
                Text("${if (a.resuelta) "✓" else "⚠"} ${a.tipo}", fontWeight = FontWeight.Bold,
                    color = if (a.resuelta) VerdeLibre else NaranjaRevision)
                Text(a.texto)
                Etiqueta("${fechaHora(a.creada)} · ${if (a.resuelta) "Atendida" else "Pendiente"}")
                if (!a.resuelta) {
                    Boton("Marcar atendida", { vm.resolver(a.id) }, secundario = true)
                    if (a.cabina != null) Boton("Liberar probador ${a.cabina}", { vm.gestionar(a.cabina, "LIBRE") }, peligro = true)
                }
                HorizontalDivider()
            }
        }
    }
}

@Composable
fun TrabajadorPerfilScreen(vm: ProbadoresViewModel, formularios: FormulariosViewModel, estado: EstadoGeneral,
                           eventos: EventosViewModel,
                           verReportes: () -> Unit, verHistorialQr: () -> Unit, salir: () -> Unit) {
    val formulario by formularios.uiState.collectAsState()
    val config = estado.config(vm.sucursal)
    Contenido {
        Text("Perfil y configuración", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
        Panel("Trabajador") {
            Text("Usuario: ${vm.trabajador}")
            SelectorSucursal(vm.sucursal, vm::cambiarSucursal)
            Boton("Ver reporte del turno", verReportes, secundario = true)
            Boton("Ver historial", verHistorialQr, secundario = true)
        }
        EventosServidorPanel(eventos)
        Panel("Control de fila virtual") {
            Text("Estado: ${if (config.abierta) "Abierta" else "Cerrada"}")
            Etiqueta("No se aceptarán clientes si su espera + 12 minutos supera el horario de cierre.")
            OutlinedTextField(value = formulario.minutos, onValueChange = formularios::onMinutosChange,
                isError = formulario.minutosError != null,
                supportingText = { formulario.minutosError?.let { Text(it) } },
                label = { Text("Minutos para el cierre") }, modifier = Modifier.fillMaxWidth(),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), singleLine = true)
            Boton("Programar límite de ingreso", { formularios.validarMinutos()?.let(vm::programarCierre) })
            Boton("Cerrar fila ahora", vm::cerrarFila, peligro = true)
            Boton("Reabrir fila", vm::abrirFila, secundario = true)
        }
        Panel("Colación") {
            Text(if (config.colacion) "En colación" else "En servicio")
            Etiqueta("Al ir a colación se crea un aviso local al jefe. No se envía una notificación externa.")
            Boton(if (config.colacion) "Volver de colación" else "Iniciar colación", { vm.colacion(!config.colacion) }, secundario = true)
        }
        Panel("Demostración") {
            Boton("Demo: ocupar probadores libres", vm::prepararDemoFila, secundario = true)
            Boton("Restaurar datos ficticios", vm::reiniciar, secundario = true)
            Etiqueta("Los datos se guardan localmente en Room/SQLite. No sincroniza dispositivos.")
            Boton("Cerrar sesión / cambiar de rol", salir, secundario = true)
        }
    }
}

@Composable
private fun EventosServidorPanel(vm: EventosViewModel) {
    val state by vm.uiState.collectAsState()
    var tipo by remember { mutableStateOf("") }
    var detalle by remember { mutableStateOf("") }
    var editandoId by remember { mutableStateOf<Long?>(null) }
    var confirmarEliminarId by remember { mutableStateOf<Long?>(null) }

    LaunchedEffect(vm) {
        vm.probarConexion()
        vm.cargar()
    }
    LaunchedEffect(state.mensaje) {
        if (state.mensaje?.startsWith("Registro creado") == true || state.mensaje?.startsWith("Registro actualizado") == true) {
            tipo = ""
            detalle = ""
            editandoId = null
        }
    }

    Panel("Eventos del servidor · Spring Boot + H2") {
        Etiqueta("Estos registros se consultan en el servidor; no son los datos locales Room/SQLite.")
        state.estadoConexion?.let { Etiqueta(it) }
        state.error?.let { Text(it, color = MaterialTheme.colorScheme.error) }
        state.mensaje?.let { Etiqueta(it) }
        Boton("Comprobar conexión", vm::probarConexion, secundario = true, habilitado = !state.guardando)
        Boton("Actualizar registros del servidor", vm::cargar, secundario = true, habilitado = !state.cargando)
        OutlinedTextField(tipo, { tipo = it }, label = { Text("Tipo (máximo 80 caracteres)") },
            singleLine = true, isError = tipo.length > 80, modifier = Modifier.fillMaxWidth())
        OutlinedTextField(detalle, { detalle = it }, label = { Text("Detalle (máximo 500 caracteres)") },
            isError = detalle.length > 500, modifier = Modifier.fillMaxWidth(), minLines = 2, maxLines = 4)
        Boton(if (editandoId == null) "Crear evento en H2" else "Guardar cambios en H2",
            { vm.guardar(editandoId, tipo, detalle) }, habilitado = !state.guardando)
        if (editandoId != null) Boton("Cancelar edición", {
            editandoId = null
            tipo = ""
            detalle = ""
        }, secundario = true)
        if (state.cargando || state.guardando) {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.Center) {
                CircularProgressIndicator()
            }
        }
        if (state.registros.isEmpty() && !state.cargando) Etiqueta("No hay eventos en el servidor.")
        state.registros.forEach { evento ->
            HorizontalDivider()
            Text("#${evento.id} · ${evento.tipo}", fontWeight = FontWeight.Bold)
            Text(evento.detalle)
            Etiqueta("Fecha en servidor: ${evento.fecha ?: "No informada"}")
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedButton(onClick = {
                    editandoId = evento.id
                    tipo = evento.tipo
                    detalle = evento.detalle
                }, modifier = Modifier.weight(1f)) { Text("Modificar") }
                OutlinedButton(onClick = { confirmarEliminarId = evento.id }, modifier = Modifier.weight(1f)) {
                    Text("Eliminar")
                }
            }
        }
    }

    val idEliminar = confirmarEliminarId
    if (idEliminar != null) AlertDialog(
        onDismissRequest = { confirmarEliminarId = null },
        title = { Text("Eliminar evento del servidor") },
        text = { Text("El evento #$idEliminar se eliminará de H2.") },
        confirmButton = {
            TextButton(onClick = { vm.eliminar(idEliminar); confirmarEliminarId = null }) { Text("Eliminar") }
        },
        dismissButton = { TextButton(onClick = { confirmarEliminarId = null }) { Text("Conservar") } }
    )
}
