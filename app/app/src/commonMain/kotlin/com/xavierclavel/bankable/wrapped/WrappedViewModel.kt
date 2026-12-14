package com.xavierclavel.bankable.wrapped

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.xavierclavel.bankable.api.apiGetWrapped
import com.xavierclavel.bankable.api.apiGetWrappedYears
import com.xavierclavel.bankable.model.WrappedDto
import com.xavierclavel.bankable.platform.createKeyValueStore
import kotlinx.coroutines.launch

private const val STORE_NAME = "wrapped_prefs"
private fun seenKey(year: Int) = "seen_$year"

/**
 * Whether a Wrapped is open right now, and the one being watched. The backend decides
 * the season: outside it, [availableYear] stays null and no entry point shows.
 */
class WrappedViewModel : ViewModel() {
    private val store = createKeyValueStore(STORE_NAME)

    var availableYear by mutableStateOf<Int?>(null)
        private set
    // The available year's Wrapped has been opened at least once on this device.
    var seen by mutableStateOf(false)
        private set
    var wrapped by mutableStateOf<WrappedDto?>(null)
        private set
    var isLoading by mutableStateOf(false)
        private set
    var failed by mutableStateOf(false)
        private set

    init {
        checkAvailability()
    }

    fun checkAvailability() {
        viewModelScope.launch {
            try {
                val year = apiGetWrappedYears().maxOrNull()
                availableYear = year
                seen = year != null && store.getString(seenKey(year)) != null
            } catch (e: Exception) {
                // An older backend has no Wrapped: treat any failure as "nothing to show".
                availableYear = null
            }
        }
    }

    /** Load [year]'s Wrapped before navigating to "wrapped". */
    fun prepare(year: Int) {
        store.putString(seenKey(year), "1")
        if (year == availableYear) seen = true
        if (wrapped?.year == year) return
        wrapped = null
        failed = false
        isLoading = true
        viewModelScope.launch {
            try {
                wrapped = apiGetWrapped(year)
            } catch (e: Exception) {
                failed = true
            } finally {
                isLoading = false
            }
        }
    }
}
