package ru.bryzgalov.llmcourse1.service

import org.springframework.ai.reader.TextReader
import org.springframework.ai.transformer.splitter.TokenTextSplitter
import org.springframework.ai.vectorstore.VectorStore
import org.springframework.boot.CommandLineRunner
import org.springframework.core.io.Resource
import org.springframework.core.io.support.ResourcePatternResolver
import org.springframework.stereotype.Service
import org.springframework.util.DigestUtils
import ru.bryzgalov.llmcourse1.entity.LoadedDocument
import ru.bryzgalov.llmcourse1.repository.LoadedDocumentRepository

@Service
class DocumentLoaderService(
    private val loadedDocumentRepository: LoadedDocumentRepository,
    private val vectorStore: VectorStore,
    private val resolver: ResourcePatternResolver
) : CommandLineRunner {

    override fun run(vararg args: String?) {
        val resources = resolver.getResources("classpath:/knowledgebase/**/*.txt").toList()

        resources
            .map { resource: Resource ->
                resource to calcContentHash(resource)
            }
            .filter { resourceToHash ->
                !loadedDocumentRepository.existsByFilenameAndContentHash(
                    resourceToHash.first.filename ?: error("File name does not exist"),
                    resourceToHash.second
                )
            }
            .forEach { resourceToHash ->
                val resource = resourceToHash.first
                val documents =
                    TextReader(resource).get()
                val textSplitter = TokenTextSplitter.builder().withChunkSize(200).build()
                val chunks =
                    textSplitter.apply(documents)
                vectorStore.accept(chunks)

                val loadedDocument = LoadedDocument(
                    documentType = "txt",
                    contentHash = resourceToHash.second,
                    filename = resource.filename ?: error("File name does not exist"),
                    chunkCount = chunks.size
                )
                loadedDocumentRepository.save(loadedDocument)
            }
    }

    private fun calcContentHash(resource: Resource): String = DigestUtils.md5DigestAsHex(resource.inputStream)

}