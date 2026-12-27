package com.example.stayease.data.cloudinary

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import androidx.core.net.toUri
import java.io.ByteArrayOutputStream
import java.io.DataOutputStream
import java.io.IOException
import java.net.HttpURLConnection
import java.net.URL
import java.util.UUID
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject

/**
 * Lightweight unsigned multipart uploader for Cloudinary's REST Upload API.
 * Requires no extra SDK dependency and no API secret on the client.
 */
class CloudinaryImageUploader(
    private val context: Context,
) {
    /**
     * Uploads a local Android image URI (`content://` or `file://`) to Cloudinary
     * and returns its HTTPS `secure_url`. Already-remote HTTP(S) URLs are returned unchanged.
     */
    suspend fun uploadImageIfLocal(
        rawUri: String,
        folder: String = CloudinaryConfig.BASE_FOLDER,
    ): String = withContext(Dispatchers.IO) {
        if (rawUri.startsWith("http://", ignoreCase = true) ||
            rawUri.startsWith("https://", ignoreCase = true)
        ) {
            return@withContext rawUri
        }

        if (!CloudinaryConfig.isConfigured) {
            throw IllegalStateException(
                "Cloudinary is not configured yet. Add your Cloud Name and unsigned Upload Preset in CloudinaryConfig.kt."
            )
        }

        val uri = rawUri.toUri()
        val imageBytes = readAndCompressImage(uri)
        val fileName = "${UUID.randomUUID()}.jpg"
        uploadMultipart(
            imageBytes = imageBytes,
            fileName = fileName,
            folder = folder,
        )
    }

    private fun readAndCompressImage(uri: Uri): ByteArray {
        val rawBytes = context.contentResolver.openInputStream(uri)?.use { it.readBytes() }
            ?: throw IOException("Could not read selected image from device.")

        // Downscale & JPEG-compress large camera images to save bandwidth on Cloudinary's free tier
        val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        BitmapFactory.decodeByteArray(rawBytes, 0, rawBytes.size, bounds)
        if (bounds.outWidth <= 0 || bounds.outHeight <= 0) {
            return rawBytes
        }

        val sampleSize = calculateInSampleSize(
            width = bounds.outWidth,
            height = bounds.outHeight,
            maxDimension = MAX_IMAGE_DIMENSION,
        )
        val decodeOpts = BitmapFactory.Options().apply { inSampleSize = sampleSize }
        val bitmap = BitmapFactory.decodeByteArray(rawBytes, 0, rawBytes.size, decodeOpts)
            ?: return rawBytes

        return try {
            val scaled = scaleBitmapIfNeeded(bitmap, MAX_IMAGE_DIMENSION)
            try {
                ByteArrayOutputStream().use { out ->
                    scaled.compress(Bitmap.CompressFormat.JPEG, JPEG_QUALITY, out)
                    out.toByteArray()
                }
            } finally {
                if (scaled !== bitmap) scaled.recycle()
            }
        } finally {
            bitmap.recycle()
        }
    }

    private fun uploadMultipart(
        imageBytes: ByteArray,
        fileName: String,
        folder: String,
    ): String {
        val boundary = "----StayEaseCloudinary${UUID.randomUUID().toString().replace("-", "")}"
        val endpoint = URL(
            "https://api.cloudinary.com/v1_1/${CloudinaryConfig.CLOUD_NAME}/image/upload"
        )
        val connection = (endpoint.openConnection() as HttpURLConnection).apply {
            requestMethod = "POST"
            doInput = true
            doOutput = true
            useCaches = false
            connectTimeout = CONNECT_TIMEOUT_MS
            readTimeout = READ_TIMEOUT_MS
            setRequestProperty("Content-Type", "multipart/form-data; boundary=$boundary")
        }

        try {
            DataOutputStream(connection.outputStream).use { output ->
                writeFormField(output, boundary, "upload_preset", CloudinaryConfig.UPLOAD_PRESET)
                if (folder.isNotBlank()) {
                    writeFormField(output, boundary, "folder", folder)
                }
                writeFileField(
                    output = output,
                    boundary = boundary,
                    fieldName = "file",
                    fileName = fileName,
                    mimeType = "image/jpeg",
                    bytes = imageBytes,
                )
                output.writeBytes("--$boundary--\r\n")
                output.flush()
            }

            val statusCode = connection.responseCode
            val responseStream = if (statusCode in 200..299) {
                connection.inputStream
            } else {
                connection.errorStream
            }
            val responseBody = responseStream?.bufferedReader()?.use { it.readText() }.orEmpty()

            if (statusCode !in 200..299) {
                val errorDetail = runCatching {
                    JSONObject(responseBody).optJSONObject("error")?.optString("message")
                }.getOrNull()?.takeIf { it.isNotBlank() }
                throw IOException(
                    errorDetail ?: "Cloudinary upload failed (HTTP $statusCode)."
                )
            }

            val json = JSONObject(responseBody)
            val secureUrl = json.optString("secure_url")
            if (secureUrl.isBlank()) {
                throw IOException("Cloudinary response did not include an image URL.")
            }
            return secureUrl
        } finally {
            connection.disconnect()
        }
    }

    private fun writeFormField(
        output: DataOutputStream,
        boundary: String,
        name: String,
        value: String,
    ) {
        output.writeBytes("--$boundary\r\n")
        output.writeBytes("Content-Disposition: form-data; name=\"$name\"\r\n\r\n")
        output.write(value.toByteArray(Charsets.UTF_8))
        output.writeBytes("\r\n")
    }

    private fun writeFileField(
        output: DataOutputStream,
        boundary: String,
        fieldName: String,
        fileName: String,
        mimeType: String,
        bytes: ByteArray,
    ) {
        output.writeBytes("--$boundary\r\n")
        output.writeBytes(
            "Content-Disposition: form-data; name=\"$fieldName\"; filename=\"$fileName\"\r\n"
        )
        output.writeBytes("Content-Type: $mimeType\r\n\r\n")
        output.write(bytes)
        output.writeBytes("\r\n")
    }

    private fun calculateInSampleSize(width: Int, height: Int, maxDimension: Int): Int {
        var inSampleSize = 1
        val halfW = width / 2
        val halfH = height / 2
        while (halfW / inSampleSize >= maxDimension || halfH / inSampleSize >= maxDimension) {
            inSampleSize *= 2
        }
        return inSampleSize.coerceAtLeast(1)
    }

    private fun scaleBitmapIfNeeded(bitmap: Bitmap, maxDimension: Int): Bitmap {
        val largest = maxOf(bitmap.width, bitmap.height)
        if (largest <= maxDimension) return bitmap
        val ratio = maxDimension.toFloat() / largest.toFloat()
        val targetW = (bitmap.width * ratio).toInt().coerceAtLeast(1)
        val targetH = (bitmap.height * ratio).toInt().coerceAtLeast(1)
        return Bitmap.createScaledBitmap(bitmap, targetW, targetH, true)
    }

    companion object {
        private const val MAX_IMAGE_DIMENSION = 1600
        private const val JPEG_QUALITY = 84
        private const val CONNECT_TIMEOUT_MS = 20_000
        private const val READ_TIMEOUT_MS = 45_000
    }
}
