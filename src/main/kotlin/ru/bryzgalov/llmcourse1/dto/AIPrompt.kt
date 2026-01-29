package ru.bryzgalov.llmcourse1.dto

sealed interface AIMessageContent {
    val text: String
}

@JvmInline
value class AIResponse(override val text: String) : AIMessageContent

@JvmInline
value class AIPrompt(override val text: String) : AIMessageContent