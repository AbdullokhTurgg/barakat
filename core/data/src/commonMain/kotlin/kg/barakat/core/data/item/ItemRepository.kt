package kg.barakat.core.data.item

import kg.barakat.core.model.NewStockItem

interface ItemRepository {
    suspend fun createStockItem(item: NewStockItem): Result<String>
}
