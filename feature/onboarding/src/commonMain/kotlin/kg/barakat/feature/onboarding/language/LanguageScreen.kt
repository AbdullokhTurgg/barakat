package kg.barakat.feature.onboarding.language

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import kg.barakat.core.designsystem.Barakat
import kg.barakat.core.designsystem.BarakatColors
import kg.barakat.core.designsystem.BarakatTheme
import kg.barakat.core.designsystem.component.BarakatButton
import kg.barakat.core.designsystem.component.BrandMark
import kg.barakat.core.designsystem.component.ChoiceBadge
import kg.barakat.core.designsystem.component.ChoiceCard
import kg.barakat.core.model.AppLanguage
import kg.barakat.feature.onboarding.resources.Res
import kg.barakat.feature.onboarding.resources.app_name
import kg.barakat.feature.onboarding.resources.language_title
import kg.barakat.feature.onboarding.resources.onboarding_continue
import kg.barakat.feature.onboarding.resources.onboarding_slogan
import kotlinx.collections.immutable.toImmutableList
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel

private val Languages = AppLanguage.entries.toImmutableList()
private val BrandNameStyle = TextStyle(fontSize = 36.sp, lineHeight = 42.sp)

@Composable
internal fun LanguageRoute(viewModel: LanguageViewModel = koinViewModel()) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    LanguageScreen(state = state, onAction = viewModel::onAction)
}

@Composable
internal fun LanguageScreen(state: LanguageUiState, onAction: (LanguageAction) -> Unit) {
    Column(
        Modifier
            .fillMaxSize()
            .background(BarakatColors.Surface)
            .systemBarsPadding(),
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 24.dp, vertical = Barakat.spacing.s6),
        ) {
            BrandMark(size = 96.dp)
            Spacer(Modifier.height(Barakat.spacing.s5))
            Text(
                text = stringResource(Res.string.app_name),
                style = Barakat.type.title.merge(BrandNameStyle),
                color = BarakatColors.Ink,
            )
            Text(
                text = stringResource(Res.string.onboarding_slogan),
                style = Barakat.type.body,
                color = BarakatColors.InkMuted,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(top = Barakat.spacing.s3),
            )
            Spacer(Modifier.height(Barakat.spacing.s6))
            LanguageList(
                selected = state.selected,
                onSelect = { onAction(LanguageAction.Select(it)) },
            )
        }
        BarakatButton(
            text = stringResource(Res.string.onboarding_continue),
            onClick = { onAction(LanguageAction.Continue) },
            modifier = Modifier
                .fillMaxWidth()
                .padding(Barakat.spacing.s4),
        )
    }
}

@Composable
private fun LanguageList(selected: AppLanguage, onSelect: (AppLanguage) -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(Barakat.spacing.s3)) {
        Text(
            text = stringResource(Res.string.language_title),
            style = Barakat.type.label,
            color = BarakatColors.InkMuted,
            modifier = Modifier.padding(horizontal = Barakat.spacing.s1),
        )
        Languages.forEach { language ->
            val labels = language.labels
            ChoiceCard(
                title = stringResource(labels.title),
                subtitle = stringResource(labels.subtitle),
                leading = { ChoiceBadge(stringResource(labels.badge)) },
                selected = language == selected,
                onClick = { onSelect(language) },
            )
        }
    }
}

@Preview
@Composable
private fun LanguageScreenPreview() = BarakatTheme {
    LanguageScreen(state = LanguageUiState(), onAction = {})
}
