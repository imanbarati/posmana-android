package com.imanbarati.posmana

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.ui.window.Dialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { PosmanaApp() }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PosmanaApp() {
    val context = LocalContext.current
    var tab by remember { mutableIntStateOf(0) }
    var reload by remember { mutableIntStateOf(0) }
    var items by remember { mutableStateOf<List<PosItem>>(emptyList()) }
    var loading by remember { mutableStateOf(true) }
    var error by remember { mutableStateOf<String?>(null) }
    var query by remember { mutableStateOf("") }
    var page by remember { mutableIntStateOf(1) }
    var hasMore by remember { mutableStateOf(true) }
    var selected by remember { mutableStateOf<PosItem?>(null) }
    val kind = if (tab == 0) "posts" else "pages"
    val filtered = if (query.isBlank()) items else items.filter {
        it.title.contains(query, ignoreCase = true) || it.summary.contains(query, ignoreCase = true)
    }

    LaunchedEffect(kind, reload, page) {
        error = null
        if (page == 1 && items.isEmpty()) {
            val cached = withContext(Dispatchers.IO) { PosmanaCache.load(context, kind) }
            if (cached.isNotEmpty()) {
                items = cached
                loading = false
            } else {
                loading = true
            }
        } else {
            loading = true
        }
        try {
            val result = withContext(Dispatchers.IO) { PosmanaApi.load(kind, page) }
            items = if (page == 1) result else items + result
            hasMore = result.size == 20
            withContext(Dispatchers.IO) { PosmanaCache.save(context, kind, items) }
        } catch (exception: Exception) {
            error = if (items.isNotEmpty()) {
                "اتصال برقرار نشد؛ محتوای ذخیره شده نمایش داده می شود."
            } else {
                exception.message ?: "خطا در اتصال به سایت"
            }
        } finally {
            loading = false
        }
    }

    MaterialTheme {
        Scaffold(topBar = { TopAppBar(title = { Text("پوزمانا") }) }) { padding ->
            Column(Modifier.padding(padding)) {
                TabRow(selectedTabIndex = tab) {
                    Tab(selected = tab == 0, onClick = { tab = 0; page = 1; query = "" }, text = { Text("نوشته ها") })
                    Tab(selected = tab == 1, onClick = { tab = 1; page = 1; query = "" }, text = { Text("صفحات") })
                }
                OutlinedTextField(
                    value = query,
                    onValueChange = { query = it },
                    label = { Text("جستجو") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp),
                )
                when {
                    loading -> Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator()
                    }
                    error != null && filtered.isEmpty() -> Column(
                        Modifier.fillMaxSize().padding(24.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        Text(error.orEmpty())
                        Button(onClick = { reload += 1 }) { Text("دوباره تلاش کنید") }
                    }
                    filtered.isEmpty() -> Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Text("موردی برای نمایش نیست")
                    }
                    else -> Column(Modifier.fillMaxSize()) {
                        if (error != null) {
                            Text(
                                error.orEmpty(),
                                color = MaterialTheme.colorScheme.error,
                                style = MaterialTheme.typography.bodySmall,
                                modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
                            )
                        }
                        ItemList(filtered, hasMore, { selected = it }) { page += 1 }
                    }
                }
                selected?.let { DetailDialog(it) { selected = null } }
            }
        }
    }
}

@Composable
private fun ItemList(
    items: List<PosItem>,
    hasMore: Boolean,
    onSelect: (PosItem) -> Unit,
    onLoadMore: () -> Unit,
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        contentPadding = androidx.compose.foundation.layout.PaddingValues(16.dp),
    ) {
        items(items, key = { it.id }) { item ->
            Card(Modifier.fillMaxWidth().clickable { onSelect(item) }) {
                Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(item.title, style = MaterialTheme.typography.titleMedium)
                    if (item.summary.isNotBlank()) {
                        Text(item.summary, style = MaterialTheme.typography.bodyMedium)
                    }
                }
            }
        }
        if (hasMore) {
            item(key = "load-more") {
                Button(onClick = onLoadMore, modifier = Modifier.fillMaxWidth()) {
                    Text("بارگذاری بیشتر")
                }
            }
        }
    }
}

@Composable
private fun DetailDialog(item: PosItem, onDismiss: () -> Unit) {
    val uriHandler = LocalUriHandler.current
    Dialog(onDismissRequest = onDismiss) {
        Card(Modifier.fillMaxWidth().padding(16.dp)) {
            Column(Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text(item.title, style = MaterialTheme.typography.titleLarge)
                Text(
                    item.content.ifBlank { item.summary },
                    style = MaterialTheme.typography.bodyMedium,
                    modifier = Modifier.verticalScroll(rememberScrollState()).weight(1f, fill = false),
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End,
                ) {
                    TextButton(onClick = onDismiss) { Text("بستن") }
                    if (item.link.isNotBlank()) {
                        TextButton(onClick = { uriHandler.openUri(item.link) }) { Text("باز کردن در مرورگر") }
                    }
                }
            }
        }
    }
}
