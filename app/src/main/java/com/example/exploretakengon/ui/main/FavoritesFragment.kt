package com.example.exploretakengon.ui.main

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.exploretakengon.data.db.DatabaseHelper
import com.example.exploretakengon.data.pref.SessionManager
import com.example.exploretakengon.databinding.FragmentFavoritesBinding
import com.example.exploretakengon.ui.wisata.WisataAdapter
import com.example.exploretakengon.ui.wisata.WisataDetailActivity

class FavoritesFragment : Fragment() {

    private var _binding: FragmentFavoritesBinding? = null
    private val binding get() = _binding!!

    private lateinit var dbHelper: DatabaseHelper
    private lateinit var sessionManager: SessionManager
    private lateinit var adapter: WisataAdapter

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentFavoritesBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val context = requireContext()
        dbHelper = DatabaseHelper(context)
        sessionManager = SessionManager(context)

        setupRecyclerView()
    }

    override fun onResume() {
        super.onResume()
        loadFavorites()
    }

    private fun setupRecyclerView() {
        adapter = WisataAdapter(
            onItemClick = { wisata ->
                val intent = Intent(requireContext(), WisataDetailActivity::class.java).apply {
                    putExtra(WisataDetailActivity.EXTRA_WISATA, wisata)
                }
                startActivity(intent)
            },
            onFavoriteClick = { wisata ->
                dbHelper.toggleFavorite(sessionManager.getUserId(), wisata.id)
                loadFavorites()
            }
        )

        binding.rvFavorites.layoutManager = LinearLayoutManager(requireContext())
        binding.rvFavorites.adapter = adapter
    }

    private fun loadFavorites() {
        val list = dbHelper.getFavoriteWisata(sessionManager.getUserId())
        adapter.submitList(list)

        if (list.isEmpty()) {
            binding.layoutEmptyFav.visibility = View.VISIBLE
            binding.rvFavorites.visibility = View.GONE
        } else {
            binding.layoutEmptyFav.visibility = View.GONE
            binding.rvFavorites.visibility = View.VISIBLE
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
