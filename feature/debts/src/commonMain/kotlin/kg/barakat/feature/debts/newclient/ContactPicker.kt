package kg.barakat.feature.debts.newclient

import androidx.compose.runtime.Composable

internal data class PickedContact(val name: String, val phone: String?)

internal fun interface ContactPicker {
    fun pick()
}

@Composable
internal expect fun rememberContactPicker(onPicked: (PickedContact) -> Unit): ContactPicker
