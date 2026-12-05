package kg.barakat.start

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kg.barakat.core.auth.pin.PinStore
import kg.barakat.core.auth.session.SessionRepository
import kg.barakat.core.data.profile.ProfileRepository
import kg.barakat.core.data.settings.LanguageRepository
import kg.barakat.core.model.Membership
import kg.barakat.core.navigation.HomeRoute
import kg.barakat.core.navigation.Navigator
import kg.barakat.core.navigation.OnboardingRoute
import kg.barakat.core.navigation.Route
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import org.koin.core.annotation.KoinViewModel

@KoinViewModel
internal class AppStartViewModel(
    private val session: SessionRepository,
    private val languages: LanguageRepository,
    private val profiles: ProfileRepository,
    private val navigator: Navigator,
    private val pinStore: PinStore,
) : ViewModel() {

    init {
        session.isSignedIn
            .onEach { signedIn -> navigator.resetTo(startRoute(signedIn)) }
            .launchIn(viewModelScope)
    }

    private suspend fun startRoute(signedIn: Boolean): Route {
        val language = languages.language.value
        if (!signedIn) return signedOutRoute(languageChosen = language != null)
        language?.let { runCatching { profiles.saveLanguage(it) } }
        val route = signedInRoute(loadMembership(), session.isAnonymous)
        val locked = route == HomeRoute.WorkerHome && pinStore.hasPin
        return if (locked) OnboardingRoute.PinLock else route
    }

    private suspend fun loadMembership(): Membership? {
        while (true) {
            runCatching { session.membership() }.onSuccess { return it }
            delay(RETRY_DELAY_MS)
        }
    }

    private companion object {
        const val RETRY_DELAY_MS = 2_000L
    }
}
