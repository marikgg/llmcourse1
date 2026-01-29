package ru.bryzgalov.llmcourse1.controller

import org.springframework.http.MediaType
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.RequestParam
import org.springframework.web.bind.annotation.RestController
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter
import ru.bryzgalov.llmcourse1.dto.AIPrompt
import ru.bryzgalov.llmcourse1.service.ChatService
import java.util.*

@RestController
class StreamingChatController(
    private val chatService: ChatService,
) {

    @GetMapping("/chat-stream/{chatId}", produces = [MediaType.TEXT_EVENT_STREAM_VALUE])
    fun talkToModel(
        @PathVariable("chatId") chatId: UUID,
        @RequestParam prompt: String
    ) : SseEmitter =
        chatService.proceedInteractionWithStreaming(
            chatId = chatId,
            promt = AIPrompt(prompt)
        )

}