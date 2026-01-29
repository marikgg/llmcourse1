package ru.bryzgalov.llmcourse1.service

import org.springframework.ai.chat.memory.ChatMemory
import org.springframework.ai.chat.messages.Message
import org.springframework.stereotype.Component
import org.springframework.transaction.annotation.Propagation
import org.springframework.transaction.annotation.Transactional
import ru.bryzgalov.llmcourse1.config.props.ChatMemoryProp
import ru.bryzgalov.llmcourse1.entity.ChatEntry
import ru.bryzgalov.llmcourse1.entity.dto.RoleEnum
import ru.bryzgalov.llmcourse1.repository.ChatRepository
import java.util.UUID

@Component
class PostgresChatMemory(
    private val chatRepository: ChatRepository,
    private val transactionService: TransactionService,
    private val chatMemoryProp: ChatMemoryProp
) : ChatMemory {

    override fun add(conversationId: String, messages: List<Message>) {
        transactionService.doInTransaction {
            val chat = chatRepository.findById(UUID.fromString(conversationId)).orElseThrow()
            val chatEntries = messages.map {
                ChatEntry(
                    content = it.text,
                    role = RoleEnum.getRoleEnumValue(it.messageType.value)
                )
            }
            chat.addChatEntries(chatEntries)
        }
    }

    override fun get(conversationId: String): List<Message> {
        val chat = chatRepository.findById(UUID.fromString(conversationId)).orElseThrow()

        return chat.chatHistory
            .drop(0.coerceAtLeast(chat.chatHistory.size - chatMemoryProp.maxMessageSize))
            .map { it.toMessage() }
    }

    override fun clear(conversationId: String) {
        TODO("Not yet implemented")
    }

}
