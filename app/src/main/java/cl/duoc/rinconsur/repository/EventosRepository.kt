package cl.duoc.rinconsur.repository

import cl.duoc.rinconsur.network.ApiServicio
import cl.duoc.rinconsur.network.EventoApi
import cl.duoc.rinconsur.network.EventoRequest
import cl.duoc.rinconsur.network.SaludApi
import kotlinx.coroutines.CancellationException
import retrofit2.HttpException
import java.io.IOException

sealed interface ResultadoServidor<out T> {
    data class Exito<T>(val dato: T) : ResultadoServidor<T>
    data class Error(val mensaje: String, val codigoHttp: Int? = null) : ResultadoServidor<Nothing>
}

class EventosRepository(private val api: ApiServicio) {
    suspend fun listar(): ResultadoServidor<List<EventoApi>> = ejecutar { api.listarEventos() }
    suspend fun obtener(id: Long): ResultadoServidor<EventoApi> = ejecutar { api.obtenerEvento(id) }
    suspend fun crear(tipo: String, detalle: String): ResultadoServidor<EventoApi> =
        ejecutar { api.crearEvento(EventoRequest(tipo.trim(), detalle.trim())) }
    suspend fun actualizar(id: Long, tipo: String, detalle: String): ResultadoServidor<EventoApi> =
        ejecutar { api.actualizarEvento(id, EventoRequest(tipo.trim(), detalle.trim())) }
    suspend fun eliminar(id: Long): ResultadoServidor<Unit> = ejecutar {
        val respuesta = api.eliminarEvento(id)
        if (respuesta.isSuccessful) Unit
        else throw HttpException(respuesta)
    }
    suspend fun health(): ResultadoServidor<SaludApi> = ejecutar { api.salud() }

    private suspend fun <T> ejecutar(accion: suspend () -> T): ResultadoServidor<T> = try {
        ResultadoServidor.Exito(accion())
    } catch (ex: CancellationException) {
        throw ex
    } catch (ex: HttpException) {
        val detalle = when (ex.code()) {
            400 -> "El servidor rechazó los datos. Revisa tipo y detalle."
            404 -> "El registro solicitado ya no existe en el servidor."
            else -> "El servidor respondió con HTTP ${ex.code()}."
        }
        ResultadoServidor.Error(detalle, ex.code())
    } catch (_: IOException) {
        ResultadoServidor.Error("No hay conexión con el microservicio Spring Boot. Los datos locales no se modificaron.")
    } catch (ex: Exception) {
        ResultadoServidor.Error("No se pudo completar la operación del servidor: ${ex.message ?: ex.javaClass.simpleName}")
    }
}
