package kg.barakat.feature.onboarding.invite

import android.content.ActivityNotFoundException
import android.content.Intent
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext

@Composable
internal actual fun rememberTextSharer(): TextSharer {
    val context = LocalContext.current
    return remember(context) {
        TextSharer { text, target ->
            val intent = Intent(Intent.ACTION_SEND)
                .setType("text/plain")
                .putExtra(Intent.EXTRA_TEXT, text)
            try {
                context.startActivity(Intent(intent).setPackage(target.packageName))
            } catch (_: ActivityNotFoundException) {
                context.startActivity(Intent.createChooser(intent, null))
            }
        }
    }
}

private val ShareTarget.packageName: String
    get() = when (this) {
        ShareTarget.Telegram -> "org.telegram.messenger"
        ShareTarget.WhatsApp -> "com.whatsapp"
    }
