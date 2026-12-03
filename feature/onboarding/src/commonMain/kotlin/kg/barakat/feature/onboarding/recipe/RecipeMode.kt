package kg.barakat.feature.onboarding.recipe

import kg.barakat.core.model.ItemKind

internal enum class RecipeMode(
    val itemKind: ItemKind,
    val componentKinds: Set<ItemKind>,
    val requiresLines: Boolean,
    val requiresPrice: Boolean,
) {
    Product(
        itemKind = ItemKind.Product,
        componentKinds = setOf(ItemKind.Raw),
        requiresLines = true,
        requiresPrice = false,
    ),
    Service(
        itemKind = ItemKind.Service,
        componentKinds = setOf(ItemKind.Goods, ItemKind.Raw),
        requiresLines = false,
        requiresPrice = true,
    ),
}
