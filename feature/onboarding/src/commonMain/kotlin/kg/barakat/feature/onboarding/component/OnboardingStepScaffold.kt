package kg.barakat.feature.onboarding.component

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import kg.barakat.core.designsystem.Barakat
import kg.barakat.core.designsystem.BarakatColors
import kg.barakat.core.designsystem.component.BarakatButton
import kg.barakat.core.designsystem.component.BarakatButtonStyle
import kg.barakat.core.designsystem.component.StepDots
import kg.barakat.core.designsystem.component.TopBar
import kg.barakat.feature.onboarding.resources.Res
import kg.barakat.feature.onboarding.resources.step_of
import org.jetbrains.compose.resources.stringResource

internal const val ONBOARDING_STEPS = 6

@Composable
internal fun OnboardingStepScaffold(
    step: Int,
    title: String,
    actionText: String,
    onAction: () -> Unit,
    modifier: Modifier = Modifier,
    actionEnabled: Boolean = true,
    error: String? = null,
    subtitle: String? = null,
    skipText: String? = null,
    onSkip: () -> Unit = {},
    onBack: (() -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit,
) {
    Column(
        modifier
            .fillMaxSize()
            .background(BarakatColors.Surface)
            .imePadding(),
    ) {
        TopBar(
            title = title,
            subtitle = listOfNotNull(
                stringResource(Res.string.step_of, step, ONBOARDING_STEPS),
                subtitle,
            ).joinToString(" · "),
            onBack = onBack,
        )
        Column(
            verticalArrangement = Arrangement.spacedBy(Barakat.spacing.s3),
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = Barakat.spacing.s4, vertical = Barakat.spacing.s2),
        ) {
            StepDots(count = ONBOARDING_STEPS, current = step)
            content()
        }
        Column(
            Modifier
                .navigationBarsPadding()
                .padding(Barakat.spacing.s4),
        ) {
            error?.let {
                Text(
                    text = it,
                    style = Barakat.type.label,
                    color = BarakatColors.Danger500,
                    modifier = Modifier.padding(bottom = Barakat.spacing.s3),
                )
            }
            BarakatButton(
                text = actionText,
                onClick = onAction,
                enabled = actionEnabled,
                modifier = Modifier.fillMaxWidth(),
            )
            skipText?.let {
                BarakatButton(
                    text = it,
                    style = BarakatButtonStyle.Ghost,
                    onClick = onSkip,
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        }
    }
}

@Composable
internal fun HintText(text: String, modifier: Modifier = Modifier) {
    Text(
        text = text,
        style = Barakat.type.body,
        color = BarakatColors.InkMuted,
        modifier = modifier,
    )
}
