package kg.barakat.feature.onboarding.business

import kg.barakat.core.designsystem.resources.ic_flame
import kg.barakat.core.designsystem.resources.ic_store
import kg.barakat.core.designsystem.resources.ic_tool
import kg.barakat.core.model.BusinessType
import kg.barakat.feature.onboarding.resources.Res
import kg.barakat.feature.onboarding.resources.business_type_production
import kg.barakat.feature.onboarding.resources.business_type_production_hint
import kg.barakat.feature.onboarding.resources.business_type_service
import kg.barakat.feature.onboarding.resources.business_type_service_hint
import kg.barakat.feature.onboarding.resources.business_type_trade
import kg.barakat.feature.onboarding.resources.business_type_trade_hint
import org.jetbrains.compose.resources.DrawableResource
import org.jetbrains.compose.resources.StringResource
import kg.barakat.core.designsystem.resources.Res as DesignRes

internal class BusinessTypeLabels(
    val title: StringResource,
    val hint: StringResource,
    val icon: DrawableResource,
)

internal val BusinessType.labels: BusinessTypeLabels
    get() = when (this) {
        BusinessType.Production -> BusinessTypeLabels(
            title = Res.string.business_type_production,
            hint = Res.string.business_type_production_hint,
            icon = DesignRes.drawable.ic_flame,
        )
        BusinessType.Service -> BusinessTypeLabels(
            title = Res.string.business_type_service,
            hint = Res.string.business_type_service_hint,
            icon = DesignRes.drawable.ic_tool,
        )
        BusinessType.Trade -> BusinessTypeLabels(
            title = Res.string.business_type_trade,
            hint = Res.string.business_type_trade_hint,
            icon = DesignRes.drawable.ic_store,
        )
    }
