package cz.utb.meteodenik.data

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.preferencesDataStore
import dagger.hilt.android.qualifiers.ApplicationContext
import java.io.IOException
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map

private val Context.nastaveni by preferencesDataStore("nastaveni")

interface Nastaveni {
    val fahrenheit: Flow<Boolean>
    suspend fun prepniJednotku()
}

@Singleton
internal class UlozeneNastaveni @Inject constructor(@ApplicationContext context: Context) : Nastaveni {
    private val uloziste = context.nastaveni
    private val klic = booleanPreferencesKey("fahrenheit")

    override val fahrenheit = uloziste.data
        .catch { if (it is IOException) emit(emptyPreferences()) else throw it }
        .map { it[klic] ?: false }
        .distinctUntilChanged()

    override suspend fun prepniJednotku() {
        uloziste.edit { it[klic] = !(it[klic] ?: false) }
    }
}
