package ru.bryzgalov.llmcourse1.entity

import jakarta.persistence.Column
import jakarta.persistence.Entity
import jakarta.persistence.Id
import jakarta.persistence.Table
import java.time.Instant
import java.util.*

@Entity
@Table(name = "loaded_document")
class LoadedDocument (
    @Id
    @Column(name = "id", nullable = false)
    val id: UUID = UUID.randomUUID(),
    val contentHash: String,
    val filename: String,
    val documentType: String,
    val loadedAt: Instant = Instant.now(),
    val chunkCount: Int
)