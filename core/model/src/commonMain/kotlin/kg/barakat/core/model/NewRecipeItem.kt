package kg.barakat.core.model

data class NewRecipeItem(
    val name: String,
    val kind: ItemKind,
    val retailPrice: Money?,
    val lines: List<RecipeLine>,
)

data class RecipeLine(val componentId: String, val qty: Qty)
