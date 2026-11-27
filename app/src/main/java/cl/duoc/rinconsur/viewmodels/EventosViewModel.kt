package cl.duoc.rinconsur.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import cl.duoc.rinconsur.network.EventoApi
import cl.duoc.rinconsur.network.RegistroApi
import cl.duoc.rinconsur.repository.EventosRepository
import cl.duoc.rinconsur.repository.ResultadoServidor
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class EventosUiState(
    val registros: List<EventoApi> = emptyList(),
    val cargando: Boolean = false,
    val guardando: Boolean = false,
    val error: String? = null,
    val mensaje: String? = null,
    val estadoConexion: String? = null
)

class EventosViewModel(
    private val repositorio: EventosRepository = EventosRepository(RegistroApi.api)
) : ViewModel() {
    private val _uiState = MutableStateFlow(EventosUiState())
    val uiState: StateFlow<EventosUiState> = _uiState.asStateFlow()

    fun cargar() {
        if (_uiState.value.cargando) return
        viewModelScope.launch {
            _uiState.update { it.copy(cargando = true, error = null, mensaje = null) }
            refrescar()
        }
    }

    fun probarConexion() {
        viewModelScope.launch {
            when (val resultado = repositorio.health()) {
                is ResultadoServidor.Exito -> _uiState.update {
                    it.copy(estadoConexion = "Conectado: ${resultado.dato.servicio} (${resultado.dato.estado})", error = null)
                }
                is ResultadoServidor.Error -> _uiState.update {
                    it.copy(estadoConexion = null, error = resultado.mensaje)
                }
            }
        }
    }

    fun guardar(id: Long?, tipo: String, detalle: String) {
        val tipoLimpio = tipo.trim()
        val detalleLimpio = detalle.trim()
        if (tipoLimpio.isBlank() || detalleLimpio.isBlank() || tipoLimpio.length > 80 || detalleLimpio.length > 500) {
            _uiState.update { it.copy(error = "Ingresa un tipo (1-80 caracteres) y un detalle (1-500 caracteres).", mensaje = null) }
            return
        }
        if (_uiState.value.guardando) return
        viewModelScope.launch {
            _uiState.update { it.copy(guardando = true, error = null, mensaje = null) }
            try {
                val resultado = if (id == null) repositorio.crear(tipoLimpio, detalleLimpio)
                    else repositorio.actualizar(id, tipoLimpio, detalleLimpio)
                when (resultado) {
                    is ResultadoServidor.Exito -> refrescar(if (id == null) "Registro creado en el servidor." else "Registro actualizado en el servidor.")
                    is ResultadoServidor.Error -> _uiState.update { it.copy(guardando = false, error = resultado.mensaje) }
                }
            } catch (ex: CancellationException) {
                throw ex
            }
        }
    }

    fun eliminar(id: Long) {
        if (_uiState.value.guardando) return
        viewModelScope.launch {
            _uiState.update { it.copy(guardando = true, error = null, mensaje = null) }
            when (val resultado = repositorio.eliminar(id)) {
                is ResultadoServidor.Exito -> refrescar("Registro eliminado del servidor.")
                is ResultadoServidor.Error -> _uiState.update { it.copy(guardando = false, error = resultado.mensaje) }
            }
        }
    }

    private suspend fun refrescar(mensaje: String? = null) {
        when (val resultado = repositorio.listar()) {
            is ResultadoServidor.Exito -> _uiState.update {
                it.copy(registros = resultado.dato, cargando = false, guardando = false, error = null,
                    mensaje = mensaje, estadoConexion = it.estadoConexion ?: "Conectado al microservicio Spring Boot.")
            }
            is ResultadoServidor.Error -> _uiState.update {
                it.copy(cargando = false, guardando = false, error = resultado.mensaje, mensaje = null)
            }
        }
    }
}
