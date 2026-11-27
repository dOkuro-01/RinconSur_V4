package cl.duoc.rinconsur.network

import cl.duoc.rinconsur.BuildConfig
import android.util.Log
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import retrofit2.Response
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path

data class EventoRequest(val tipo: String, val detalle: String)
data class EventoApi(val id: Long, val tipo: String, val detalle: String, val fecha: String?)
data class SaludApi(val estado: String, val servicio: String)

interface ApiServicio {
    @GET("api/health") suspend fun salud(): SaludApi
    @GET("api/eventos") suspend fun listarEventos(): List<EventoApi>
    @GET("api/eventos/{id}") suspend fun obtenerEvento(@Path("id") id: Long): EventoApi
    @POST("api/eventos") suspend fun crearEvento(@Body evento: EventoRequest): EventoApi
    @PUT("api/eventos/{id}") suspend fun actualizarEvento(
        @Path("id") id: Long,
        @Body evento: EventoRequest
    ): EventoApi
    @DELETE("api/eventos/{id}") suspend fun eliminarEvento(@Path("id") id: Long): Response<Void>
}

object RegistroApi {
    internal val api: ApiServicio by lazy {
        Retrofit.Builder().baseUrl(BuildConfig.API_BASE_URL).addConverterFactory(GsonConverterFactory.create())
            .build().create(ApiServicio::class.java)
    }

    private val registroScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    suspend fun probarConexion(): String = try {
        val estado = api.salud()
        "API conectada: ${estado.servicio} (${estado.estado})"
    } catch (ex: Exception) {
        Log.w("RinconSurApi", "No se pudo comprobar la conexión (${ex.javaClass.simpleName}).")
        "Sin conexión con el microservicio. Revisa su estado y la URL de API."
    }

    fun anotar(tipo: String, detalle: String) {
        registroScope.launch {
            try {
                api.crearEvento(EventoRequest(tipo, detalle))
            } catch (ex: Exception) {
                Log.w("RinconSurApi", "No se pudo registrar el evento en el microservicio (${ex.javaClass.simpleName}).")
            }
        }
    }
}
