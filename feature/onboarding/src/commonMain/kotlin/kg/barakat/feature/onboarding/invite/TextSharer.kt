package kg.barakat.feature.onboarding.invite

import androidx.compose.runtime.Composable

internal enum class ShareTarget { Telegram, WhatsApp }

internal fun interface TextSharer {
    fun share(text: String, target: ShareTarget)
}

@Composable
internal expect fun rememberTextSharer(): TextSharer
