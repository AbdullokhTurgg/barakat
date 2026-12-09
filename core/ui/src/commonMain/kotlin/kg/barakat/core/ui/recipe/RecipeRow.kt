package kg.barakat.core.ui.recipe

import androidx.compose.runtime.Immutable
import kg.barakat.core.model.Qty
import kg.barakat.core.model.RecipeLine
import kg.barakat.core.model.StockComponent

@Immutable
data class RecipeRow(val component: StockComponent, val qty: Qty = Qty.Zero)

fun List<RecipeRow>.toRecipeLines(): List<RecipeLine> =
    filter { it.qty.isPositive }.map { RecipeLine(it.component.id, it.qty) }
