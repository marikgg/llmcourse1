package ru.bryzgalov.llmcourse1.repository

import org.springframework.data.jpa.repository.JpaRepository
import ru.bryzgalov.llmcourse1.entity.LoadedDocument
import java.util.UUID

interface LoadedDocumentRepository: JpaRepository<LoadedDocument, UUID> {
    fun existsByFilenameAndContentHash(filename: String, contentHash: String): Boolean
}