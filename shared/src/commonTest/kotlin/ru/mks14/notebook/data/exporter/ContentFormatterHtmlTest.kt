package ru.mks14.notebook.data.exporter

import kotlin.test.Test
import kotlin.test.assertEquals

class ContentFormatterHtmlTest {

    private val formatter = ContentFormatterHtml()

    @Test
    fun `returns content unchanged`() {
        val content = "<h1>Заголовок</h1><p>Текст с <b>выделением</b></p>"

        assertEquals(content, formatter(content))
    }

    @Test
    fun `returns empty string for empty content`() {
        assertEquals("", formatter(""))
    }

    @Test
    fun `keeps whitespace as is`() {
        val content = "  <p>Текст</p>\n"

        assertEquals(content, formatter(content))
    }
}
