package ru.bryzgalov.llmcourse1.config.props

import org.springframework.boot.context.properties.ConfigurationProperties

@ConfigurationProperties(prefix = "chat")
data class ChatMemoryProp(
    val maxMessageSize: Int
)