package com.example.paypulse.ui.transactions

import com.example.paypulse.domain.transaction.TransactionPage
import com.example.paypulse.domain.transaction.TransactionQuery
import com.example.paypulse.domain.transaction.TransactionRepository
import com.example.paypulse.domain.transaction.TransactionResult

class StubTransactionRepository : TransactionRepository {

    val queries = mutableListOf<TransactionQuery>()
    var result: TransactionResult = TransactionResult.Success(TransactionPage(emptyList(), page = 0, pageSize = 20, total = 0))

    override suspend fun search(query: TransactionQuery): TransactionResult {
        queries += query
        return result
    }
}
