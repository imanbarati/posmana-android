package com.imanbarati.posmana

import org.junit.Assert.assertEquals
import org.junit.Test

class PosmanaCacheTest {
    @Test
    fun round_trips_items() {
        val original = listOf(
            PosItem(1, "پوز", "قیمت شفاف", "جزئیات", "https://posmana.com/wp/?p=1"),
            PosItem(2, "دستگاه", "خلاصه", "متن کامل", "https://posmana.com/wp/?p=2"),
        )
        val restored = PosmanaCache.deserialize(PosmanaCache.serialize(original))
        assertEquals(original, restored)
    }

    @Test
    fun reads_empty_json_as_empty_list() {
        assertEquals(emptyList<PosItem>(), PosmanaCache.deserialize("[]"))
    }
}
