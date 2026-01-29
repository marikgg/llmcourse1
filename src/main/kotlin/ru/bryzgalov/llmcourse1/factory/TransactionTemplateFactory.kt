package ru.bryzgalov.llmcourse1.factory

import org.springframework.stereotype.Component
import org.springframework.transaction.PlatformTransactionManager
import org.springframework.transaction.TransactionDefinition
import org.springframework.transaction.support.TransactionTemplate

@Component
class TransactionTemplateFactory(
    private val transactionManager: PlatformTransactionManager
) {
    fun createTemplate(
        propagation: Int = TransactionDefinition.PROPAGATION_REQUIRED,
        isolation: Int = TransactionDefinition.ISOLATION_DEFAULT,
        timeout: Int = TransactionDefinition.TIMEOUT_DEFAULT,
        readOnly: Boolean = false
    ): TransactionTemplate {
        return TransactionTemplate(transactionManager).apply {
            propagationBehavior = propagation
            isolationLevel = isolation
            this.timeout = timeout
            isReadOnly = readOnly
        }
    }
}