package com.imanbarati.posmana

import org.json.JSONArray
import java.io.BufferedReader
import java.net.HttpURLConnection
import java.net.URL

data class PosItem(
    val id: Int,
    val title: String,
    val summary: String,
    val content: String,
    val link: String,
)

object PosmanaApi {
    // Verified live: posts and pages respond; the posmana_product type is not
    // currently exposed by this WordPress installation (rest_no_route).
    private const val BASE = "https://posmana.com/wp/index.php?rest_route=/wp/v2/"

    fun load(kind: String, page: Int = 1): List<PosItem> {
        val endpoint = URL("${BASE}${kind}&per_page=20&page=${page.coerceAtLeast(1)}&_fields=id,title,excerpt,content,link")
        val connection = endpoint.openConnection() as HttpURLConnection
        connection.requestMethod = "GET"
        connection.connectTimeout = 15_000
        connection.readTimeout = 15_000
        val body = connection.inputStream.bufferedReader().use(BufferedReader::readText)
        return parse(body)
    }

    internal fun parse(body: String): List<PosItem> {
        val array = JSONArray(body)
        return (0 until array.length()).map { index ->
            val item = array.getJSONObject(index)
            PosItem(
                id = item.optInt("id"),
                title = plain(item.optJSONObject("title")?.optString("rendered").orEmpty()),
                summary = plain(item.optJSONObject("excerpt")?.optString("rendered").orEmpty()),
                content = plain(item.optJSONObject("content")?.optString("rendered").orEmpty()),
                link = item.optString("link"),
            )
        }
    }

    internal fun plain(html: String): String = html
        .replace(Regex("<[^>]+>"), " ")
        .replace("&#8217;", "'")
        .replace("&amp;", "&")
        .replace(Regex("\\s+"), " ")
        .trim()
}
