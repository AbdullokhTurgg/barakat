package kg.barakat.core.auth.pin

import com.russhwolf.settings.Settings
import org.koin.core.annotation.Single
import org.kotlincrypto.hash.sha2.SHA256
import org.kotlincrypto.random.CryptoRand
import kotlin.io.encoding.Base64

@Single(binds = [PinStore::class])
internal class SettingsPinStore(private val settings: Settings) : PinStore {

    override val hasPin: Boolean
        get() = settings.hasKey(HASH_KEY)

    override fun save(pin: String) {
        val salt = ByteArray(SALT_SIZE).also { CryptoRand.Default.nextBytes(it) }
        settings.putString(SALT_KEY, Base64.encode(salt))
        settings.putString(HASH_KEY, hash(salt, pin))
    }

    override fun verify(pin: String): Boolean {
        val salt = settings.getStringOrNull(SALT_KEY)?.let(Base64::decode) ?: return false
        return settings.getStringOrNull(HASH_KEY) == hash(salt, pin)
    }

    override fun clear() {
        settings.remove(HASH_KEY)
        settings.remove(SALT_KEY)
    }

    private fun hash(salt: ByteArray, pin: String): String =
        Base64.encode(SHA256().apply { update(salt); update(pin.encodeToByteArray()) }.digest())

    private companion object {
        const val HASH_KEY = "worker_pin_hash"
        const val SALT_KEY = "worker_pin_salt"
        const val SALT_SIZE = 16
    }
}
