package kg.barakat.feature.home.owner

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kg.barakat.core.designsystem.Barakat
import kg.barakat.core.designsystem.BarakatColors
import kg.barakat.core.designsystem.component.BrandMark
import kg.barakat.core.designsystem.component.cardShadow
import kg.barakat.core.designsystem.format.dayMonthText
import kg.barakat.core.designsystem.resources.ic_settings
import kg.barakat.feature.home.resources.Res
import kg.barakat.feature.home.resources.home_greeting
import kg.barakat.feature.home.resources.home_settings
import kotlinx.datetime.LocalDate
import org.jetbrains.compose.resources.stringResource
import org.jetbrains.compose.resources.vectorResource
import kg.barakat.core.designsystem.resources.Res as DesignRes

private val GreetingStyle = TextStyle(
    fontSize = 20.sp,
    lineHeight = 26.sp,
    fontWeight = FontWeight.Bold,
)

@Composable
internal fun OwnerHomeHeader(
    businessName: String,
    ownerName: String,
    today: LocalDate?,
    onSettings: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(Barakat.spacing.s3),
        modifier = modifier.fillMaxWidth(),
    ) {
        BrandMark()
        Column(Modifier.weight(1f)) {
            Text(
                text = listOfNotNull(businessName, today?.let { dayMonthText(it) })
                    .filter(String::isNotEmpty)
                    .joinToString(" · "),
                style = Barakat.type.caption,
                color = BarakatColors.InkMuted,
            )
            Text(
                text = stringResource(Res.string.home_greeting, ownerName),
                style = Barakat.type.title.merge(GreetingStyle),
                color = BarakatColors.Ink,
            )
        }
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .size(44.dp)
                .cardShadow(CircleShape)
                .clip(CircleShape)
                .background(BarakatColors.Card)
                .clickable(onClick = onSettings),
        ) {
            Icon(
                imageVector = vectorResource(DesignRes.drawable.ic_settings),
                contentDescription = stringResource(Res.string.home_settings),
                tint = BarakatColors.Ink,
                modifier = Modifier.size(22.dp),
            )
        }
    }
}
