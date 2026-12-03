package kg.barakat.core.designsystem.component

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kg.barakat.core.designsystem.Barakat
import kg.barakat.core.designsystem.BarakatColors
import kg.barakat.core.designsystem.BarakatRadius
import kg.barakat.core.designsystem.resources.Res
import kg.barakat.core.designsystem.resources.ic_alert
import org.jetbrains.compose.resources.vectorResource

@Composable
fun StockAlert(
    text: String,
    modifier: Modifier = Modifier,
    actionText: String? = null,
    onClick: (() -> Unit)? = null,
) {
    val shape = RoundedCornerShape(BarakatRadius.md)
    val textStyle = Barakat.type.label.merge(TextStyle(fontSize = 15.sp, lineHeight = 21.sp))
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(Barakat.spacing.s3),
        modifier = modifier
            .fillMaxWidth()
            .clip(shape)
            .background(BarakatColors.Gold100)
            .then(onClick?.let { Modifier.clickable(onClick = it) } ?: Modifier)
            .padding(horizontal = Barakat.spacing.s4, vertical = Barakat.spacing.s3),
    ) {
        Icon(
            imageVector = vectorResource(Res.drawable.ic_alert),
            contentDescription = null,
            tint = BarakatColors.Gold900,
            modifier = Modifier.size(24.dp),
        )
        Text(
            text = text,
            style = textStyle,
            color = BarakatColors.Gold900,
            modifier = Modifier.weight(1f),
        )
        actionText?.let {
            Text(
                text = it,
                style = textStyle.copy(fontWeight = FontWeight.SemiBold),
                color = BarakatColors.Gold900,
            )
        }
    }
}

@Preview
@Composable
private fun StockAlertPreview() = PreviewSurface {
    StockAlert(
        text = "Мука заканчивается — хватит на 2 дня",
        actionText = "Открыть",
        onClick = {},
    )
    StockAlert(text = "После выпуска муки хватит на 1 день")
}
