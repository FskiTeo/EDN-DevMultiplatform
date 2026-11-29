package fr.m2.pokequiz.ui

import fr.m2.pokequizz.domain.DataException
import kotlinx.io.IOException
import kotlin.test.Test
import kotlin.test.assertEquals

class UiErrorTest {
    private val cause = IOException("offline")

    @Test
    fun dataExceptionsMapToTheirUiError() {
        assertEquals(UiError.Network, DataException.Network(cause).toUiError())
        assertEquals(UiError.NotFound, DataException.NotFound(cause).toUiError())
        assertEquals(UiError.Server, DataException.Server(cause).toUiError())
        assertEquals(UiError.InvalidData, DataException.InvalidData(cause).toUiError())
    }

    @Test
    fun otherExceptionsAreUnknown() {
        assertEquals(UiError.Unknown, IllegalStateException().toUiError())
    }
}
