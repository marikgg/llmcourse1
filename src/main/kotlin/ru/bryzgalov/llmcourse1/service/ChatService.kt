package ru.bryzgalov.llmcourse1.service

import org.springframework.ai.chat.client.ChatClient
import org.springframework.ai.chat.memory.ChatMemory
import org.springframework.data.domain.Sort
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter
import ru.bryzgalov.llmcourse1.dto.AIMessageContent
import ru.bryzgalov.llmcourse1.dto.AIPrompt
import ru.bryzgalov.llmcourse1.dto.AIResponse
import ru.bryzgalov.llmcourse1.entity.Chat
import ru.bryzgalov.llmcourse1.entity.ChatEntry
import ru.bryzgalov.llmcourse1.entity.dto.RoleEnum
import ru.bryzgalov.llmcourse1.repository.ChatRepository
import java.util.*

@Service
class ChatService(
    private val chatRepository: ChatRepository,
    private val chatClient: ChatClient,
    private val transactionService: TransactionService
) {

    fun getAllChats(): List<Chat> =
        chatRepository.findAll(Sort.by(Sort.Direction.DESC, "createdAt"))

    fun getChat(id: UUID): Chat =
        chatRepository.findById(id).orElseThrow {
            error("Chat with id $id does not exist")
        }

    @Transactional
    fun createChat(title: String): Chat {
        val newChat = Chat(
            title = title
        )

        chatRepository.save(newChat)

        return newChat
    }

    @Transactional
    fun deleteChat(id: UUID) {
        chatRepository.deleteById(id)
    }

    fun talkToModel(
        chatId: UUID,
        aiPrompt: AIPrompt
    ) {
        addChatEntry(
            chatId = chatId,
            content = aiPrompt,
            role = RoleEnum.USER
        )

        val result = chatClient.prompt().user(aiPrompt.text).call().content() ?: error("Model return null result")

        addChatEntry(
            chatId = chatId,
            content = AIResponse(result),
            role = RoleEnum.SYSTEM
        )
    }

    fun proceedInteractionWithStreaming(chatId: UUID, promt: AIPrompt): SseEmitter {
        val emitter = SseEmitter(0L)
        val resultResponseBuilder = StringBuilder()

        chatClient.prompt()
            .user(promt.text)
            .advisors { advisorSpec ->
                advisorSpec.params(
                    mapOf(
                        ChatMemory.CONVERSATION_ID to chatId.toString()
                    )
                )
            }
            .stream()
            .chatResponse()
            .doOnNext { response ->
                val token = response.result.output

                emitter.send(
                    token
                )
                resultResponseBuilder.append(token.text ?: error("Model return null result"))
            }
            .doOnError { error ->
                emitter.completeWithError(error)
            }
            .doOnComplete {
                emitter.complete()
            }
            .subscribe()

        return emitter
    }

    private fun addChatEntry(
        chatId: UUID,
        content: AIMessageContent,
        role: RoleEnum
    ) {
        transactionService.doInTransaction {
            val chat = chatRepository.findById(chatId).orElseThrow()
            val chatEntry = ChatEntry(
                content = content.text,
                role = role,
                //chat = chat
            )
            chat.addChatEntry(chatEntry)
        }
    }
}