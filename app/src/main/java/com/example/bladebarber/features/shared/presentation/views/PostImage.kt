package com.example.bladebarber.features.shared.presentation.views

import android.graphics.BitmapFactory
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.produceState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.res.stringResource
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.padding
import com.example.bladebarber.BuildConfig
import com.example.bladebarber.R
import com.example.bladebarber.core.theme.BladeDarkBg
import com.example.bladebarber.core.theme.BladeTextSecondary
import java.io.IOException
import java.net.URL
import java.net.URLConnection
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

@Composable
fun PostImagePicker(selectedImage: Uri?, onImageSelected: (Uri?) -> Unit) {
    val picker = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) {
        onImageSelected(it)
    }
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        OutlinedButton(onClick = { picker.launch("image/*") }) {
            Text(
                stringResource(
                    if (selectedImage == null) R.string.workflow_photo_add else R.string.workflow_photo_change
                )
            )
        }
        selectedImage?.let {
            Text(stringResource(R.string.workflow_photo_selected), color = BladeTextSecondary, fontSize = 12.sp)
            OutlinedButton(onClick = { onImageSelected(null) }) {
                Text(stringResource(R.string.workflow_photo_remove))
            }
        }
    }
}

@Composable
fun PostImage(path: String) {
    val imageState = produceState<Pair<Boolean, android.graphics.Bitmap?>>(
        initialValue = false to null,
        path
    ) {
        value = withContext(Dispatchers.IO) {
            try {
                val imageUrl = if (path.startsWith("http://") || path.startsWith("https://")) {
                    path
                } else {
                    BuildConfig.API_BASE_URL + path
                }
                val connection: URLConnection = URL(imageUrl).openConnection()
                connection.connectTimeout = 5_000
                connection.readTimeout = 8_000
                connection.getInputStream().use { stream ->
                    true to BitmapFactory.decodeStream(stream)
                }
            } catch (exception: IOException) {
                true to null
            }
        }
    }
    Box(
        Modifier.fillMaxWidth()
            .heightIn(min = 120.dp, max = 360.dp)
            .clip(RoundedCornerShape(10.dp))
            .background(BladeDarkBg)
            .padding(4.dp),
        contentAlignment = Alignment.Center
    ) {
        val (loaded, bitmap) = imageState.value
        if (!loaded) {
            Text(stringResource(R.string.workflow_photo_loading), color = BladeTextSecondary, fontSize = 13.sp)
        } else if (bitmap == null) {
            Text(stringResource(R.string.workflow_photo_load_error), color = BladeTextSecondary, fontSize = 13.sp)
        } else {
            Image(
                bitmap = bitmap.asImageBitmap(),
                contentDescription = stringResource(R.string.workflow_photo_description),
                modifier = Modifier.fillMaxWidth(),
                contentScale = ContentScale.Fit
            )
        }
    }
}
