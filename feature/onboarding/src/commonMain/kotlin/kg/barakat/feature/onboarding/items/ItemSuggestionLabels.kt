package kg.barakat.feature.onboarding.items

import kg.barakat.feature.onboarding.resources.Res
import kg.barakat.feature.onboarding.resources.suggest_air_filter
import kg.barakat.feature.onboarding.resources.suggest_bags
import kg.barakat.feature.onboarding.resources.suggest_flour
import kg.barakat.feature.onboarding.resources.suggest_motor_oil
import kg.barakat.feature.onboarding.resources.suggest_oil
import kg.barakat.feature.onboarding.resources.suggest_oil_filter
import kg.barakat.feature.onboarding.resources.suggest_salt
import kg.barakat.feature.onboarding.resources.suggest_sesame
import kg.barakat.feature.onboarding.resources.suggest_sugar
import kg.barakat.feature.onboarding.resources.suggest_yeast
import org.jetbrains.compose.resources.StringResource

internal val ItemSuggestion.title: StringResource
    get() = when (this) {
        ItemSuggestion.Flour -> Res.string.suggest_flour
        ItemSuggestion.Yeast -> Res.string.suggest_yeast
        ItemSuggestion.Salt -> Res.string.suggest_salt
        ItemSuggestion.Oil -> Res.string.suggest_oil
        ItemSuggestion.Sugar -> Res.string.suggest_sugar
        ItemSuggestion.Sesame -> Res.string.suggest_sesame
        ItemSuggestion.Bags -> Res.string.suggest_bags
        ItemSuggestion.MotorOil -> Res.string.suggest_motor_oil
        ItemSuggestion.OilFilter -> Res.string.suggest_oil_filter
        ItemSuggestion.AirFilter -> Res.string.suggest_air_filter
    }
