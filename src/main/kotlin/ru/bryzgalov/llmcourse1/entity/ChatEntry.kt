package ru.bryzgalov.llmcourse1.entity

import jakarta.persistence.*
import org.springframework.ai.chat.messages.AssistantMessage
import org.springframework.ai.chat.messages.Message
import org.springframework.ai.chat.messages.SystemMessage
import org.springframework.ai.chat.messages.UserMessage
import ru.bryzgalov.llmcourse1.entity.dto.RoleEnum
import java.time.Instant
import java.util.*

@Entity
@Table(name = "chat_entry")
class ChatEntry(
    @Id
    @Column(name = "id", nullable = false)
    val id: UUID = UUID.randomUUID(),

    @Column(name = "content", nullable = false)
    val content: String,

    @Enumerated(value = EnumType.STRING)
    @Column(name = "role", nullable = false)
    val role: RoleEnum,

    @Column(name = "created_at", nullable = false)
    val createdAt: Instant = Instant.now(),
) {
    fun toMessage(): Message {
        return when (this.role) {
            RoleEnum.USER -> UserMessage(this.content)
            RoleEnum.ASSISTANT -> AssistantMessage(this.content)
            RoleEnum.SYSTEM -> SystemMessage(this.content)
        }
    }
}