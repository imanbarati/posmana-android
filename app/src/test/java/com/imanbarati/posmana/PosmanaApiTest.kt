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
    fun collapses_whitespace() {
        assertEquals("one two", PosmanaApi.plain("  one\n\n  two  "))
    }
}
