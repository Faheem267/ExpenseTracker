package com.example.expensetracker.data.datastore

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.expensetracker.core.money.AppCurrency
import com.example.expensetracker.core.money.SupportedCurrencies
import dagger.hilt.android.qualifiers.ApplicationContext
import java.io.IOException
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map

private val Context.currencyDataStore by preferencesDataStore(name = "user_settings")

@Singleton
class CurrencyPreferenceRepositoryImpl @Inject constructor(
    @ApplicationContext private val context: Context,
) : CurrencyPreferenceRepository {

    override val selectedCurrency: Flow<AppCurrency> = context.currencyDataStore.data
        .catch { exception ->
            if (exception is IOException) emit(emptyPreferences()) else throw exception
        }
        .map { preferences ->
            SupportedCurrencies.fromCode(preferences[CURRENCY_CODE_KEY])
        }

    override suspend fun setCurrency(code: String) {
        val normalized = SupportedCurrencies.fromCode(code).code
        context.currencyDataStore.edit { preferences ->
            preferences[CURRENCY_CODE_KEY] = normalized
        }
    }

    private companion object {
        val CURRENCY_CODE_KEY = stringPreferencesKey("currency_code")
    }
}
