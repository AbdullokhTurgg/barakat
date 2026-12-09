package kg.barakat.feature.debts.newclient

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import platform.Contacts.CNContact
import platform.Contacts.CNContactFormatter
import platform.Contacts.CNContactFormatterStyle
import platform.Contacts.CNLabeledValue
import platform.Contacts.CNPhoneNumber
import platform.ContactsUI.CNContactPickerDelegateProtocol
import platform.ContactsUI.CNContactPickerViewController
import platform.UIKit.UIApplication
import platform.darwin.NSObject

@Composable
internal actual fun rememberContactPicker(onPicked: (PickedContact) -> Unit): ContactPicker {
    val callback = rememberUpdatedState(onPicked)
    val delegate = remember { ContactPickerDelegate { callback.value(it) } }
    return remember(delegate) {
        ContactPicker {
            val picker = CNContactPickerViewController()
            picker.delegate = delegate
            UIApplication.sharedApplication.keyWindow?.rootViewController
                ?.presentViewController(picker, animated = true, completion = null)
        }
    }
}

private class ContactPickerDelegate(
    private val onPicked: (PickedContact) -> Unit,
) : NSObject(), CNContactPickerDelegateProtocol {
    override fun contactPicker(picker: CNContactPickerViewController, didSelectContact: CNContact) {
        val name = CNContactFormatter.stringFromContact(
            didSelectContact,
            CNContactFormatterStyle.CNContactFormatterStyleFullName,
        )
        val phone = (didSelectContact.phoneNumbers.firstOrNull() as? CNLabeledValue)
            ?.value as? CNPhoneNumber
        onPicked(PickedContact(name = name.orEmpty(), phone = phone?.stringValue))
    }
}
