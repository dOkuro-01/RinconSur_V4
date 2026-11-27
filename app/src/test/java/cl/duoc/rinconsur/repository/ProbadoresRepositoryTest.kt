package cl.duoc.rinconsur.repository

import cl.duoc.rinconsur.repository.data.ProbadoresDao
import cl.duoc.rinconsur.repository.models.Turno
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ProbadoresRepositoryTest {
    private val dao = mockk<ProbadoresDao>(relaxed = true)
    private val repositorio = ProbadoresRepository(dao)
    private val cerrado = Turno(id = 9, rutHash = "DEMO", sucursal = "Plaza Norte", solicita = 100,
        estado = "FINALIZADO", cabina = 1, ingreso = 200, salida = 300)

    @Test fun modificaSoloAtencionesCerradasYValidaFechasYCabina() = runBlocking {
        coEvery { dao.turno(9) } returns cerrado
        assertEquals("Atención #9 actualizada.", repositorio.modificarAtencion(9, "Plaza Norte", 3, 400, 500, "CANCELADO"))
        coVerify { dao.actualizarTurno(cerrado.copy(cabina = 3, ingreso = 400, salida = 500, estado = "CANCELADO")) }
        assertTrue(repositorio.modificarAtencion(9, "Plaza Norte", 11, 400, 500, "FINALIZADO").contains("1 y 10"))
        assertTrue(repositorio.modificarAtencion(9, "Plaza Norte", 2, 500, 400, "FINALIZADO").contains("fechas"))
        coEvery { dao.turno(10) } returns cerrado.copy(id = 10, estado = "ACTIVO")
        assertTrue(repositorio.modificarAtencion(10, "Plaza Norte", 2, 400, 500, "FINALIZADO").contains("cerradas"))
    }

    @Test fun eliminaAtencionCerradaConAlertasYProtegeActivas() = runBlocking {
        coEvery { dao.turno(9) } returns cerrado
        assertEquals("Atención #9 eliminada.", repositorio.eliminarAtencion(9, "Plaza Norte"))
        coVerify { dao.eliminarAtencionConAlertas(cerrado) }
        coEvery { dao.turno(10) } returns cerrado.copy(id = 10, estado = "ESPERA")
        assertTrue(repositorio.eliminarAtencion(10, "Plaza Norte").contains("cerradas"))
        coVerify(exactly = 0) { dao.eliminarAtencionConAlertas(match { it.id == 10L }) }
    }
}
