// ui/home/HomeFragment.kt
package com.example.minitravelplanner.ui.home

import android.content.Context
import android.os.Bundle
import android.view.*
import android.view.inputmethod.InputMethodManager
import android.widget.Toast
import androidx.core.view.isVisible
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.minitravelplanner.APIs.AmadeusAuthApi
import com.example.minitravelplanner.APIs.AmadeusCityApi
import com.example.minitravelplanner.APIs.AmadeusFlightsApi
import com.example.minitravelplanner.APIs.AmadeusRetrofit
import com.example.minitravelplanner.APIs.Secrets
import com.example.minitravelplanner.data.FavoritesDb       // <-- make sure this path matches your file
// If your DB file is at data/FavoritesDb.kt (no "favorites" package), use:
// import com.example.minitravelplanner.data.FavoritesDb
import com.example.minitravelplanner.databinding.FragmentHomeBinding
import com.example.minitravelplanner.repository.AmadeusCityRepository
import com.example.minitravelplanner.repository.AmadeusFlightsRepository
import com.example.minitravelplanner.repository.FavoritesRepository
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch

class HomeFragment : Fragment() {

    private var _binding: FragmentHomeBinding? = null
    private val binding get() = _binding!!

    private lateinit var vm: HomeViewModel
    private lateinit var adapter: DestinationsAdapter

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, s: Bundle?): View {
        _binding = FragmentHomeBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        // Build APIs
        val authApi: AmadeusAuthApi = AmadeusRetrofit.auth()
        val cityApi: AmadeusCityApi = AmadeusRetrofit.city()
        val flightsApi: AmadeusFlightsApi = AmadeusRetrofit.flights()

        // Repos
        val cityRepo = AmadeusCityRepository(authApi, cityApi, Secrets.AMADEUS_CLIENT_ID, Secrets.AMADEUS_CLIENT_SECRET)
        val flightsRepo = AmadeusFlightsRepository(authApi, flightsApi, Secrets.AMADEUS_CLIENT_ID, Secrets.AMADEUS_CLIENT_SECRET, defaultCurrency = "CAD")

        val favDao = FavoritesDb.get(requireContext()).dao()
        val favoritesRepo = FavoritesRepository(favDao)

        // ViewModel (now requires favoritesRepo)
        vm = HomeViewModel(cityRepo, flightsRepo, favoritesRepo)

        // RecyclerView + adapter (now needs two callbacks)
        adapter = DestinationsAdapter(
            onItemClick = { /* TODO: open details if you add a details screen */ },
            onFavoriteClick = { item -> vm.onFavoriteClicked(item) }
        )
        binding.homeRV.layoutManager = LinearLayoutManager(requireContext())
        binding.homeRV.adapter = adapter

        // State-driven UI
        viewLifecycleOwner.lifecycleScope.launch {
            vm.state.collectLatest { st ->
                adapter.submitList(st.items)
                when {
                    st.isLoading -> {
                        binding.homePB.isVisible = true
                        binding.homeNoDataTV.isVisible = false
                    }
                    st.items.isEmpty() -> {
                        binding.homePB.isVisible = false
                        binding.homeNoDataTV.isVisible = true
                    }
                    else -> {
                        binding.homePB.isVisible = false
                        binding.homeNoDataTV.isVisible = false
                    }
                }
            }
        }
    }

    /** Called by the Activity FAB to trigger a search. */
    fun performSearchFromActivity() {
        val origin = binding.homeOriginET.text.toString().trim().uppercase()
        val dest   = binding.homeDestinationET.text.toString().trim()

        // Hide keyboard
        val imm = requireContext().getSystemService(Context.INPUT_METHOD_SERVICE) as InputMethodManager
        imm.hideSoftInputFromWindow(binding.homeDestinationET.windowToken, 0)

        // Validate inputs
        if (origin.length != 3 || !origin.all { it.isLetter() }) {
            Toast.makeText(requireContext(), "Enter a valid origin IATA (e.g., YYZ)", Toast.LENGTH_SHORT).show()
            return
        }
        if (dest.isBlank()) {
            Toast.makeText(requireContext(), "Enter a destination keyword (e.g., par, tokyo)", Toast.LENGTH_SHORT).show()
            return
        }

        vm.setOrigin(origin)
        vm.search(dest)
    }

    override fun onDestroyView() {
        _binding = null
        super.onDestroyView()
    }
}
