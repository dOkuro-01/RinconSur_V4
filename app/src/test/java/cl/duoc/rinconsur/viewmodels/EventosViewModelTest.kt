package cl.duoc.rinconsur.viewmodels

import cl.duoc.rinconsur.MainDispatcherRule
import cl.duoc.rinconsur.network.EventoApi
import cl.duoc.rinconsur.repository.EventosRepository
import cl.duoc.rinconsur.repository.ResultadoServidor
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class EventosViewModelTest {
    @get:Rule val mainDispatcher = MainDispatcherRule()

    @Test fun cargaRegistrosDelBackendYActualizaEstado() = runTest(mainDispatcher.dispatcher) {
        val repo = mockk<EventosRepository>()
        val dato = EventoApi(3, "NUEVO_TURNO", "Plaza Norte", "2026-11-27T12:00:00Z")
        coEvery { repo.listar() } returns ResultadoServidor.Exito(listOf(dato))
        val vm = EventosViewModel(repo)

        vm.cargar()
        advanceUntilIdle()

        assertEquals(listOf(dato), vm.uiState.value.registros)
        assertTrue(!vm.uiState.value.cargando)
    }

    @Test fun creaActualizaYEliminaAEventosEnElServidor() = runTest(mainDispatcher.dispatcher) {
        val repo = mockk<EventosRepository>()
        val registro = EventoApi(4, "TEST", "detalle", "2026-11-27T12:00:00Z")
        coEvery { repo.crear("TEST", "detalle") } returns ResultadoServidor.Exito(registro)
        coEvery { repo.actualizar(4, "TEST2", "cambio") } returns ResultadoServidor.Exito(registro.copy(tipo = "TEST2", detalle = "cambio"))
        coEvery { repo.eliminar(4) } returns ResultadoServidor.Exito(Unit)
        coEvery { repo.listar() } returns ResultadoServidor.Exito(listOf(registro))
        val vm = EventosViewModel(repo)

        vm.guardar(null, " TEST ", " detalle ")
        advanceUntilIdle()
        assertEquals("Registro creado en el servidor.", vm.uiState.value.mensaje)
        vm.guardar(4, "TEST2", "cambio")
        advanceUntilIdle()
        assertEquals("Registro actualizado en el servidor.", vm.uiState.value.mensaje)
        vm.eliminar(4)
        advanceUntilIdle()
        assertEquals("Registro eliminado del servidor.", vm.uiState.value.mensaje)
        coVerify { repo.crear("TEST", "detalle") }
        coVerify { repo.actualizar(4, "TEST2", "cambio") }
        coVerify { repo.eliminar(4) }
    }

    @Test fun rechazaCamposInvalidosYExponeElErrorDelServidor() = runTest(mainDispatcher.dispatcher) {
        val repo = mockk<EventosRepository>()
        coEvery { repo.listar() } returns ResultadoServidor.Error("Sin conexión")
        val vm = EventosViewModel(repo)

        vm.guardar(null, " ", "dato")
        assertNotNull(vm.uiState.value.error)
        coVerify(exactly = 0) { repo.crear(any(), any()) }
        vm.cargar()
        advanceUntilIdle()
        assertEquals("Sin conexión", vm.uiState.value.error)
    }

    @Test fun presentaElEstadoDeHealth() = runTest(mainDispatcher.dispatcher) {
        val repo = mockk<EventosRepository>()
        coEvery { repo.health() } returns ResultadoServidor.Exito(cl.duoc.rinconsur.network.SaludApi("OK", "API"))
        val vm = EventosViewModel(repo)
        vm.probarConexion()
        advanceUntilIdle()
        assertEquals("Conectado: API (OK)", vm.uiState.value.estadoConexion)
    }
}
