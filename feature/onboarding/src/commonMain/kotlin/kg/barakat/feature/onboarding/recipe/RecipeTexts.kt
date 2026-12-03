package kg.barakat.feature.onboarding.recipe

import kg.barakat.feature.onboarding.resources.Res
import kg.barakat.feature.onboarding.resources.recipe_empty
import kg.barakat.feature.onboarding.resources.recipe_hint
import kg.barakat.feature.onboarding.resources.recipe_product_name
import kg.barakat.feature.onboarding.resources.recipe_product_placeholder
import kg.barakat.feature.onboarding.resources.recipe_retail_price
import kg.barakat.feature.onboarding.resources.recipe_save
import kg.barakat.feature.onboarding.resources.recipe_title
import kg.barakat.feature.onboarding.resources.service_empty
import kg.barakat.feature.onboarding.resources.service_hint
import kg.barakat.feature.onboarding.resources.service_name
import kg.barakat.feature.onboarding.resources.service_name_placeholder
import kg.barakat.feature.onboarding.resources.service_price
import kg.barakat.feature.onboarding.resources.service_save
import kg.barakat.feature.onboarding.resources.service_title
import org.jetbrains.compose.resources.StringResource

internal class RecipeTexts(
    val title: StringResource,
    val name: StringResource,
    val namePlaceholder: StringResource,
    val price: StringResource,
    val hint: StringResource,
    val empty: StringResource,
    val save: StringResource,
)

internal val RecipeMode.texts: RecipeTexts
    get() = when (this) {
        RecipeMode.Product -> RecipeTexts(
            title = Res.string.recipe_title,
            name = Res.string.recipe_product_name,
            namePlaceholder = Res.string.recipe_product_placeholder,
            price = Res.string.recipe_retail_price,
            hint = Res.string.recipe_hint,
            empty = Res.string.recipe_empty,
            save = Res.string.recipe_save,
        )
        RecipeMode.Service -> RecipeTexts(
            title = Res.string.service_title,
            name = Res.string.service_name,
            namePlaceholder = Res.string.service_name_placeholder,
            price = Res.string.service_price,
            hint = Res.string.service_hint,
            empty = Res.string.service_empty,
            save = Res.string.service_save,
        )
    }
