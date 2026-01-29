package ru.bryzgalov.llmcourse1.service

import org.springframework.stereotype.Service
import ru.bryzgalov.llmcourse1.factory.TransactionTemplateFactory

@Service
class TransactionService(
    private val transactionTemplateFactory: TransactionTemplateFactory
) {

    fun <T> doInTransaction(operation: () -> (T)) {
        val template = transactionTemplateFactory.createTemplate()

        template.execute { operation.invoke() }
    }
}