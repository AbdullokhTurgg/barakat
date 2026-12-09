package kg.barakat.feature.home.owner

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import kg.barakat.core.designsystem.Barakat
import kg.barakat.core.designsystem.BarakatColors
import kg.barakat.core.designsystem.BarakatTheme
import kg.barakat.core.designsystem.component.BarakatButton
import kg.barakat.core.designsystem.component.BarakatButtonStyle
import kg.barakat.core.designsystem.resources.ic_flame
import kg.barakat.core.designsystem.resources.ic_plus
import kg.barakat.core.model.DaySummary
import kg.barakat.core.model.Money
import kg.barakat.feature.home.resources.Res
import kg.barakat.feature.home.resources.home_empty
import kg.barakat.feature.home.resources.home_load_error
import kg.barakat.feature.home.resources.home_new_sale
import kg.barakat.feature.home.resources.home_production
import org.jetbrains.compose.resources.stringResource
import org.jetbrains.compose.resources.vectorResource
import org.koin.compose.viewmodel.koinViewModel
import kg.barakat.core.designsystem.resources.Res as DesignRes

@Composable
internal fun OwnerHomeRoute(viewModel: OwnerHomeViewModel = koinViewModel()) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    LaunchedEffect(Unit) { viewModel.onAction(OwnerHomeAction.Refresh) }
    OwnerHomeScreen(state = state, onAction = viewModel::onAction)
}

@Composable
internal fun OwnerHomeScreen(state: OwnerHomeUiState, onAction: (OwnerHomeAction) -> Unit) {
    Column(
        Modifier
            .fillMaxSize()
            .background(BarakatColors.Surface)
            .statusBarsPadding(),
    ) {
        Column(
            verticalArrangement = Arrangement.spacedBy(Barakat.spacing.s3),
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(Barakat.spacing.s4),
        ) {
            OwnerHomeHeader(
                businessName = state.businessName,
                ownerName = state.ownerName,
                today = state.today,
                onSettings = { onAction(OwnerHomeAction.Settings) },
            )
            state.summary?.let { summary ->
                ProfitHero(
                    summary = summary,
                    changePercent = state.changeVsYesterdayPercent,
                    onClick = { onAction(OwnerHomeAction.ProfitDetails) },
                )
                if (summary.salesCount == 0) HomeHint(stringResource(Res.string.home_empty))
            }
            if (state.hasError) HomeHint(stringResource(Res.string.home_load_error))
        }
        if (state.canProduce) {
            BarakatButton(
                text = stringResource(Res.string.home_production),
                style = BarakatButtonStyle.Secondary,
                icon = vectorResource(DesignRes.drawable.ic_flame),
                onClick = { onAction(OwnerHomeAction.Production) },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = Barakat.spacing.s4, vertical = Barakat.spacing.s1),
            )
        }
        BarakatButton(
            text = stringResource(Res.string.home_new_sale),
            icon = vectorResource(DesignRes.drawable.ic_plus),
            onClick = { onAction(OwnerHomeAction.NewSale) },
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = Barakat.spacing.s4, vertical = Barakat.spacing.s2),
        )
    }
}

@Composable
private fun HomeHint(text: String) {
    Text(text = text, style = Barakat.type.body, color = BarakatColors.InkMuted)
}

@Preview
@Composable
private fun OwnerHomeScreenPreview() = BarakatTheme {
    OwnerHomeScreen(
        state = OwnerHomeUiState(
            businessName = "Пекарня «Нон»",
            ownerName = "Карим ака",
            summary = DaySummary(
                revenue = Money.som(3_000),
                costOfSales = Money.som(750),
                writeOffLoss = Money.Zero,
                salaries = Money.som(600),
                otherExpenses = Money.som(633),
                netProfit = Money.som(1_017),
                salesCount = 1,
                debtsGiven = Money.Zero,
            ),
            changeVsYesterdayPercent = 12,
        ),
        onAction = {},
    )
}
