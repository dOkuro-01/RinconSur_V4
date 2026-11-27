package cl.duoc.rinconsur.repository

import cl.duoc.rinconsur.network.FeriadoApi
import cl.duoc.rinconsur.network.ServicioFeriados
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import java.time.LocalDate

class FeriadosRepositoryTest {
    private val servicio = mockk<ServicioFeriados>()
    private val repositorio = FeriadosRepository(servicio)

    @Test fun eligeElSiguienteFeriadoPublicoChilenoYFiltraOtros() = runBlocking {
        val hoy = LocalDate.parse("2026-11-27")
        coEvery { servicio.feriados(2026) } returns listOf(
            FeriadoApi("2026-12-01", "Observancia", "CL", true, listOf("Observance")),
            FeriadoApi("2026-11-01", "Pasado", "CL", true, listOf("Public")),
            FeriadoApi("2026-12-10", "Otro país", "AR", true, listOf("Public")),
            FeriadoApi("2026-12-08", "Feriado", "CL", true, listOf("Public"))
        )
        coEvery { servicio.feriados(2027) } returns emptyList()

        assertEquals("2026-12-08", repositorio.proximo(hoy)?.date)
        coVerify { servicio.feriados(2026); servicio.feriados(2027) }
    }

    @Test fun devuelveNuloCuandoNoHayFeriadoPublicoProximo() = runBlocking {
        coEvery { servicio.feriados(any()) } returns emptyList()
        assertNull(repositorio.proximo(LocalDate.parse("2026-12-31")))
    }
}
