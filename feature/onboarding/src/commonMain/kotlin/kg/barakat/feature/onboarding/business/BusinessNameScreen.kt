package kg.barakat.feature.onboarding.business

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.tooling.preview.Preview
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import kg.barakat.core.designsystem.BarakatTheme
import kg.barakat.core.designsystem.component.FieldCard
import kg.barakat.core.designsystem.component.TextFieldCard
import kg.barakat.feature.onboarding.component.HintText
import kg.barakat.feature.onboarding.component.OnboardingStepScaffold
import kg.barakat.feature.onboarding.resources.Res
import kg.barakat.feature.onboarding.resources.business_city_default
import kg.barakat.feature.onboarding.resources.business_city_label
import kg.barakat.feature.onboarding.resources.business_currency_label
import kg.barakat.feature.onboarding.resources.business_currency_value
import kg.barakat.feature.onboarding.resources.business_name_hint
import kg.barakat.feature.onboarding.resources.business_name_label
import kg.barakat.feature.onboarding.resources.business_name_placeholder
import kg.barakat.feature.onboarding.resources.business_name_title
import kg.barakat.feature.onboarding.resources.onboarding_next
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel

@Composable
internal fun BusinessNameRoute(viewModel: BusinessNameViewModel = koinViewModel()) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    BusinessNameScreen(state = state, onAction = viewModel::onAction)
}

@Composable
internal fun BusinessNameScreen(
    state: BusinessNameUiState,
    onAction: (BusinessNameAction) -> Unit,
) {
    val defaultCity = stringResource(Res.string.business_city_default)
    val onContinue = { onAction(BusinessNameAction.Continue(defaultCity)) }
    OnboardingStepScaffold(
        step = 1,
        title = stringResource(Res.string.business_name_title),
        actionText = stringResource(Res.string.onboarding_next),
        actionEnabled = state.canContinue,
        onAction = onContinue,
    ) {
        TextFieldCard(
            label = stringResource(Res.string.business_name_label),
            value = state.name,
            placeholder = stringResource(Res.string.business_name_placeholder),
            onValueChange = { onAction(BusinessNameAction.NameChanged(it)) },
        )
        TextFieldCard(
            label = stringResource(Res.string.business_city_label),
            value = state.city,
            placeholder = defaultCity,
            imeAction = ImeAction.Done,
            onImeAction = onContinue,
            onValueChange = { onAction(BusinessNameAction.CityChanged(it)) },
        )
        FieldCard(
            label = stringResource(Res.string.business_currency_label),
            value = stringResource(Res.string.business_currency_value),
        )
        HintText(stringResource(Res.string.business_name_hint))
    }
}

@Preview
@Composable
private fun BusinessNameScreenPreview() = BarakatTheme {
    BusinessNameScreen(
        state = BusinessNameUiState(name = "Пекарня «Нон»"),
        onAction = {},
    )
}
