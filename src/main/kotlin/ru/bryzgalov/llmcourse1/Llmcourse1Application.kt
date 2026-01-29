package ru.bryzgalov.llmcourse1

import org.springframework.boot.autoconfigure.SpringBootApplication
import org.springframework.boot.context.properties.EnableConfigurationProperties
import org.springframework.boot.runApplication
import ru.bryzgalov.llmcourse1.config.props.ChatMemoryProp

@EnableConfigurationProperties(
    ChatMemoryProp::class
)
@SpringBootApplication
class Llmcourse1Application

fun main(args: Array<String>) {
    runApplication<Llmcourse1Application>(*args)
}
