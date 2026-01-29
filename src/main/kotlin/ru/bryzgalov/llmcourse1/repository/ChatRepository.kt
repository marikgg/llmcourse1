package ru.bryzgalov.llmcourse1.repository

import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Query
import ru.bryzgalov.llmcourse1.entity.Chat
import java.util.*

interface ChatRepository: JpaRepository<Chat, UUID> {

    @Query("SELECT e.id FROM Chat e")
    fun findIds(): List<UUID>

}