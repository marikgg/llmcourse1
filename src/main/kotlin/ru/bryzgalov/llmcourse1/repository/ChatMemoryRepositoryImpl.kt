package ru.bryzgalov.llmcourse1.repository

import org.springframework.ai.chat.memory.ChatMemoryRepository
import org.springframework.ai.chat.messages.Message
import org.springframework.stereotype.Repository
import org.springframework.transaction.annotation.Transactional
import ru.bryzgalov.llmcourse1.entity.ChatEntry
import ru.bryzgalov.llmcourse1.entity.dto.RoleEnum
import java.util.*

@Repository
class ChatMemoryRepositoryImpl(
    private val chatRepository: ChatRepository
): ChatMemoryRepository {

    override fun findConversationIds(): List<String> =
        chatRepository.findIds().map { it.toString() }

    override fun findByConversationId(conversationId: String): List<Message> {
        val chat = chatRepository.findById(UUID.fromString(conversationId)).orElseThrow()
        return chat.chatHistory.map {
            it.toMessage()
        }
    }

    @Transactional
    override fun saveAll(conversationId: String, messages: MutableList<Message>) {
        val chat = chatRepository.findById(UUID.fromString(conversationId)).orElseThrow()

        val chatEntries = messages.map { message ->
            ChatEntry(
                content = message.text,
                role = RoleEnum.getRoleEnumValue(message.messageType.value)
            )
        }

        with(chat) {
            this.addChatEntries(chatEntries)
        }
    }

    override fun deleteByConversationId(conversationId: String) {
        TODO("Not yet implemented")
    }
}