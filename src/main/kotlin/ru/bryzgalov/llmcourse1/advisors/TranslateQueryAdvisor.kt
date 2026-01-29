package ru.bryzgalov.llmcourse1.advisors

import org.springframework.ai.chat.client.ChatClient
import org.springframework.ai.chat.client.ChatClientRequest
import org.springframework.ai.chat.client.ChatClientResponse
import org.springframework.ai.chat.client.advisor.SimpleLoggerAdvisor
import org.springframework.ai.chat.client.advisor.api.AdvisorChain
import org.springframework.ai.chat.client.advisor.api.BaseAdvisor
import org.springframework.ai.chat.model.ChatModel
import org.springframework.ai.chat.prompt.PromptTemplate
import org.springframework.ai.ollama.api.OllamaChatOptions

class TranslateQueryAdvisor(
    private val order: Int,
    private val chatModel: ChatModel
) : BaseAdvisor {

    private val chatClient = ChatClient.builder(chatModel)
        .defaultOptions(
            OllamaChatOptions
                .builder()
//                .temperature(0.1)
//                .topP(0.4)
                .repeatPenalty(0.9)
                .build()
        )
        .defaultAdvisors(
            SimpleLoggerAdvisor()
        )
        .build()

    override fun getOrder(): Int =
        order

    override fun before(chatClientRequest: ChatClientRequest, advisorChain: AdvisorChain): ChatClientRequest {
        val userQuestion = chatClientRequest.prompt.userMessage.text
        val translatedUserQuestion =
            chatClient.prompt()
                .user(template.render(mapOf("question" to userQuestion)))
                .call()
                .content()

        if (translatedUserQuestion.isNullOrEmpty()) {
           return chatClientRequest
        }


        val ration = translatedUserQuestion.length.toDouble() / userQuestion.length

        return chatClientRequest.mutate()
            .context(
                mapOf(
                    TRANSLATED_QUERY_PARAM_NAME to translatedUserQuestion,
                    USER_ORIGINAL_QUERY_PARAM_NAME to userQuestion,
                    RATIO_PARAM_NAME to ration
                )
            )
            .build()
    }

    override fun after(chatClientResponse: ChatClientResponse, advisorChain: AdvisorChain): ChatClientResponse =
        chatClientResponse

    companion object {
        const val TRANSLATED_QUERY_PARAM_NAME = "TRANSLATED_QUERY"
        const val USER_ORIGINAL_QUERY_PARAM_NAME = "USER_ORIGINAL_QUERY"
        const val RATIO_PARAM_NAME = "RATIO"
        const val NOT_CORRECT_REQUEST_RESULT = "NOT_CORRECT_REQUEST"

        val template: PromptTemplate = PromptTemplate.builder()
            .template(
                """
                Instruction: Переведи вопрос с русского на английский.
                
                ПРАВИЛА:
                1. Перевод должен быть в IT сленге
                2. Если вопрос не связан с темой правил деплоя, багов, отвечай словом NOT_CORRECT_REQUEST

                ПРИМЕРЫ:
                "разрешенное время деплоя" → "deploy allow time"
                "баг" → "bug"
                "сколько будет 2+2" -> $NOT_CORRECT_REQUEST_RESULT

                Вопрос: {question}
                
                """.trimIndent()
            ).build()
    }
}