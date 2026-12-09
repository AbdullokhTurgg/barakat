package kg.barakat.feature.debts.newclient

import android.app.Activity
import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.provider.ContactsContract.CommonDataKinds.Phone
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.platform.LocalContext

@Composable
internal actual fun rememberContactPicker(onPicked: (PickedContact) -> Unit): ContactPicker {
    val context = LocalContext.current
    val callback = rememberUpdatedState(onPicked)
    val launcher = rememberLauncherForActivityResult(
        ActivityResultContracts.StartActivityForResult(),
    ) { result ->
        val uri = result.data?.data
        if (result.resultCode == Activity.RESULT_OK && uri != null) {
            context.readContact(uri)?.let(callback.value)
        }
    }
    return remember(launcher) {
        ContactPicker {
            try {
                launcher.launch(Intent(Intent.ACTION_PICK, Phone.CONTENT_URI))
            } catch (_: ActivityNotFoundException) {
            }
        }
    }
}

private fun Context.readContact(uri: Uri): PickedContact? =
    contentResolver.query(uri, arrayOf(Phone.DISPLAY_NAME, Phone.NUMBER), null, null, null)
        ?.use { cursor ->
            if (!cursor.moveToFirst()) return@use null
            PickedContact(
                name = cursor.getString(0).orEmpty(),
                phone = cursor.getString(1),
            )
        }
