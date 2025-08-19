// ui/home/HomeViewModel.kt
package com.example.minitravelplanner.ui.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.minitravelplanner.repository.AmadeusCityRepository
import com.example.minitravelplanner.repository.AmadeusFlightsRepository
import com.example.minitravelplanner.repository.FavoritesRepository
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.collectLatest
import java.text.NumberFormat
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Currency
import java.util.Locale

data class HomeUiState(
    val isLoading: Boolean = false,
    val items: List<DestinationUi> = emptyList(),
    val error: String? = null,
    val originIata: String = "YQG" // default/fallback; set from UI
)

class HomeViewModel(
    private val cityRepo: AmadeusCityRepository,
    private val flightsRepo: AmadeusFlightsRepository,
    private val favoritesRepo: FavoritesRepository
) : ViewModel() {

    private val _state = MutableStateFlow(HomeUiState())
    val state: StateFlow<HomeUiState> = _state

    // Track favorites as a set of ids for fast marking
    private val favoriteIds = MutableStateFlow<Set<String>>(emptySet())

    // ---- Concurrency guards ----
    private var versionCounter = 0           // bump on each search/origin change
    private var pricingJob: Job? = null      // cancel previous pricing

    init {
        // Keep favoriteIds updated and re-mark current list whenever favorites change
        viewModelScope.launch {
            favoritesRepo.favoritesFlow.collectLatest { favList ->
                favoriteIds.value = favList.map { it.id }.toSet()
                val curr = _state.value.items
                if (curr.isNotEmpty()) {
                    _state.value = _state.value.copy(
                        items = curr.map { it.copy(isSaved = favoriteIds.value.contains(it.id)) }
                    )
                }
            }
        }
    }

    fun onFavoriteClicked(item: DestinationUi) {
        viewModelScope.launch {
            if (favoritesRepo.isFavorite(item.id)) {
                favoritesRepo.remove(item.id)
            } else {
                favoritesRepo.add(item)
            }
            // favoriteIds + items will auto-update via the collector above
        }
    }

    fun setOrigin(iata: String) {
        _state.value = _state.value.copy(originIata = iata.trim().uppercase(Locale.US))
        repriceCurrentList()
    }

    fun search(keyword: String) {
        if (keyword.isBlank()) {
            pricingJob?.cancel()
            _state.value = _state.value.copy(items = emptyList(), error = null, isLoading = false)
            return
        }

        val myVersion = ++versionCounter
        viewModelScope.launch {
            _state.value = _state.value.copy(isLoading = true, error = null)

            val uiList = runCatching {
                val cities = cityRepo.searchCities(keyword, limit = 20)
                DestinationMapper.toUi(cities) // ensure id prefers city IATA
            }.getOrElse { e ->
                _state.value = _state.value.copy(isLoading = false, items = emptyList(), error = e.message)
                return@launch
            }

            if (myVersion != versionCounter) return@launch

            // Price first, then publish only priced rows (marked with isSaved)
            startPricing(uiList, myVersion)
        }
    }

    private fun repriceCurrentList() {
        val current = _state.value.items
        if (current.isEmpty()) return
        val myVersion = ++versionCounter
        startPricing(current, myVersion)
    }

    private fun startPricing(items: List<DestinationUi>, version: Int) {
        pricingJob?.cancel()
        pricingJob = viewModelScope.launch(Dispatchers.IO) {
            val origin = _state.value.originIata.trim().uppercase(Locale.US)
            val departDate = LocalDate.now().plusWeeks(6).format(DateTimeFormatter.ISO_LOCAL_DATE)

            fun formatMoney(amount: java.math.BigDecimal, currencyCode: String): String {
                val nf = NumberFormat.getCurrencyInstance()
                nf.currency = Currency.getInstance(currencyCode)
                nf.maximumFractionDigits = 0
                nf.minimumFractionDigits = 0
                return nf.format(amount)
            }

            // Only try pricing items with a 3-letter IATA id
            val toPrice = items.filter { it.id.length == 3 && it.id.all(Char::isLetter) }

            val priced = toPrice.map { item ->
                async {
                    val quote = runCatching {
                        flightsRepo.getCheapestPrice(
                            originIata = origin,
                            destIata = item.id, // city IATA like "PAR"
                            depart = departDate,
                            returnDate = null,
                            adults = 1,
                            currency = "CAD",
                            nonStop = null
                        )
                    }.getOrNull()

                    val priceText = quote?.let { "✈ ${formatMoney(it.amount, it.currency)}" }
                    item.copy(
                        priceText = priceText,
                        isSaved = favoriteIds.value.contains(item.id) // mark saved
                    )
                }
            }.awaitAll()

            if (version != versionCounter) return@launch

            withContext(Dispatchers.Main) {
                // Keep ONLY items that actually have a price, and mark favorites
                val filtered = priced
                    .filter { !it.priceText.isNullOrBlank() }
                    .map { it.copy(isSaved = favoriteIds.value.contains(it.id)) }

                _state.value = _state.value.copy(items = filtered, isLoading = false)
            }
        }
    }
}
