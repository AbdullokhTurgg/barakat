package kg.barakat.feature.onboarding.ready

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import kg.barakat.core.designsystem.Barakat
import kg.barakat.core.designsystem.BarakatColors
import kg.barakat.core.designsystem.BarakatTheme
import kg.barakat.core.designsystem.component.BarakatButton
import kg.barakat.core.designsystem.component.BarakatButtonStyle
import kg.barakat.core.designsystem.component.BrandMark
import kg.barakat.core.designsystem.component.CardList
import kg.barakat.core.designsystem.component.IconBadge
import kg.barakat.core.designsystem.component.RowTone
import kg.barakat.core.designsystem.resources.ic_check
import kg.barakat.core.designsystem.resources.ic_plus
import kg.barakat.core.model.BusinessSummary
import kg.barakat.feature.onboarding.resources.Res
import kg.barakat.feature.onboarding.resources.ready_expenses
import kg.barakat.feature.onboarding.resources.ready_first_sale
import kg.barakat.feature.onboarding.resources.ready_hint
import kg.barakat.feature.onboarding.resources.ready_home
import kg.barakat.feature.onboarding.resources.ready_recipes
import kg.barakat.feature.onboarding.resources.ready_stock
import kg.barakat.feature.onboarding.resources.ready_title
import kg.barakat.feature.onboarding.resources.ready_workers
import kotlinx.collections.immutable.toImmutableList
import org.jetbrains.compose.resources.pluralStringResource
import org.jetbrains.compose.resources.stringResource
import org.jetbrains.compose.resources.vectorResource
import org.koin.compose.viewmodel.koinViewModel
import kg.barakat.core.designsystem.resources.Res as DesignRes

@Composable
internal fun ReadyRoute(viewModel: ReadyViewModel = koinViewModel()) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    ReadyScreen(state = state, onAction = viewModel::onAction)
}

@Composable
internal fun ReadyScreen(state: ReadyUiState, onAction: (ReadyAction) -> Unit) {
    Column(
        Modifier
            .fillMaxSize()
            .background(BarakatColors.Surface)
            .systemBarsPadding()
            .padding(horizontal = Barakat.spacing.s4),
    ) {
        Column(
            verticalArrangement = Arrangement.spacedBy(Barakat.spacing.s3),
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(top = Barakat.spacing.s6),
        ) {
            BrandMark(size = 72.dp)
            Text(
                text = stringResource(Res.string.ready_title, state.businessName),
                style = Barakat.type.title,
                color = BarakatColors.Ink,
            )
            Text(
                text = stringResource(Res.string.ready_hint),
                style = Barakat.type.body,
                color = BarakatColors.InkMuted,
            )
            state.summary?.let { SummaryList(it) }
        }
        Column(
            verticalArrangement = Arrangement.spacedBy(Barakat.spacing.s2),
            modifier = Modifier.padding(vertical = Barakat.spacing.s4),
        ) {
            BarakatButton(
                text = stringResource(Res.string.ready_first_sale),
                icon = vectorResource(DesignRes.drawable.ic_plus),
                onClick = { onAction(ReadyAction.FirstSale) },
                modifier = Modifier.fillMaxWidth(),
            )
            BarakatButton(
                text = stringResource(Res.string.ready_home),
                style = BarakatButtonStyle.Ghost,
                onClick = { onAction(ReadyAction.Home) },
                modifier = Modifier.fillMaxWidth(),
            )
        }
    }
}

@Composable
private fun SummaryList(summary: BusinessSummary) {
    val lines = buildList {
        if (summary.stockItems > 0) {
            val count = summary.stockItems
            add(pluralStringResource(Res.plurals.ready_stock, count, count))
        }
        if (summary.recipes > 0) add(stringResource(Res.string.ready_recipes, summary.recipes))
        if (summary.expenses > 0) add(stringResource(Res.string.ready_expenses, summary.expenses))
        if (summary.workers > 0) add(stringResource(Res.string.ready_workers, summary.workers))
    }
    if (lines.isEmpty()) return
    val icon = vectorResource(DesignRes.drawable.ic_check)
    CardList(items = lines.toImmutableList()) { line ->
        Row(
            horizontalArrangement = Arrangement.spacedBy(Barakat.spacing.s3),
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(vertical = Barakat.spacing.s3),
        ) {
            IconBadge(icon = icon, tone = RowTone.In)
            Text(text = line, style = Barakat.type.body, color = BarakatColors.Ink)
        }
    }
}

@Preview
@Composable
private fun ReadyScreenPreview() = BarakatTheme {
    ReadyScreen(
        state = ReadyUiState(
            businessName = "Пекарня «Нон»",
            summary = BusinessSummary(stockItems = 3, recipes = 1, expenses = 2, workers = 1),
        ),
        onAction = {},
    )
}
