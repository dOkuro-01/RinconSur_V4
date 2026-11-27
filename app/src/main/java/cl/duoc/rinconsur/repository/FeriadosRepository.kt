package cl.duoc.rinconsur.repository

import cl.duoc.rinconsur.network.FeriadoApi
import cl.duoc.rinconsur.network.ServicioFeriados
import java.time.LocalDate

class FeriadosRepository(private val servicio: ServicioFeriados) {
    suspend fun proximo(hoy: LocalDate): FeriadoApi? {
        val feriados = (hoy.year..hoy.year + 1).flatMap { year -> servicio.feriados(year) }
        return feriados.asSequence()
            .filter { it.countryCode == "CL" && "Public" in it.holidayTypes }
            .mapNotNull { feriado -> runCatching { LocalDate.parse(feriado.date) to feriado }.getOrNull() }
            .filter { (fecha, _) -> !fecha.isBefore(hoy) }
            .minByOrNull { (fecha, _) -> fecha }
            ?.second
    }
}
