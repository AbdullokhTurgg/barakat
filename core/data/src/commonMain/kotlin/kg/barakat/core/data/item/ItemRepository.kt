package kg.barakat.core.data.item

import kg.barakat.core.model.ItemKind
import kg.barakat.core.model.NewRecipeItem
import kg.barakat.core.model.NewStockItem
import kg.barakat.core.model.StockComponent

interface ItemRepository {
    suspend fun createStockItem(item: NewStockItem): Result<String>

    suspend fun components(kinds: Set<ItemKind>): Result<List<StockComponent>>

    suspend fun createRecipeItem(item: NewRecipeItem): Result<String>
}
