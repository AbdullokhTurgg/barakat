package kg.barakat.core.designsystem.component

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import kg.barakat.core.designsystem.Barakat
import kg.barakat.core.designsystem.BarakatColors
import kg.barakat.core.designsystem.resources.Res
import kg.barakat.core.designsystem.resources.back
import kg.barakat.core.designsystem.resources.ic_back
import org.jetbrains.compose.resources.stringResource
import org.jetbrains.compose.resources.vectorResource

@Composable
fun TopBar(
    title: String,
    modifier: Modifier = Modifier,
    subtitle: String? = null,
    onBack: (() -> Unit)? = null,
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(Barakat.spacing.s3),
        modifier = modifier
            .fillMaxWidth()
            .statusBarsPadding()
            .padding(start = 16.dp, end = 16.dp, top = 20.dp, bottom = 8.dp),
    ) {
        onBack?.let { BackButton(onClick = it) }
        Column(Modifier.weight(1f)) {
            subtitle?.let {
                Text(text = it, style = Barakat.type.caption, color = BarakatColors.InkMuted)
            }
            Text(text = title, style = Barakat.type.title, color = BarakatColors.Ink)
        }
    }
}

@Composable
fun BackButton(onClick: () -> Unit, modifier: Modifier = Modifier) {
    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
            .size(44.dp)
            .cardShadow(CircleShape)
            .clip(CircleShape)
            .background(BarakatColors.Card)
            .clickable(onClick = onClick),
    ) {
        Icon(
            imageVector = vectorResource(Res.drawable.ic_back),
            contentDescription = stringResource(Res.string.back),
            tint = BarakatColors.Ink,
            modifier = Modifier.size(22.dp),
        )
    }
}

@Preview
@Composable
private fun TopBarPreview() = PreviewSurface {
    TopBar(title = "Новая продажа", subtitle = "Пекарня «Нон»", onBack = {})
    TopBar(title = "Должники")
}
