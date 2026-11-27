package cl.duoc.rinconsur.viewmodels

import cl.duoc.rinconsur.MainDispatcherRule
import cl.duoc.rinconsur.network.FeriadoApi
import cl.duoc.rinconsur.repository.FeriadosRepository
import io.mockk.coEvery
import io.mockk.mockk
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Rule
import org.junit.Test
import java.time.LocalDate

@OptIn(ExperimentalCoroutinesApi::class)
class FeriadosViewModelTest {
    @get:Rule val mainDispatcher = MainDispatcherRule()

    @Test fun muestraFeriadoExternoYManejaFalloDeConexion() = runTest(mainDispatcher.dispatcher) {
        val repo = mockk<FeriadosRepository>()
        val dato = FeriadoApi("2026-12-08", "Feriado", "CL", true, listOf("Public"))
        coEvery { repo.proximo(LocalDate.parse("2026-11-27")) } returns dato
        coEvery { repo.proximo(LocalDate.parse("2026-11-28")) } throws java.io.IOException("offline")
        val vm = FeriadosViewModel(repo)

        vm.consultarProximo(LocalDate.parse("2026-11-27"))
        advanceUntilIdle()
        assertEquals(dato, vm.uiState.value.proximo)
        vm.consultarProximo(LocalDate.parse("2026-11-28"))
        advanceUntilIdle()
        assertNotNull(vm.uiState.value.error)
    }

    @Test fun muestraAvisoCuandoNoHayResultados() = runTest(mainDispatcher.dispatcher) {
        val repo = mockk<FeriadosRepository>()
        coEvery { repo.proximo(any()) } returns null
        val vm = FeriadosViewModel(repo)
        vm.consultarProximo(LocalDate.parse("2026-12-31"))
        advanceUntilIdle()
        assertEquals("La API no devolvió feriados públicos próximos para Chile.", vm.uiState.value.error)
    }
}
