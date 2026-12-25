package com.feder.compose.data.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "messages")
data class MessageEntity(
    @PrimaryKey val id: Long,
    val fromUser: String,
    val toUser: String,
    val text: String,
    val timeVal: Long,
    val isRead: Boolean = false,
    val messageType: String = "text",
    val stickerId: String? = null,
    val stickerText: String? = null,
    val isStarred: Boolean = false,
    val posX: Float? = null,
    val posY: Float? = null,
    val imageUrls: String? = null,
    val reactionsJson: String? = null
)


// Extension функция для парсинга imageUrls из строки в список
fun String?.parseImageUrls(): List<String> {
    if (this == null) return emptyList()
    // Если строка в формате JSON-массива ["url1","url2"]
    if (this.startsWith("[") && this.endsWith("]")) {
        return this.trim('[', ']').split(",").map { it.trim().trim('"') }.filter { it.isNotEmpty() }
    }
    // Если строка в формате url1,url2
    if (this.contains(",")) {
        return this.split(",").map { it.trim() }.filter { it.isNotEmpty() }
    }
    // Если одиночный URL
    return listOf(this.trim())
}
