package ru.bryzgalov.llmcourse1.advisors

import org.springframework.ai.chat.client.ChatClientRequest
import org.springframework.ai.chat.client.ChatClientResponse
import org.springframework.ai.chat.client.advisor.api.AdvisorChain
import org.springframework.ai.chat.client.advisor.api.BaseAdvisor
import org.springframework.ai.chat.prompt.PromptTemplate
import org.springframework.ai.vectorstore.SearchRequest
import org.springframework.ai.vectorstore.VectorStore
import ru.bryzgalov.llmcourse1.advisors.TranslateQueryAdvisor.Companion.NOT_CORRECT_REQUEST_RESULT
import ru.bryzgalov.llmcourse1.advisors.TranslateQueryAdvisor.Companion.TRANSLATED_QUERY_PARAM_NAME

class RagAdvisor(
    private val order: Int,
    private val vectorStore: VectorStore
) : BaseAdvisor {
    override fun getOrder(): Int = order

    override fun before(chatClientRequest: ChatClientRequest, advisorChain: AdvisorChain): ChatClientRequest {
        with(chatClientRequest) {
            val question = this.context.getOrDefault(TRANSLATED_QUERY_PARAM_NAME, this.prompt.userMessage.text).toString()

            if (question.contains(NOT_CORRECT_REQUEST_RESULT)) {
                return this.buildChatClientRequestWithoutContext() // TODO по сути должна кидаться ошибка без дальнейшего похода в LLM
            }

            val documents = vectorStore.similaritySearch(
                SearchRequest.builder()
                    .query(question)
                    .topK(2)
                    .similarityThreshold(0.6)
                    .build()
            )
            val contextFromRag = documents
                .mapNotNull { it.text }
                .joinToString(
                    separator = System.lineSeparator()
                )
            val finalUserPrompt = template.render(
                mapOf(
                    "context" to contextFromRag,
                    "question" to question
                )
            )

            return this.mutate()
                .prompt(
                    this.prompt().augmentUserMessage(finalUserPrompt)
                )
                .build()
        }
    }

    override fun after(chatClientResponse: ChatClientResponse, advisorChain: AdvisorChain) =
        chatClientResponse

    private fun ChatClientRequest.buildChatClientRequestWithoutContext() = this.mutate()
        .context(RAG_CONTEXT_QUERY_PARAM_NAME, "отсутствует")
        .build()



    companion object {
        const val RAG_CONTEXT_QUERY_PARAM_NAME = "CONTEXT"

        val template: PromptTemplate = PromptTemplate.builder().template(
            """
            $RAG_CONTEXT_QUERY_PARAM_NAME: {context}
            Question: {question}
            """.trimIndent()
        )
            .build()
    }
}