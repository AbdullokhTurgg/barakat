package kg.barakat.feature.onboarding.language

import kg.barakat.core.model.AppLanguage
import kg.barakat.feature.onboarding.resources.Res
import kg.barakat.feature.onboarding.resources.language_ru_badge
import kg.barakat.feature.onboarding.resources.language_ru_subtitle
import kg.barakat.feature.onboarding.resources.language_ru_title
import kg.barakat.feature.onboarding.resources.language_uz_cyrl_badge
import kg.barakat.feature.onboarding.resources.language_uz_cyrl_subtitle
import kg.barakat.feature.onboarding.resources.language_uz_cyrl_title
import kg.barakat.feature.onboarding.resources.language_uz_latn_badge
import kg.barakat.feature.onboarding.resources.language_uz_latn_subtitle
import kg.barakat.feature.onboarding.resources.language_uz_latn_title
import org.jetbrains.compose.resources.StringResource

internal class LanguageLabels(
    val badge: StringResource,
    val title: StringResource,
    val subtitle: StringResource,
)

internal val AppLanguage.labels: LanguageLabels
    get() = when (this) {
        AppLanguage.UzCyrl -> LanguageLabels(
            badge = Res.string.language_uz_cyrl_badge,
            title = Res.string.language_uz_cyrl_title,
            subtitle = Res.string.language_uz_cyrl_subtitle,
        )
        AppLanguage.UzLatn -> LanguageLabels(
            badge = Res.string.language_uz_latn_badge,
            title = Res.string.language_uz_latn_title,
            subtitle = Res.string.language_uz_latn_subtitle,
        )
        AppLanguage.Ru -> LanguageLabels(
            badge = Res.string.language_ru_badge,
            title = Res.string.language_ru_title,
            subtitle = Res.string.language_ru_subtitle,
        )
    }
