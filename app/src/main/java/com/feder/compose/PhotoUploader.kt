package com.feder.compose

import java.io.InputStream

object PhotoUploader {
    fun uploadPhoto(inputStream: InputStream, fileName: String, token: String, toUser: String = ""): String? {
        // Buffer fully so contentLength/available() is exact and no truncated JPEG reaches the server
        val bytes = inputStream.use { it.readBytes() }
        return FederFileUploader.uploadPhoto(bytes.inputStream(), fileName, token, toUser)
    }
}
