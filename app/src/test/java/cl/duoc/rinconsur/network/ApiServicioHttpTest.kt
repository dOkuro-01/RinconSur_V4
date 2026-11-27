package cl.duoc.rinconsur.network

import kotlinx.coroutines.runBlocking
import okhttp3.mockwebserver.MockResponse
import okhttp3.mockwebserver.MockWebServer
import org.junit.Assert.assertEquals
import org.junit.Test
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

class ApiServicioHttpTest {
    @Test fun retrofitLlamaLosEndpointsCrudConLasRutasYMetodosEsperados() = runBlocking {
        val servidor = MockWebServer()
        servidor.start()
        try {
            servidor.enqueue(MockResponse().setBody("""{"estado":"OK","servicio":"Rincón Sur API"}"""))
            servidor.enqueue(MockResponse().setBody("""[{"id":5,"tipo":"AYUDA","detalle":"Prueba","fecha":"2026-11-27T12:00:00Z"}]"""))
            servidor.enqueue(MockResponse().setBody("""{"id":5,"tipo":"AYUDA","detalle":"Prueba","fecha":"2026-11-27T12:00:00Z"}"""))
            servidor.enqueue(MockResponse().setResponseCode(201).setBody("""{"id":5,"tipo":"TEST","detalle":"Nuevo","fecha":"2026-11-27T12:00:00Z"}"""))
            servidor.enqueue(MockResponse().setBody("""{"id":5,"tipo":"TEST","detalle":"Editado","fecha":"2026-11-27T12:00:00Z"}"""))
            servidor.enqueue(MockResponse().setResponseCode(204))
            val api = Retrofit.Builder().baseUrl(servidor.url("/"))
                .addConverterFactory(GsonConverterFactory.create()).build().create(ApiServicio::class.java)

            assertEquals("OK", api.salud().estado)
            assertEquals(5L, api.listarEventos().single().id)
            assertEquals("AYUDA", api.obtenerEvento(5).tipo)
            assertEquals("TEST", api.crearEvento(EventoRequest("TEST", "Nuevo")).tipo)
            assertEquals("Editado", api.actualizarEvento(5, EventoRequest("TEST", "Editado")).detalle)
            assertEquals(true, api.eliminarEvento(5).isSuccessful)
            assertEquals("GET /api/health", requestLine(servidor))
            assertEquals("GET /api/eventos", requestLine(servidor))
            assertEquals("GET /api/eventos/5", requestLine(servidor))
            assertEquals("POST /api/eventos", requestLine(servidor))
            assertEquals("PUT /api/eventos/5", requestLine(servidor))
            assertEquals("DELETE /api/eventos/5", requestLine(servidor))
        } finally {
            servidor.shutdown()
        }
    }

    private fun requestLine(server: MockWebServer): String = server.takeRequest().let { "${it.method} ${it.path}" }
}
