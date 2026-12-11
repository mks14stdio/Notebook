package ru.mks14.notebook.data.di

import ru.mks14.notebook.data.exporter.ContentFormatterHtml
import ru.mks14.notebook.data.exporter.ContentFormatterPlainText
import ru.mks14.notebook.domain.formatter.FormatType
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs
import kotlin.test.assertNotNull

class ContentFormatFactoryImplTest {

    private val factory = ContentFormatFactoryImpl()

    @Test
    fun `returns html formatter for html format`() {
        assertIs<ContentFormatterHtml>(factory[FormatType.Html])
    }

    @Test
    fun `returns plain text formatter for plain text format`() {
        assertIs<ContentFormatterPlainText>(factory[FormatType.PlainText])
    }

    @Test
    fun `html formatter returns content unchanged`() {
        val content = "<p>Hello <b>world</b></p>"

        assertEquals(content, factory[FormatType.Html](content))
    }

    @Test
    fun `plain text formatter converts html to text`() {
        assertEquals("Hello world", factory[FormatType.PlainText]("<p>Hello <b>world</b></p>"))
    }

    @Test
    fun `maps every format type to a formatter`() {
        FormatType.entries.forEach { type ->
            assertNotNull(factory[type], "No formatter for $type")
        }
    }
}
