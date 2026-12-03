package kg.barakat.feature.onboarding.invite

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import kg.barakat.core.designsystem.Barakat
import kg.barakat.core.designsystem.BarakatTheme
import kg.barakat.core.designsystem.component.BarakatButton
import kg.barakat.core.designsystem.component.BarakatButtonStyle
import kg.barakat.core.designsystem.component.SegmentedControl
import kg.barakat.core.designsystem.component.TextFieldCard
import kg.barakat.core.model.PayPeriod
import kg.barakat.core.model.WorkerInvite
import kg.barakat.feature.onboarding.component.HintText
import kg.barakat.feature.onboarding.component.OnboardingStepScaffold
import kg.barakat.feature.onboarding.resources.Res
import kg.barakat.feature.onboarding.resources.business_save_error
import kg.barakat.feature.onboarding.resources.invite_create
import kg.barakat.feature.onboarding.resources.invite_done
import kg.barakat.feature.onboarding.resources.invite_hint
import kg.barakat.feature.onboarding.resources.invite_job
import kg.barakat.feature.onboarding.resources.invite_job_placeholder
import kg.barakat.feature.onboarding.resources.invite_name
import kg.barakat.feature.onboarding.resources.invite_name_placeholder
import kg.barakat.feature.onboarding.resources.invite_salary
import kg.barakat.feature.onboarding.resources.invite_salary_amount
import kg.barakat.feature.onboarding.resources.invite_share_text
import kg.barakat.feature.onboarding.resources.invite_telegram
import kg.barakat.feature.onboarding.resources.invite_title
import kg.barakat.feature.onboarding.resources.invite_whatsapp
import kg.barakat.feature.onboarding.resources.onboarding_skip
import kg.barakat.feature.onboarding.resources.salary_daily
import kg.barakat.feature.onboarding.resources.salary_monthly
import kg.barakat.feature.onboarding.resources.salary_none
import kg.barakat.feature.onboarding.resources.step_optional
import kotlinx.collections.immutable.persistentListOf
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel

private val Periods = listOf(null, PayPeriod.Daily, PayPeriod.Monthly)

@Composable
internal fun InviteRoute(viewModel: InviteViewModel = koinViewModel()) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    InviteScreen(state = state, onAction = viewModel::onAction)
}

@Composable
internal fun InviteScreen(state: InviteUiState, onAction: (InviteAction) -> Unit) {
    val invite = state.invite
    OnboardingStepScaffold(
        step = 6,
        subtitle = stringResource(Res.string.step_optional),
        title = stringResource(Res.string.invite_title),
        actionText = stringResource(
            if (invite == null) Res.string.invite_create else Res.string.invite_done,
        ),
        actionEnabled = !state.isSaving && (invite != null || state.toNewWorker() != null),
        error = if (state.hasError) stringResource(Res.string.business_save_error) else null,
        onAction = { onAction(if (invite == null) InviteAction.CreateCode else InviteAction.Done) },
        skipText = stringResource(Res.string.onboarding_skip).takeIf { invite == null },
        onSkip = { onAction(InviteAction.Done) },
        onBack = { onAction(InviteAction.Back) },
    ) {
        when (invite) {
            null -> WorkerForm(state, onAction)
            else -> InviteCode(invite)
        }
    }
}

@Composable
private fun WorkerForm(state: InviteUiState, onAction: (InviteAction) -> Unit) {
    TextFieldCard(
        label = stringResource(Res.string.invite_name),
        value = state.name,
        placeholder = stringResource(Res.string.invite_name_placeholder),
        onValueChange = { onAction(InviteAction.NameChanged(it)) },
    )
    TextFieldCard(
        label = stringResource(Res.string.invite_job),
        value = state.jobTitle,
        placeholder = stringResource(Res.string.invite_job_placeholder),
        onValueChange = { onAction(InviteAction.JobChanged(it)) },
    )
    HintText(stringResource(Res.string.invite_salary))
    SegmentedControl(
        options = persistentListOf(
            stringResource(Res.string.salary_none),
            stringResource(Res.string.salary_daily),
            stringResource(Res.string.salary_monthly),
        ),
        selectedIndex = Periods.indexOf(state.period),
        onSelect = { onAction(InviteAction.PeriodChanged(Periods[it])) },
    )
    if (state.period != null) {
        TextFieldCard(
            label = stringResource(Res.string.invite_salary_amount),
            value = state.salary,
            keyboardType = KeyboardType.Decimal,
            onValueChange = { onAction(InviteAction.SalaryChanged(it)) },
        )
    }
}

@Composable
private fun InviteCode(invite: WorkerInvite) {
    val sharer = rememberTextSharer()
    val text = stringResource(Res.string.invite_share_text, invite.code)
    HintText(stringResource(Res.string.invite_hint))
    InviteCodeCard(code = invite.code)
    Row(horizontalArrangement = Arrangement.spacedBy(Barakat.spacing.s3)) {
        BarakatButton(
            text = stringResource(Res.string.invite_telegram),
            style = BarakatButtonStyle.Secondary,
            onClick = { sharer.share(text, ShareTarget.Telegram) },
            modifier = Modifier.weight(1f),
        )
        BarakatButton(
            text = stringResource(Res.string.invite_whatsapp),
            style = BarakatButtonStyle.Secondary,
            onClick = { sharer.share(text, ShareTarget.WhatsApp) },
            modifier = Modifier.weight(1f),
        )
    }
}

@Preview
@Composable
private fun InviteScreenPreview() = BarakatTheme {
    InviteScreen(
        state = InviteUiState(invite = WorkerInvite(memberId = "", code = "482915")),
        onAction = {},
    )
}
