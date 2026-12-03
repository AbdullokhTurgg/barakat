package kg.barakat.feature.onboarding.invite

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import io.github.alexzhirkevich.qrose.rememberQrCodePainter
import kg.barakat.core.designsystem.Barakat
import kg.barakat.core.designsystem.BarakatColors
import kg.barakat.core.designsystem.BarakatRadius
import kg.barakat.core.designsystem.component.Pill
import kg.barakat.core.designsystem.component.PillTone
import kg.barakat.core.designsystem.component.cardShadow
import kg.barakat.feature.onboarding.resources.Res
import kg.barakat.feature.onboarding.resources.invite_code_label
import kg.barakat.feature.onboarding.resources.invite_expires
import org.jetbrains.compose.resources.stringResource

private val CodeStyle = TextStyle(fontSize = 34.sp, lineHeight = 40.sp)

@Composable
internal fun InviteCodeCard(code: String, modifier: Modifier = Modifier) {
    val shape = RoundedCornerShape(BarakatRadius.lg)
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(Barakat.spacing.s3),
        modifier = modifier
            .fillMaxWidth()
            .cardShadow(shape)
            .background(BarakatColors.Card, shape)
            .padding(Barakat.spacing.s5),
    ) {
        Image(
            painter = rememberQrCodePainter(code),
            contentDescription = null,
            modifier = Modifier.size(180.dp),
        )
        Text(
            text = stringResource(Res.string.invite_code_label),
            style = Barakat.type.label,
            color = BarakatColors.InkMuted,
        )
        Text(
            text = code.chunked(3).joinToString(" "),
            style = Barakat.type.amountHero.merge(CodeStyle),
            color = BarakatColors.Ink,
        )
        Pill(text = stringResource(Res.string.invite_expires), tone = PillTone.Up)
    }
}
