package com.example.bladebarber.features.shared.presentation.views

import android.net.Uri
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.example.bladebarber.R
import com.example.bladebarber.features.shared.data.datasources.remote.createPostImagePart
import okhttp3.MultipartBody

@Composable
fun ProfilePhotoEditor(
    currentPhoto: String?,
    isBusy: Boolean,
    onUpload: (MultipartBody.Part) -> Unit,
    onError: (String) -> Unit
) {
    val context = LocalContext.current
    var selectedImage by remember { mutableStateOf<Uri?>(null) }

    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Text(stringResource(R.string.profile_photo))
        currentPhoto?.takeIf { it.isNotBlank() }?.let { PostImage(it) }
        PostImagePicker(selectedImage) { selectedImage = it }
        Button(
            enabled = selectedImage != null && !isBusy,
            onClick = {
                val uri = selectedImage ?: return@Button
                try {
                    onUpload(context.createPostImagePart(uri))
                    selectedImage = null
                } catch (exception: IllegalArgumentException) {
                    onError(exception.message ?: context.getString(R.string.error_unexpected))
                }
            },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(stringResource(R.string.save_changes))
        }
    }
}
