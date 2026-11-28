package com.imanbarati.posmana

import org.junit.Assert.assertEquals
import org.junit.Test

class PosmanaApiTest {
    @Test
    fun strips_html_and_decodes_common_entities() {
        assertEquals(
            "دستگاه پوز با قیمت شفاف",
            PosmanaApi.plain("<p>دستگاه پوز <strong>با</strong> قیمت شفاف</p>"),
        )
        assertEquals("It's & clear", PosmanaApi.plain("It&#8217;s &amp; clear"))
    }

    @Test
    fun parses_rest_items() {
        val json = """[{"id":7,"title":{"rendered":"<p>پوز</p>"},"excerpt":{"rendered":"<p>قیمت شفاف</p>"},"content":{"rendered":"<p>جزئیات</p>"},"link":"https://posmana.com/wp/?p=7"}]"""
        val items = PosmanaApi.parse(json)
        assertEquals(1, items.size)
        assertEquals("پوز", items[0].title)
        assertEquals("قیمت شفاف", items[0].summary)
        assertEquals("جزئیات", items[0].content)
        assertEquals("https://posmana.com/wp/?p=7", items[0].link)
    }

    @Test
    fun collapses_whitespace() {
        assertEquals("one two", PosmanaApi.plain("  one\n\n  two  "))
    }
}
