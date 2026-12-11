package ru.mks14.notebook.data.exporter

import kotlin.test.Test
import kotlin.test.assertEquals

class ContentFormatterPlainTextTest {

    private val formatter = ContentFormatterPlainText()

    @Test
    fun `strips single paragraph markup`() {
        assertEquals("Привет", formatter("<p>Привет</p>"))
    }

    @Test
    fun `separates paragraphs with blank line`() {
        assertEquals("Первый\n\nВторой", formatter("<p>Первый</p><p>Второй</p>"))
    }

    @Test
    fun `separates heading and paragraph`() {
        assertEquals("Заголовок\n\nТекст", formatter("<h1>Заголовок</h1><p>Текст</p>"))
    }

    @Test
    fun `flattens inline markup`() {
        assertEquals(
            "Жирный и курсив",
            formatter("<p><b>Жирный</b> и <i>курсив</i></p>")
        )
    }

    @Test
    fun `keeps line breaks`() {
        assertEquals("Строка 1\nСтрока 2", formatter("<p>Строка 1<br>Строка 2</p>"))
    }

    @Test
    fun `keeps consecutive line breaks`() {
        assertEquals("A\n\nB", formatter("<p>A<br><br>B</p>"))
    }

    @Test
    fun `formats unordered list`() {
        assertEquals("• Один\n• Два", formatter("<ul><li>Один</li><li>Два</li></ul>"))
    }

    @Test
    fun `formats ordered list`() {
        assertEquals("1. Один\n2. Два", formatter("<ol><li>Один</li><li>Два</li></ol>"))
    }

    @Test
    fun `formats nested list with indentation`() {
        assertEquals(
            "• Родитель\n  • Ребёнок",
            formatter("<ul><li>Родитель<ul><li>Ребёнок</li></ul></li></ul>")
        )
    }

    @Test
    fun `formats blockquote as block`() {
        assertEquals("Цитата", formatter("<blockquote>Цитата</blockquote>"))
    }

    @Test
    fun `unwraps div and keeps inner blocks`() {
        assertEquals("A\n\nB", formatter("<div><p>A</p><p>B</p></div>"))
    }

    @Test
    fun `collapses repeated whitespace`() {
        assertEquals("Hello world", formatter("<p>Hello     world</p>"))
    }

    @Test
    fun `removes script and style content`() {
        val html = "<p>Текст</p><script>alert(1)</script><style>p{color:red}</style>"

        assertEquals("Текст", formatter(html))
    }

    @Test
    fun `recovers text from malformed html`() {
        assertEquals("Текст", formatter("<p>Текст"))
    }

    @Test
    fun `returns empty string for empty content`() {
        assertEquals("", formatter(""))
    }

    @Test
    fun `returns empty string for markup without text`() {
        assertEquals("", formatter("<p></p>"))
    }
}
