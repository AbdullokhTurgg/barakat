package kg.barakat.core.data.operation

import kg.barakat.core.model.NewProduction
import kg.barakat.core.model.NewReceipt
import kg.barakat.core.model.NewSale
import kg.barakat.core.model.ProductionItem
import kg.barakat.core.model.SaleItem
import kg.barakat.core.model.SaleSummary

interface OperationRepository {
    suspend fun saleItems(): Result<List<SaleItem>>

    suspend fun createSale(sale: NewSale): Result<String>

    suspend fun saleSummary(operationId: String): Result<SaleSummary>

    suspend fun createReceipt(receipt: NewReceipt): Result<String>

    suspend fun productionItems(): Result<List<ProductionItem>>

    suspend fun createProduction(production: NewProduction): Result<String>
}
