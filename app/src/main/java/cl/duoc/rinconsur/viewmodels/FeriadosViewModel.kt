package cl.duoc.rinconsur.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import cl.duoc.rinconsur.network.FeriadoApi
import cl.duoc.rinconsur.network.FeriadosApi
import cl.duoc.rinconsur.repository.FeriadosRepository
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.time.LocalDate

data class FeriadosUiState(
    val cargando: Boolean = false,
    val proximo: FeriadoApi? = null,
    val error: String? = null
)

class FeriadosViewModel(
    private val repositorio: FeriadosRepository = FeriadosRepository(FeriadosApi.api)
) : ViewModel() {
    private val _uiState = MutableStateFlow(FeriadosUiState())
    val uiState: StateFlow<FeriadosUiState> = _uiState.asStateFlow()

    fun consultarProximo(hoy: LocalDate = LocalDate.now()) {
        if (_uiState.value.cargando) return
        viewModelScope.launch {
            _uiState.update { it.copy(cargando = true, error = null) }
            try {
                val dato = repositorio.proximo(hoy)
                _uiState.value = if (dato == null) FeriadosUiState(error = "La API no devolvió feriados públicos próximos para Chile.")
                    else FeriadosUiState(proximo = dato)
            } catch (ex: CancellationException) {
                throw ex
            } catch (_: Exception) {
                _uiState.value = FeriadosUiState(error = "No se pudo consultar Nager.Date. Revisa la conexión e inténtalo otra vez.")
            }
        }
    }
}
