package com.feder.compose.repository
import com.feder.compose.data.ChatDao
import com.feder.compose.data.MessageDao
import com.feder.compose.data.entity.ChatEntity
import com.feder.compose.data.entity.MessageEntity

    suspend fun getReactions(id: Long): List<com.feder.compose.ui.screen.Reaction> {
        val msg = messageDao.getMessage(id) ?: return emptyList()
        val json = msg.reactionsJson ?: return emptyList()
        return try {
            val arr = com.google.gson.JsonParser.parseString(json).asJsonArray
            arr.map { it.asJsonObject }.map {
                com.feder.compose.ui.screen.Reaction(
                    emoji = it.get("emoji")?.asString ?: "",
                    users = listOf(it.get("user")?.asString ?: ""),
                    count = 1,
                    me = false
                )
            }
        } catch (_: Exception) { emptyList() }
    }

class ChatRepository(
    private val messageDao: MessageDao,
    private val chatDao: ChatDao
) {
    suspend fun getMessages(me: String, user: String): List<MessageEntity> {
        return messageDao.getMessages(me, user)
    }
    suspend fun saveMessages(messages: List<MessageEntity>) {
        messageDao.insertAll(messages)
    }
    suspend fun saveMessage(message: MessageEntity) {
        messageDao.insert(message)
    }

    suspend fun deleteMessage(id: Long) {
        messageDao.deleteById(id)
    }
    suspend fun getChats(): List<ChatEntity> {
        return chatDao.getChats()
    }
    suspend fun saveChats(chats: List<ChatEntity>) {
        chatDao.insertAll(chats)
    }
    suspend fun saveChat(chat: ChatEntity) {
        chatDao.insert(chat)
    }
    suspend fun updateLastMessage(username: String, lastMessage: String, lastTime: Long) {
        chatDao.updateLastMessage(username, lastMessage, lastTime)
    }
    suspend fun markRead(username: String) {
        chatDao.markRead(username)
        messageDao.markRead(username, username)
    }
    suspend fun updateReactions(id: Long, json: String?) {
        messageDao.updateReactions(id, json)
    }

    suspend fun deleteConversation(username: String, me: String) {
        messageDao.deleteConversation(me, username)
        chatDao.deleteByUsername(username)
    }

    suspend fun clearMessages() {
        messageDao.clearAll()
    }
}
