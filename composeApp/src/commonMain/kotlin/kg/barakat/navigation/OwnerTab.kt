package kg.barakat.navigation

import kg.barakat.core.designsystem.resources.ic_chart
import kg.barakat.core.designsystem.resources.ic_home
import kg.barakat.core.designsystem.resources.ic_package
import kg.barakat.core.designsystem.resources.ic_users
import kg.barakat.core.navigation.DebtsRoute
import kg.barakat.core.navigation.HomeRoute
import kg.barakat.core.navigation.ReportsRoute
import kg.barakat.core.navigation.Route
import kg.barakat.core.navigation.StockRoute
import kg.barakat.core.navigation.TopLevelRoute
import kg.barakat.resources.Res
import kg.barakat.resources.tab_debts
import kg.barakat.resources.tab_home
import kg.barakat.resources.tab_reports
import kg.barakat.resources.tab_stock
import org.jetbrains.compose.resources.DrawableResource
import org.jetbrains.compose.resources.StringResource
import kg.barakat.core.designsystem.resources.Res as DesignRes

internal class OwnerTab(
    val route: TopLevelRoute,
    val label: StringResource,
    val icon: DrawableResource,
)

internal fun ownerTabsFor(home: Route): List<OwnerTab>? {
    if (home != HomeRoute.OwnerHome && home != HomeRoute.TraderHome) return null
    return listOf(
        OwnerTab(home as TopLevelRoute, Res.string.tab_home, DesignRes.drawable.ic_home),
        OwnerTab(StockRoute.Stock, Res.string.tab_stock, DesignRes.drawable.ic_package),
        OwnerTab(DebtsRoute.Debtors, Res.string.tab_debts, DesignRes.drawable.ic_users),
        OwnerTab(ReportsRoute.Reports, Res.string.tab_reports, DesignRes.drawable.ic_chart),
    )
}
