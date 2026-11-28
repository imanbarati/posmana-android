package com.imanbarati.posmana

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject
import java.io.File

object PosmanaCache {
    internal fun serialize(items: List<PosItem>): String {
        val array = JSONArray()
        items.forEach { item ->
            val obj = JSONObject()
            obj.put("id", item.id)
            obj.put("title", item.title)
            obj.put("summary", item.summary)
            obj.put("content", item.content)
            obj.put("link", item.link)
            array.put(obj)
        }
        return array.toString()
    }

    internal fun deserialize(json: String): List<PosItem> {
        val array = JSONArray(json)
        return (0 until array.length()).map { index ->
            val item = array.getJSONObject(index)
            PosItem(
                id = item.optInt("id"),
                title = item.optString("title"),
                summary = item.optString("summary"),
                content = item.optString("content"),
                link = item.optString("link"),
            )
        }
    }

    fun save(context: Context, kind: String, items: List<PosItem>) {
        File(context.filesDir, "posmana_${kind}.json").writeText(serialize(items), Charsets.UTF_8)
    }

    fun load(context: Context, kind: String): List<PosItem> = try {
        val file = File(context.filesDir, "posmana_${kind}.json")
        if (file.exists()) deserialize(file.readText(Charsets.UTF_8)) else emptyList()
    } catch (_: Exception) {
        emptyList()
    }
}
