package ru.urfu.fakestore.ui

import android.content.ActivityNotFoundException
import android.content.Intent
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil.compose.AsyncImage

@Composable
fun ProfileScreen(model: ProfileViewModel, onEdit: () -> Unit, onPreview: (String) -> Unit) {
    val profile by model.profile.collectAsStateWithLifecycle()
    val busy by model.busy.collectAsStateWithLifecycle()
    val error by model.error.collectAsStateWithLifecycle()
    val resume by model.resume.collectAsStateWithLifecycle()
    val context = LocalContext.current

    LaunchedEffect(resume) {
        resume?.let { uri ->
            val intent = Intent(Intent.ACTION_VIEW).apply {
                setDataAndType(Uri.parse(uri), "application/pdf")
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }
            try {
                context.startActivity(intent)
            } catch (e: ActivityNotFoundException) {
                onPreview(uri)
            }
            model.consumeResume()
        }
    }

    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Avatar(profile.avatarUri, Modifier.size(140.dp))
        Text(profile.fullName.ifBlank { "Имя не указано" }, style = MaterialTheme.typography.headlineSmall)
        Button(onClick = onEdit, enabled = !busy, modifier = Modifier.fillMaxWidth()) {
            Text("Редактировать профиль")
        }
        Button(onClick = model::openResume, enabled = !busy, modifier = Modifier.fillMaxWidth()) {
            Text("Резюме")
        }
        if (busy) {
            CircularProgressIndicator()
            Text("Скачивание файла...")
        }
        error?.let { Text(it, color = MaterialTheme.colorScheme.error) }
    }
}

@Composable
fun EditProfileScreen(model: ProfileViewModel, onDone: () -> Unit) {
    val draft by model.draft.collectAsStateWithLifecycle()
    val busy by model.busy.collectAsStateWithLifecycle()
    val error by model.error.collectAsStateWithLifecycle()
    val saved by model.saved.collectAsStateWithLifecycle()
    var showSources by rememberSaveable { mutableStateOf(false) }
    var cameraUri by rememberSaveable { mutableStateOf<String?>(null) }

    val gallery = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        uri?.let { model.selectPhoto(it.toString()) }
    }
    val camera = rememberLauncherForActivityResult(ActivityResultContracts.TakePicture()) { success ->
        if (success) cameraUri?.let(model::cameraResult)
        cameraUri = null
    }

    LaunchedEffect(saved) {
        if (saved) {
            model.consumeSaved()
            onDone()
        }
    }

    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(20.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Avatar(draft.avatarUri, Modifier.size(140.dp).clickable(enabled = !busy) {
            showSources = true
        })
        TextButton(onClick = { showSources = true }, enabled = !busy) { Text("Изменить фото") }
        OutlinedTextField(
            value = draft.fullName,
            onValueChange = model::setName,
            label = { Text("ФИО") },
            enabled = !busy,
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )
        OutlinedTextField(
            value = draft.resumeUrl,
            onValueChange = model::setUrl,
            label = { Text("Ссылка на резюме (PDF)") },
            enabled = !busy,
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )
        Button(onClick = model::save, enabled = !busy, modifier = Modifier.fillMaxWidth()) {
            Text("Готово")
        }
        if (busy) CircularProgressIndicator()
        error?.let { Text(it, color = MaterialTheme.colorScheme.error) }
    }

    if (showSources) {
        AlertDialog(
            onDismissRequest = { showSources = false },
            title = { Text("Выбрать фото") },
            text = {
                Column {
                    TextButton(onClick = {
                        showSources = false
                        try {
                            gallery.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                        } catch (e: ActivityNotFoundException) {
                            model.showError("Галерея недоступна")
                        }
                    }) { Text("Галерея") }
                    TextButton(onClick = {
                        showSources = false
                        model.cameraUri()?.let { uri ->
                            cameraUri = uri
                            try {
                                camera.launch(Uri.parse(uri))
                            } catch (e: ActivityNotFoundException) {
                                cameraUri = null
                                model.showError("Камера недоступна")
                            }
                        }
                    }) { Text("Камера") }
                }
            },
            confirmButton = { TextButton(onClick = { showSources = false }) { Text("Отмена") } }
        )
    }
}

@Composable
private fun Avatar(uri: String, modifier: Modifier) {
    Box(
        modifier = modifier.clip(CircleShape).background(MaterialTheme.colorScheme.surfaceVariant),
        contentAlignment = Alignment.Center
    ) {
        if (uri.isBlank()) {
            Icon(Icons.Default.Person, contentDescription = "Аватарка", modifier = Modifier.size(76.dp))
        } else {
            AsyncImage(
                model = uri,
                contentDescription = "Аватарка",
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
        }
    }
}
