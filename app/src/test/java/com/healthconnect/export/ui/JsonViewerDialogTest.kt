package com.healthconnect.export.ui

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasScrollToIndexAction
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performScrollToIndex
import com.healthconnect.export.ui.components.JsonViewerRows
import com.healthconnect.export.ui.components.prepareViewerText
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class JsonViewerDialogTest {
    @get:Rule
    val compose = createComposeRule()

    @Test
    fun `large heart rate export lays out only visible rows and scrolls to the end`() {
        val samples = (1..2000).joinToString(",") { """{"bpm":72,"source":"sample-$it"}""" }
        val (text, rows) = prepareViewerText("""{"heart_rate":{"samples":[$samples]},"end":"last-field"}""")
        assertEquals(text, rows.joinToString("\n"))
        assertEquals(2000, rows.count { "sample-" in it })
        compose.setContent { JsonViewerRows(rows) }
        compose.onNodeWithText("heart_rate", substring = true).assertIsDisplayed()
        compose.onNodeWithText("last-field", substring = true).assertDoesNotExist()
        compose.onNode(hasScrollToIndexAction()).performScrollToIndex(rows.lastIndex)
        compose.onNodeWithText("last-field", substring = true).assertIsDisplayed()
    }

    @Test
    fun `long CSV row is split for display but copied intact`() {
        val csv = "date,bpm\n" + "72,".repeat(5000)
        val (text, rows) = prepareViewerText(csv)
        assertEquals(csv, text)
        assertEquals(1024, rows.maxOf { it.length })
        assertEquals(csv.substringAfter('\n'), rows.drop(1).joinToString(""))
    }
}
