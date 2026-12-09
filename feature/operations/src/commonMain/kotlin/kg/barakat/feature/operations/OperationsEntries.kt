package kg.barakat.feature.operations

import androidx.navigation3.runtime.EntryProviderScope
import kg.barakat.core.designsystem.component.ScreenStub
import kg.barakat.core.navigation.FeatureEntries
import kg.barakat.core.navigation.OperationsRoute
import kg.barakat.feature.operations.production.ProductionRoute
import kg.barakat.feature.operations.receipt.ReceiptRoute
import kg.barakat.feature.operations.sale.SaleRoute
import kg.barakat.feature.operations.saledone.SaleDoneRoute
import org.koin.core.annotation.Named
import org.koin.core.annotation.Single

@Single(binds = [FeatureEntries::class])
@Named("operations")
internal class OperationsEntries : FeatureEntries {
    override fun EntryProviderScope<Any>.register() {
        entry<OperationsRoute.Sale> { route -> SaleRoute(route) }
        entry<OperationsRoute.SaleDone> { route -> SaleDoneRoute(route) }
        entry<OperationsRoute.Production> { route -> ProductionRoute(route) }
        entry<OperationsRoute.ServiceSale> { ScreenStub("P5") }
        entry<OperationsRoute.Receipt> { route -> ReceiptRoute(route) }
        entry<OperationsRoute.WriteOff> { ScreenStub("P7") }
        entry<OperationsRoute.Inventory> { ScreenStub("P8") }
        entry<OperationsRoute.DeleteOperation> { ScreenStub("N4") }
    }
}
