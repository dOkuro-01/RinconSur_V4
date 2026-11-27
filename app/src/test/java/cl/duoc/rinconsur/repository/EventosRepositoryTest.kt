package cl.duoc.rinconsur.repository

import cl.duoc.rinconsur.network.ApiServicio
import cl.duoc.rinconsur.network.EventoApi
import cl.duoc.rinconsur.network.EventoRequest
import cl.duoc.rinconsur.network.SaludApi
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import kotlinx.coroutines.runBlocking
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.ResponseBody.Companion.toResponseBody
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import retrofit2.HttpException
import retrofit2.Response
import java.io.IOException

class EventosRepositoryTest {
    private val api = mockk<ApiServicio>()
    private val repositorio = EventosRepository(api)

    @Test fun consultarYCrearDeleganEnElServidor() = runBlocking {
        val registro = EventoApi(7, "AYUDA", "Sucursal Norte", "2026-11-27T12:00:00Z")
        coEvery { api.listarEventos() } returns listOf(registro)
        coEvery { api.crearEvento(EventoRequest("AYUDA", "Sucursal Norte")) } returns registro

        assertEquals(listOf(registro), (repositorio.listar() as ResultadoServidor.Exito).dato)
        assertEquals(registro, (repositorio.crear(" AYUDA ", "Sucursal Norte ") as ResultadoServidor.Exito).dato)
        coVerify(exactly = 1) { api.listarEventos() }
        coVerify(exactly = 1) { api.crearEvento(EventoRequest("AYUDA", "Sucursal Norte")) }
    }

    @Test fun erroresHttpYDeRedSeTransformanEnErroresExplicitos() = runBlocking {
        coEvery { api.obtenerEvento(99) } throws HttpException(Response.error<EventoApi>(
            404, "{}".toResponseBody("application/json".toMediaType())))
        coEvery { api.listarEventos() } throws IOException("offline")

        val noEncontrado = repositorio.obtener(99) as ResultadoServidor.Error
        val sinRed = repositorio.listar() as ResultadoServidor.Error
        assertEquals(404, noEncontrado.codigoHttp)
        assertTrue(noEncontrado.mensaje.contains("no existe"))
        assertTrue(sinRed.mensaje.contains("No hay conexión"))
    }

    @Test fun eliminarAcepta204YReporta404() = runBlocking {
        coEvery { api.eliminarEvento(7) } returns Response.success<Void>(204, null)
        coEvery { api.eliminarEvento(8) } returns Response.error<Void>(
            404, "{}".toResponseBody("application/json".toMediaType()))

        assertTrue(repositorio.eliminar(7) is ResultadoServidor.Exito)
        val fallo = repositorio.eliminar(8) as ResultadoServidor.Error
        assertEquals(404, fallo.codigoHttp)
    }

    @Test fun actualizarYHealthDevuelvenResultadoYValidanHttp400() = runBlocking {
        coEvery { api.actualizarEvento(7, EventoRequest("EDITADO", "Detalle")) } returns
            EventoApi(7, "EDITADO", "Detalle", null)
        coEvery { api.salud() } returns SaludApi("OK", "Rincón Sur API")
        coEvery { api.actualizarEvento(8, EventoRequest("", "")) } throws HttpException(
            Response.error<EventoApi>(400, "{}".toResponseBody("application/json".toMediaType())))

        assertEquals("EDITADO", (repositorio.actualizar(7, " EDITADO ", " Detalle ") as ResultadoServidor.Exito).dato.tipo)
        assertEquals("Rincón Sur API", (repositorio.health() as ResultadoServidor.Exito).dato.servicio)
        val error = repositorio.actualizar(8, "", "") as ResultadoServidor.Error
        assertEquals(400, error.codigoHttp)
        assertTrue(error.mensaje.contains("rechazó"))
    }
}
