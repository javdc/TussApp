package com.javdc.tussapp.data.remote.model

import com.javdc.tussapp.data.remote.di.RemoteModule
import com.javdc.tussapp.data.remote.util.RemoteErrorManager
import com.javdc.tussapp.domain.util.AsyncError
import com.javdc.tussapp.domain.util.AsyncResult
import kotlinx.coroutines.flow.last
import kotlinx.coroutines.runBlocking
import kotlinx.serialization.SerializationException
import kotlinx.serialization.decodeFromString
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.ResponseBody.Companion.toResponseBody
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import retrofit2.Call
import retrofit2.HttpException
import retrofit2.Response
import retrofit2.Retrofit
import retrofit2.converter.kotlinx.serialization.asConverterFactory
import java.lang.reflect.ParameterizedType

class DtoSerializationTest {

    private val json = RemoteModule.provideJson()
    private val remoteErrorManager = RemoteErrorManager(json)

    @Test
    fun `CardDTO maps serial names, ignores unknown keys and defaults missing nullable fields to null`() {
        val dto =
            json.decodeFromString<CardDTO>(
                """
                {
                  "numeroSerie": 123456789,
                  "codigoTitulo": 7,
                  "nombreTitulo": "Bonobus",
                  "saldoMonedero": 1500,
                  "unCampoNuevoDelServidor": true
                }
                """,
            )

        assertEquals(123456789L, dto.serialNumber)
        assertEquals(7, dto.passCode)
        assertEquals("Bonobus", dto.passName)
        assertEquals(1500, dto.moneyBalance)
        assertNull(dto.tripsBalance)
        assertNull(dto.validFrom)
        assertNull(dto.expiry)
    }

    @Test
    fun `TokenResponseDTO maps hyphenated keys`() {
        val dto =
            json.decodeFromString<TokenResponseDTO>(
                """{"access_token":"abc","expires_in":300,"not-before-policy":5}""",
            )

        assertEquals("abc", dto.accessToken)
        assertEquals(300, dto.expiresIn)
        assertEquals(5, dto.notBeforePolicy)
        assertNull(dto.refreshToken)
    }

    @Test
    fun `StopEstimatesResponseDTO decodes nested DTOs and defaults missing fields`() {
        val dto =
            json.decodeFromString<StopEstimatesResponseDTO>(
                """
                {
                  "codigo": 42,
                  "descripcion": {"texto": "Parada"},
                  "posicion": {"latitudE6": 37400000, "longitudE6": -5900000},
                  "lineasCoincidentes": [
                    {
                      "lineaId": 1,
                      "estimaciones": [
                        {"vehiculo": 99, "destino": {"texto": "Centro"}, "atributos": ["ultimo_bus"]},
                        {"vehiculo": 100, "atributos": null}
                      ]
                    }
                  ]
                }
                """,
            )

        assertEquals(42, dto.code)
        assertEquals("Parada", dto.description?.text)
        assertEquals(37400000L, dto.position?.lat)
        val estimates = dto.matchingLines?.single()?.estimates.orEmpty()
        assertEquals(listOf("ultimo_bus"), estimates[0].attributes)
        assertEquals(100, estimates[1].vehicle)
        assertEquals(emptyList<String>(), estimates[1].attributes)
    }

    @Test
    fun `LinesResponseDTO decodes the generated date and nested DTOs`() {
        val dto =
            json.decodeFromString<LinesResponseDTO>(
                """
                {
                  "generadoPara": "2026-01-01 00:00:00",
                  "lineasDisponibles": [
                    {
                      "linea": 1,
                      "descripcion": {"texto": "A"},
                      "destinos": [{"sentido": 1, "destino": {"texto": "Centro"}}]
                    }
                  ]
                }
                """,
            )

        assertEquals("2026-01-01 00:00:00", dto.date)
        val line = dto.availableLines?.single()
        assertEquals(1, line?.id)
        assertEquals("A", line?.description?.text)
        assertEquals("Centro", line?.destinations?.single()?.destination?.text)
        assertNull(line?.destinations?.single()?.startTime)
    }

    @Test
    fun `List of DTOs decodes`() {
        val dtos =
            json.decodeFromString<List<DateVersionDTO>>(
                """[{"fecha":"2026-01-01","version":3},{"fecha":"2026-01-02"}]""",
            )

        assertEquals(2, dtos.size)
        assertEquals("2026-01-01", dtos[0].date)
        assertEquals(3, dtos[0].version)
        assertNull(dtos[1].version)
    }

    @Suppress("unused") // Only used reflectively to obtain a parameterized List type.
    private interface ListCallService {
        fun dates(): Call<List<DateVersionDTO>>
    }

    @Test
    fun `Retrofit converter decodes a DTO and a list of DTOs`() {
        val factory = json.asConverterFactory("application/json".toMediaType())
        val retrofit =
            Retrofit.Builder()
                .baseUrl("https://example.com/")
                .addConverterFactory(factory)
                .build()

        val cardConverter =
            factory.responseBodyConverter(CardDTO::class.java, emptyArray(), retrofit)!!
        val card =
            cardConverter.convert(
                """{"numeroSerie":42,"codigoTitulo":3}"""
                    .toResponseBody("application/json".toMediaType()),
            ) as CardDTO
        assertEquals(42L, card.serialNumber)

        val listType =
            (ListCallService::class.java.getMethod("dates").genericReturnType as ParameterizedType)
                .actualTypeArguments[0]
        val listConverter = factory.responseBodyConverter(listType, emptyArray(), retrofit)!!

        @Suppress("UNCHECKED_CAST")
        val dates =
            listConverter.convert(
                """[{"fecha":"2026-01-01","version":3}]"""
                    .toResponseBody("application/json".toMediaType()),
            ) as List<DateVersionDTO>
        assertEquals(1, dates.size)
        assertEquals(3, dates[0].version)
    }

    @Test
    fun `Lenient parsing accepts unquoted string literals`() {
        val dto =
            json.decodeFromString<CardDTO>(
                """{"numeroSerie": 5, "codigoTitulo": 7, "nombreTitulo": Bonobus}""",
            )

        assertEquals(5L, dto.serialNumber)
        assertEquals("Bonobus", dto.passName)
    }

    @Test
    fun `GenericErrorDTO maps serial names`() {
        val dto =
            json.decodeFromString<GenericErrorDTO>(
                """{"estado":"error","mensaje":"boom","detalles":["x"]}""",
            )

        assertEquals("error", dto.status)
        assertEquals("boom", dto.message)
        assertEquals(listOf("x"), dto.details)
    }

    @Test
    fun `LinesResponseDTO and GenericErrorDTO with missing required fields fail`() {
        assertThrowsSerializationException {
            json.decodeFromString<LinesResponseDTO>("""{"lineasDisponibles": []}""")
        }
        assertThrowsSerializationException {
            json.decodeFromString<GenericErrorDTO>("""{"estado":"error"}""")
        }
    }

    @Test
    fun `CardDTO without a serial number fails instead of defaulting to 0`() {
        assertThrowsSerializationException {
            json.decodeFromString<CardDTO>("""{"codigoTitulo": 7}""")
        }
        assertThrowsSerializationException {
            json.decodeFromString<CardDTO>("""{"numeroSerie": null, "codigoTitulo": 7}""")
        }
    }

    @Test
    fun `StopDTO without a code fails instead of defaulting to 0`() {
        assertThrowsSerializationException {
            json.decodeFromString<StopDTO>("""{"descripcion": {"texto": "Parada"}}""")
        }
    }

    @Test
    fun `CardDTO without a pass code fails instead of defaulting to 0`() {
        assertThrowsSerializationException {
            json.decodeFromString<CardDTO>("""{"numeroSerie": 42}""")
        }
    }

    private inline fun assertThrowsSerializationException(block: () -> Unit) {
        try {
            block()
        } catch (e: SerializationException) {
            return
        }
        throw AssertionError("Expected a SerializationException, but decoding succeeded")
    }

    @Test
    fun `RemoteErrorManager maps SerializationException to DataParseError`() {
        runBlocking {
            val result =
                remoteErrorManager.wrap<Any> {
                    throw SerializationException("bad json")
                }.last()

            assertTrue(result is AsyncResult.Error)
            assertTrue((result as AsyncResult.Error).error is AsyncError.DataParseError)
        }
    }

    @Test
    fun `RemoteErrorManager extracts error message ignoring unknown keys`() {
        val body =
            """{"estado":"error","mensaje":"Tarjeta no valida","otroCampo":123}"""
                .toResponseBody("application/json".toMediaType())
        val exception = HttpException(Response.error<Any>(422, body))

        val error = with(remoteErrorManager) { exception.toAsyncError() }

        assertTrue(error is AsyncError.ServerError)
        error as AsyncError.ServerError
        assertEquals(422, error.code)
        assertEquals("Tarjeta no valida", error.errorMessage)
    }
}
