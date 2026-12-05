package kg.barakat.core.data.stock

import kg.barakat.core.model.StockRow

interface StockRepository {
    suspend fun stock(): Result<List<StockRow>>
}
