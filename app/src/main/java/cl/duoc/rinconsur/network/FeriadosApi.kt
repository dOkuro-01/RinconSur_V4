package cl.duoc.rinconsur.network

import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.GET
import retrofit2.http.Path

data class FeriadoApi(
    val date: String,
    val name: String,
    val countryCode: String,
    val nationalHoliday: Boolean,
    val holidayTypes: List<String>
)

interface ServicioFeriados {
    @GET("api/v4/Holidays/CL/{year}")
    suspend fun feriados(@Path("year") year: Int): List<FeriadoApi>
}

object ClienteFeriados {
    val servicio: ServicioFeriados by lazy {
        Retrofit.Builder().baseUrl("https://nagerholidays.com/")
            .addConverterFactory(GsonConverterFactory.create())
            .build().create(ServicioFeriados::class.java)
    }
}

object FeriadosApi {
    suspend fun consultar(year: Int): List<FeriadoApi> = ClienteFeriados.servicio.feriados(year)
    internal val api: ServicioFeriados get() = ClienteFeriados.servicio
}
