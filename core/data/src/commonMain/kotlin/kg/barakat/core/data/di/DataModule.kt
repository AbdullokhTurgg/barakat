package kg.barakat.core.data.di

import com.russhwolf.settings.Settings
import io.github.jan.supabase.SupabaseClient
import kg.barakat.core.data.remote.createBarakatSupabaseClient
import org.koin.core.annotation.ComponentScan
import org.koin.core.annotation.Configuration
import org.koin.core.annotation.Module
import org.koin.core.annotation.Single

@Module
@ComponentScan("kg.barakat.core.data")
@Configuration
class DataModule {
    @Single
    fun supabaseClient(): SupabaseClient = createBarakatSupabaseClient()

    @Single
    fun settings(): Settings = Settings()
}
