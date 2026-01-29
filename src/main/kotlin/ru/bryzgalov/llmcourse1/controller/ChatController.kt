package ru.bryzgalov.llmcourse1.controller

import org.springframework.stereotype.Controller
import org.springframework.ui.ModelMap
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestParam
import ru.bryzgalov.llmcourse1.dto.AIPrompt
import ru.bryzgalov.llmcourse1.service.ChatService
import java.util.*

@Controller
class ChatController(
    private val chatService: ChatService
) {

    @GetMapping("/")
    fun home(modelMap: ModelMap): String {
        modelMap.addAttribute(CHATS_ATTRIBUTE, chatService.getAllChats())
        return "chat"
    }

    @GetMapping("/chat/{id}")
    fun getChat(
        @PathVariable("id") id: UUID,
        modelMap: ModelMap
    ): String {
        modelMap.addAttribute(CHATS_ATTRIBUTE, chatService.getAllChats())
        modelMap.addAttribute(CHAT_ATTRIBUTE, chatService.getChat(id))

        return "chat"
    }

    @PostMapping("/chat/new")
    fun createChat(
        @RequestParam title: String
    ): String {
        val chat = chatService.createChat(
            title = title
        )

        return "redirect:/chat/${chat.id}"
    }

    @PostMapping("/chat/{id}/delete")
    fun deleteChat(
        @PathVariable("id") id: UUID
    ): String {
        chatService.deleteChat(id)

        return "redirect:/"
    }

    @PostMapping("/chat/{chatId}/entry")
    fun talkToModel(
        @PathVariable("chatId") chatId: UUID,
        @RequestParam promt: AIPrompt
    ) : String {
        chatService.talkToModel(
            chatId = chatId,
            aiPrompt = promt
        )

        return "redirect:/chat/${chatId}"
    }


    private companion object {
        const val CHATS_ATTRIBUTE = "chats"
        const val CHAT_ATTRIBUTE = "chat"
    }

}