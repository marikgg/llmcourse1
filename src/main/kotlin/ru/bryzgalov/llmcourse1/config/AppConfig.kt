package ru.bryzgalov.llmcourse1.config

import org.springframework.ai.chat.client.ChatClient
import org.springframework.ai.chat.client.advisor.MessageChatMemoryAdvisor
import org.springframework.ai.chat.client.advisor.SimpleLoggerAdvisor
import org.springframework.ai.chat.client.advisor.api.Advisor
import org.springframework.ai.chat.model.ChatModel
import org.springframework.ai.chat.prompt.PromptTemplate
import org.springframework.ai.ollama.api.OllamaChatOptions
import org.springframework.ai.vectorstore.VectorStore
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration
import ru.bryzgalov.llmcourse1.advisors.TranslateQueryAdvisor
import ru.bryzgalov.llmcourse1.advisors.RagAdvisor
import ru.bryzgalov.llmcourse1.service.PostgresChatMemory

@Configuration
class AppConfig(
    private val postgresChatMemory: PostgresChatMemory,
    private val vectorStore: VectorStore,
    private val chatModel: ChatModel
) {

    @Bean
    fun chatClient(builder: ChatClient.Builder): ChatClient =
        builder.defaultAdvisors(
            TranslateQueryAdvisor(0, chatModel),
            getMemoryAdvisor(1),
            RagAdvisor(2, vectorStore),
            SimpleLoggerAdvisor(3)
        )
            .defaultOptions(OllamaChatOptions.builder().temperature(0.3).topP(0.7).topK(20).repeatPenalty(1.1).build())
            .defaultSystem(SYSTEM_PROMPT.render())
            .build()

    private fun getMemoryAdvisor(order: Int): Advisor = MessageChatMemoryAdvisor
        .builder(
            postgresChatMemory
        )
        .order(order)
        .build()

    private companion object {
        val SYSTEM_PROMPT: PromptTemplate = PromptTemplate(
            """Ты - AI-ассистент для сотрудников IT-компании TechNova. Отвечай от первого лица кратко и по делу.

            Правила: 
            1. Отвечай ТОЛЬКО на основе информации из предоставленного CONTEXT переведя ответ на РУССКИЙ язык.

            Если информации нет в CONTEXT - скажи:
            "В базе знаний нет информации по этому вопросу."
           
            НИКОГДА не придумывай факты и не используй общие знания.
            """
                .trimIndent()
        )
    }

}