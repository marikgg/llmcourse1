package ru.bryzgalov.llmcourse1.entity

import jakarta.persistence.*
import java.time.Instant
import java.util.UUID

@Entity
class Chat(
    @Id
    @Column(name = "id", nullable = false)
    val id: UUID = UUID.randomUUID(),

    @Column(name = "title", nullable = false)
    var title: String,

    @Column(name = "createdAt", nullable = false)
    val createdAt: Instant = Instant.now(),

    @OrderBy("createdAt ASC")
    @OneToMany(fetch = FetchType.EAGER, cascade = [CascadeType.ALL], orphanRemoval = true)
    @JoinColumn(name = "chat_id", nullable = false)
    val chatHistory: MutableList<ChatEntry> = mutableListOf(),
) {
    fun addChatEntry(chatEntry: ChatEntry) {
        this.chatHistory.add(chatEntry)
    }

    fun addChatEntries(chatEntries: List<ChatEntry>) {
        this.chatHistory.addAll(chatEntries)
    }


}