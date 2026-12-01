package com.example.bladebarber.features.shared.data.datasources.remote

import android.content.Context
import android.net.Uri
import java.io.ByteArrayOutputStream
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.MultipartBody
import okhttp3.RequestBody.Companion.toRequestBody

private const val MAX_IMAGE_BYTES = 2 * 1024 * 1024

fun Context.createPostImagePart(uri: Uri): MultipartBody.Part {
    val mimeType = contentResolver.getType(uri)
    val extension = when (mimeType) {
        "image/jpeg" -> "jpg"
        "image/png" -> "png"
        "image/webp" -> "webp"
        else -> throw IllegalArgumentException("Selecciona una imagen JPG, PNG o WebP.")
    }
    val imageBytes = contentResolver.openInputStream(uri)?.use { input ->
        val output = ByteArrayOutputStream()
        val buffer = ByteArray(8 * 1024)
        var totalBytes = 0
        while (true) {
            val count = input.read(buffer)
            if (count < 0) break
            totalBytes += count
            require(totalBytes <= MAX_IMAGE_BYTES) { "La imagen no puede superar 2 MB." }
            output.write(buffer, 0, count)
        }
        output.toByteArray()
    } ?: throw IllegalArgumentException("No se pudo leer la imagen seleccionada.")

    return MultipartBody.Part.createFormData(
        "image",
        "post-image.$extension",
        imageBytes.toRequestBody(mimeType.toMediaTypeOrNull())
    )
}
