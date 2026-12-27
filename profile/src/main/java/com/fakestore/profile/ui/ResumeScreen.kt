package com.fakestore.profile.ui

import com.fakestore.core.LoadState
import com.fakestore.core.LoadingScreen
import android.graphics.Bitmap
import android.graphics.Color
import android.graphics.pdf.PdfRenderer
import android.net.Uri
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

private data class PdfPage(val bitmap: Bitmap, val count: Int)

@Composable
fun ResumeScreen(uri: String) {
    val context = LocalContext.current
    var index by rememberSaveable(uri) { mutableStateOf(0) }
    val state by produceState<LoadState<PdfPage>>(LoadState.Loading, uri, index) {
        value = LoadState.Loading
        value = try {
            val page = withContext(Dispatchers.IO) {
                val descriptor = context.contentResolver.openFileDescriptor(Uri.parse(uri), "r")
                    ?: error("Файл не найден")
                PdfRenderer(descriptor).use { renderer ->
                    renderer.openPage(index).use { pdfPage ->
                        val scale = 1200f / maxOf(pdfPage.width, pdfPage.height)
                        val bitmap = Bitmap.createBitmap(
                            (pdfPage.width * scale).toInt().coerceAtLeast(1),
                            (pdfPage.height * scale).toInt().coerceAtLeast(1),
                            Bitmap.Config.ARGB_8888
                        )
                        bitmap.eraseColor(Color.WHITE)
                        pdfPage.render(bitmap, null, null, PdfRenderer.Page.RENDER_MODE_FOR_DISPLAY)
                        PdfPage(bitmap, renderer.pageCount)
                    }
                }
            }
            LoadState.Success(page)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            LoadState.Error("Не удалось открыть PDF")
        }
    }

    when (val result = state) {
        LoadState.Loading -> LoadingScreen()
        is LoadState.Error -> Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Text(result.message)
        }
        is LoadState.Success -> Column(Modifier.fillMaxSize().padding(12.dp)) {
            Image(
                bitmap = result.data.bitmap.asImageBitmap(),
                contentDescription = "Страница ${index + 1}",
                modifier = Modifier.weight(1f).fillMaxWidth()
            )
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically) {
                Button(onClick = { index-- }, enabled = index > 0) { Text("Назад") }
                Text("${index + 1} / ${result.data.count}")
                Button(onClick = { index++ }, enabled = index < result.data.count - 1) { Text("Далее") }
            }
        }
    }
}
