package com.javdc.tussapp.data.local.datasource

import android.content.ContentResolver
import android.content.Context
import android.net.Uri
import com.javdc.tussapp.data.local.di.LocalModule
import com.javdc.tussapp.data.local.model.BackupDataDTO
import com.javdc.tussapp.domain.model.BackupData
import com.javdc.tussapp.domain.model.SavedCard
import com.javdc.tussapp.domain.util.AsyncError
import com.javdc.tussapp.domain.util.AsyncResult
import io.mockk.every
import io.mockk.mockk
import io.mockk.mockkStatic
import io.mockk.unmockkStatic
import io.mockk.verify
import kotlinx.coroutines.runBlocking
import kotlinx.serialization.decodeFromString
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import java.io.ByteArrayInputStream
import java.io.ByteArrayOutputStream

class BackupDataSourceTest {

    private val fileUri = "content://com.example/backup.json"
    private val uri = mockk<Uri>()
    private val json = LocalModule.provideBackupJson()

    @Before
    fun setUp() {
        mockkStatic(Uri::class)
        every { Uri.parse(any()) } returns uri
    }

    @After
    fun tearDown() {
        unmockkStatic(Uri::class)
    }

    private fun dataSourceWith(contentResolver: ContentResolver): BackupDataSource {
        val context = mockk<Context>()
        every { context.contentResolver } returns contentResolver
        return BackupDataSourceImpl(context, json)
    }

    private fun dataSourceReading(text: String): BackupDataSource {
        val contentResolver = mockk<ContentResolver> {
            every { openInputStream(uri) } returns ByteArrayInputStream(text.toByteArray())
        }
        return dataSourceWith(contentResolver)
    }

    @Test
    fun `writeBackup only writes favorite stops and card number and custom name`() = runBlocking {
        /* Given */
        val outputStream = ByteArrayOutputStream()
        val contentResolver = mockk<ContentResolver> {
            every { openOutputStream(uri) } returns outputStream
        }
        val dataSource = dataSourceWith(contentResolver)
        val backupData =
            BackupData(
                favoriteStops = listOf(78, 847, 1092),
                savedCards = listOf(
                    SavedCard(cardNumber = 123412341234L, customName = "Home card"),
                    SavedCard(cardNumber = 987654321098L, customName = null),
                ),
            )

        /* When */
        val result = dataSource.writeBackup(fileUri, backupData)

        /* Then */
        assertTrue(result is AsyncResult.Success)
        val writtenText = outputStream.toString()
        val dto = json.decodeFromString<BackupDataDTO>(writtenText)
        assertEquals(listOf(78, 847, 1092), dto.favoriteStops)
        assertEquals(2, dto.savedCards?.size)
        assertEquals(123412341234L, dto.savedCards?.first()?.cardNumber)
        assertEquals("Home card", dto.savedCards?.first()?.customName)
        assertEquals(987654321098L, dto.savedCards?.last()?.cardNumber)
        assertEquals(null, dto.savedCards?.last()?.customName)
        assertTrue(writtenText.contains("\"card_number\""))
        assertTrue(writtenText.contains("\"custom_name\": \"Home card\""))
        assertFalse(writtenText.contains("serialNumber"))
        assertFalse(writtenText.contains("eurosBalance"))
        assertFalse(writtenText.contains("passName"))
        assertFalse(writtenText.contains("\"custom_name\": null"))
    }

    @Test
    fun `writeBackup returns an unknown error when the output stream cannot be opened`() = runBlocking {
        /* Given */
        val contentResolver = mockk<ContentResolver> {
            every { openOutputStream(uri) } returns null
        }
        val dataSource = dataSourceWith(contentResolver)

        /* When */
        val result = dataSource.writeBackup(fileUri, BackupData(emptyList(), emptyList()))

        /* Then */
        assertTrue(result is AsyncResult.Error)
        assertTrue((result as AsyncResult.Error).error is AsyncError.UnknownError)
    }

    @Test
    fun `readBackup reads a legacy favorites only file`() = runBlocking {
        /* Given */
        val dataSource =
            dataSourceReading(
                """
                {
                  "favorite_stops": [
                    78,
                    847,
                    1092
                  ]
                }
                """.trimIndent(),
            )

        /* When */
        val result = dataSource.readBackup(fileUri)

        /* Then */
        assertTrue(result is AsyncResult.Success)
        assertEquals(
            BackupData(favoriteStops = listOf(78, 847, 1092), savedCards = emptyList()),
            (result as AsyncResult.Success).data,
        )
    }

    @Test
    fun `readBackup reads a cards only file with and without custom name`() = runBlocking {
        /* Given */
        val dataSource =
            dataSourceReading("""{"saved_cards":[{"card_number":111,"custom_name":"Home card"},{"card_number":222}]}""")

        /* When */
        val result = dataSource.readBackup(fileUri)

        /* Then */
        assertTrue(result is AsyncResult.Success)
        assertEquals(
            BackupData(
                favoriteStops = emptyList(),
                savedCards = listOf(
                    SavedCard(cardNumber = 111L, customName = "Home card"),
                    SavedCard(cardNumber = 222L, customName = null),
                ),
            ),
            (result as AsyncResult.Success).data,
        )
    }

    @Test
    fun `readBackup ignores unknown keys`() = runBlocking {
        /* Given */
        val dataSource = dataSourceReading("""{"favorite_stops":[78],"unknown_key":123}""")

        /* When */
        val result = dataSource.readBackup(fileUri)

        /* Then */
        assertTrue(result is AsyncResult.Success)
        assertEquals(listOf(78), (result as AsyncResult.Success).data.favoriteStops)
    }

    @Test
    fun `readBackup returns an empty error when the file has no data`() = runBlocking {
        /* When */
        val results =
            listOf("{}", """{"favorite_stops":null,"saved_cards":null}""", """{"unknown_key":123}""").map { text ->
                dataSourceReading(text).readBackup(fileUri)
            }

        /* Then */
        results.forEach { result ->
            assertTrue(result is AsyncResult.Error)
            assertTrue((result as AsyncResult.Error).error is AsyncError.EmptyError)
        }
    }

    @Test
    fun `readBackup returns a data parse error when the file is malformed`() = runBlocking {
        /* When */
        val results =
            listOf("{not json", """{"saved_cards":[{"custom_name":"Home card"}]}""").map { text ->
                dataSourceReading(text).readBackup(fileUri)
            }

        /* Then */
        results.forEach { result ->
            assertTrue(result is AsyncResult.Error)
            assertTrue((result as AsyncResult.Error).error is AsyncError.DataParseError)
        }
    }

    @Test
    fun `readBackup returns an unknown error when the input stream cannot be opened`() = runBlocking {
        /* Given */
        val contentResolver = mockk<ContentResolver> {
            every { openInputStream(uri) } returns null
        }
        val dataSource = dataSourceWith(contentResolver)

        /* When */
        val result = dataSource.readBackup(fileUri)

        /* Then */
        assertTrue(result is AsyncResult.Error)
        assertTrue((result as AsyncResult.Error).error is AsyncError.UnknownError)
    }

    @Test
    fun `readBackup succeeds when a present key contains an empty list`() = runBlocking {
        /* Given */
        val dataSource = dataSourceReading("""{"favorite_stops":[]}""")

        /* When */
        val result = dataSource.readBackup(fileUri)

        /* Then */
        assertTrue(result is AsyncResult.Success)
        assertEquals(
            BackupData(favoriteStops = emptyList(), savedCards = emptyList()),
            (result as AsyncResult.Success).data,
        )
    }

    @Test
    fun `writeBackup and readBackup round trip preserves the backup data`() = runBlocking {
        /* Given */
        val outputStream = ByteArrayOutputStream()
        val contentResolver = mockk<ContentResolver> {
            every { openOutputStream(uri) } returns outputStream
            every { openInputStream(uri) } answers { ByteArrayInputStream(outputStream.toByteArray()) }
        }
        val dataSource = dataSourceWith(contentResolver)
        val backupData =
            BackupData(
                favoriteStops = listOf(78, 847),
                savedCards = listOf(SavedCard(cardNumber = 111L, customName = "Home card")),
            )

        /* When */
        val writeResult = dataSource.writeBackup(fileUri, backupData)
        val readResult = dataSource.readBackup(fileUri)

        /* Then */
        assertTrue(writeResult is AsyncResult.Success)
        assertTrue(readResult is AsyncResult.Success)
        assertEquals(backupData, (readResult as AsyncResult.Success).data)
    }

    @Test
    fun `writeBackup and readBackup return an unknown error and do not touch the resolver when the uri is blank`() =
        runBlocking {
            /* Given */
            val contentResolver = mockk<ContentResolver>()
            val dataSource = dataSourceWith(contentResolver)

            /* When */
            val writeResult = dataSource.writeBackup("", BackupData(emptyList(), emptyList()))
            val readResult = dataSource.readBackup("   ")

            /* Then */
            assertTrue(writeResult is AsyncResult.Error)
            assertTrue((writeResult as AsyncResult.Error).error is AsyncError.UnknownError)
            assertTrue(readResult is AsyncResult.Error)
            assertTrue((readResult as AsyncResult.Error).error is AsyncError.UnknownError)
            verify(exactly = 0) { contentResolver.openOutputStream(any()) }
            verify(exactly = 0) { contentResolver.openInputStream(any()) }
        }
}
