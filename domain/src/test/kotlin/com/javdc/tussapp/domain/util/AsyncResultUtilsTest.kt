package com.javdc.tussapp.domain.util

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class AsyncResultUtilsTest {

    @Test
    fun `getOrNull returns the data of a success`() {
        assertEquals("data", AsyncResult.Success("data").getOrNull())
    }

    @Test
    fun `getOrNull returns null for an error`() {
        assertNull(AsyncResult.Error<String>(AsyncError.UnknownError()).getOrNull())
    }

    @Test
    fun `getOrNull returns null for a loading`() {
        assertNull(AsyncResult.Loading<String>().getOrNull())
    }
}
