package kg.barakat.feature.onboarding.business

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.tooling.preview.Preview
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import kg.barakat.core.designsystem.BarakatTheme
import kg.barakat.core.designsystem.component.ChoiceCard
import kg.barakat.core.designsystem.component.ChoiceIcon
import kg.barakat.core.model.BusinessType
import kg.barakat.core.navigation.OnboardingRoute
import kg.barakat.feature.onboarding.component.HintText
import kg.barakat.feature.onboarding.component.OnboardingStepScaffold
import kg.barakat.feature.onboarding.resources.Res
import kg.barakat.feature.onboarding.resources.business_save_error
import kg.barakat.feature.onboarding.resources.business_type_hint
import kg.barakat.feature.onboarding.resources.business_type_title
import kg.barakat.feature.onboarding.resources.onboarding_next
import kotlinx.collections.immutable.toImmutableList
import org.jetbrains.compose.resources.stringResource
import org.jetbrains.compose.resources.vectorResource
import org.koin.compose.viewmodel.koinViewModel
import org.koin.core.parameter.parametersOf

private val BusinessTypes = BusinessType.entries.toImmutableList()

@Composable
internal fun BusinessTypeRoute(
    route: OnboardingRoute.BusinessType,
    viewModel: BusinessTypeViewModel = koinViewModel { parametersOf(route) },
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    BusinessTypeScreen(state = state, onAction = viewModel::onAction)
}

@Composable
internal fun BusinessTypeScreen(
    state: BusinessTypeUiState,
    onAction: (BusinessTypeAction) -> Unit,
) {
    OnboardingStepScaffold(
        step = 2,
        title = stringResource(Res.string.business_type_title),
        actionText = stringResource(Res.string.onboarding_next),
        actionEnabled = !state.isSaving,
        error = if (state.hasError) stringResource(Res.string.business_save_error) else null,
        onAction = { onAction(BusinessTypeAction.Continue) },
        onBack = { onAction(BusinessTypeAction.Back) },
    ) {
        HintText(stringResource(Res.string.business_type_hint))
        BusinessTypes.forEach { type ->
            val labels = type.labels
            ChoiceCard(
                title = stringResource(labels.title),
                subtitle = stringResource(labels.hint),
                leading = { ChoiceIcon(vectorResource(labels.icon)) },
                selected = type == state.selected,
                onClick = { onAction(BusinessTypeAction.Select(type)) },
            )
        }
    }
}

@Preview
@Composable
private fun BusinessTypeScreenPreview() = BarakatTheme {
    BusinessTypeScreen(state = BusinessTypeUiState(), onAction = {})
}
