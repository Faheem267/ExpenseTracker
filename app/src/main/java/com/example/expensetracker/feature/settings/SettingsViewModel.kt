package com.example.expensetracker.feature.settings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.expensetracker.core.money.AppCurrency
import com.example.expensetracker.core.money.SupportedCurrencies
import com.example.expensetracker.data.datastore.CurrencyPreferenceRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class SettingsUiState(
    val selectedCurrency: AppCurrency = SupportedCurrencies.USD,
    val currencies: List<AppCurrency> = SupportedCurrencies.all,
    val pendingCurrency: AppCurrency? = null,
    val showChangeConfirmation: Boolean = false,
    val changeMessage: String? = null,
)

@HiltViewModel
class SettingsViewModel @Inject constructor(
    private val currencyPreferenceRepository: CurrencyPreferenceRepository,
) : ViewModel() {

    private val pendingCurrency = MutableStateFlow<AppCurrency?>(null)
    private val changeMessage = MutableStateFlow<String?>(null)

    val uiState: StateFlow<SettingsUiState> = combine(
        currencyPreferenceRepository.selectedCurrency,
        pendingCurrency,
        changeMessage,
    ) { selected, pending, message ->
        SettingsUiState(
            selectedCurrency = selected,
            currencies = SupportedCurrencies.all,
            pendingCurrency = pending,
            showChangeConfirmation = pending != null,
            changeMessage = message,
        )
    }.stateIn(viewModelScope, SharingStarted.Eagerly, SettingsUiState())

    fun onCurrencySelected(currency: AppCurrency) {
        val current = uiState.value.selectedCurrency
        if (currency.code == current.code) return
        changeMessage.value = null
        pendingCurrency.value = currency
    }

    fun dismissCurrencyChange() {
        pendingCurrency.value = null
    }

    fun confirmCurrencyChange() {
        val pending = pendingCurrency.value ?: return
        viewModelScope.launch {
            val result = runCatching { currencyPreferenceRepository.setCurrency(pending.code) }
            pendingCurrency.value = null
            changeMessage.value = result.fold(
                onSuccess = { "Currency changed to ${pending.code}. Existing amounts were not converted." },
                onFailure = { throwable ->
                    throwable.message ?: "Unable to change currency."
                },
            )
        }
    }

    fun onMessageShown() {
        changeMessage.value = null
    }
}
