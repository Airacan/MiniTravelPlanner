// ui/favorites/FavoritesFragment.kt
package com.example.minitravelplanner.ui.favourites

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.view.isVisible
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.minitravelplanner.data.FavoritesDb
import com.example.minitravelplanner.databinding.FragmentFavouritesBinding
import com.example.minitravelplanner.repository.FavoritesRepository
import com.example.minitravelplanner.ui.home.DestinationUi
import com.example.minitravelplanner.ui.home.DestinationsAdapter
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch

class FavouritesFragment : Fragment() {

    private var _binding: FragmentFavouritesBinding? = null
    private val binding get() = _binding!!

    private lateinit var adapter: DestinationsAdapter
    private lateinit var repo: FavoritesRepository

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, s: Bundle?): View {
        _binding = FragmentFavouritesBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        repo = FavoritesRepository(FavoritesDb.get(requireContext()).dao())

        adapter = DestinationsAdapter(
            onItemClick = { /* open details if you add one */ },
            onFavoriteClick = { item ->
                // Tap saved button again to remove
                viewLifecycleOwner.lifecycleScope.launch { repo.remove(item.id) }
            }
        )
        binding.favouritesRV.layoutManager = LinearLayoutManager(requireContext())
        binding.favouritesRV.adapter = adapter

        viewLifecycleOwner.lifecycleScope.launch {
            repo.favoritesFlow.collectLatest { list: List<DestinationUi> ->
                adapter.submitList(list)
            }
        }
    }

    override fun onDestroyView() {
        _binding = null
        super.onDestroyView()
    }
}
