package ru.bryzgalov.llmcourse1.entity.dto

import org.springframework.ai.chat.messages.AssistantMessage
import org.springframework.ai.chat.messages.Message
import org.springframework.ai.chat.messages.SystemMessage
import org.springframework.ai.chat.messages.UserMessage

enum class RoleEnum(val role: String) {
    USER("user") {
        override fun toMessage(content: String): Message =
            UserMessage(content)
    },
    ASSISTANT("assistant") {
        override fun toMessage(content: String): Message =
            AssistantMessage(content)
    },
    SYSTEM("system") {
        override fun toMessage(content: String): Message =
            SystemMessage(content)
    };

    companion object {
        fun getRoleEnumValue(role: String): RoleEnum =
            entries.single { it.role == role }
    }

    abstract fun toMessage(content: String): Message
}