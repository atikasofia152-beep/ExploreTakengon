package com.example.exploretakengon.ui.main

import android.content.Intent
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.exploretakengon.R
import com.example.exploretakengon.data.db.DatabaseHelper
import com.example.exploretakengon.data.pref.SessionManager
import com.example.exploretakengon.databinding.FragmentHomeBinding
import com.example.exploretakengon.ui.wisata.AddEditWisataActivity
import com.example.exploretakengon.ui.wisata.FeaturedWisataAdapter
import com.example.exploretakengon.ui.wisata.WisataAdapter
import com.example.exploretakengon.ui.wisata.WisataDetailActivity

class HomeFragment : Fragment() {

    private var _binding: FragmentHomeBinding? = null
    private val binding get() = _binding!!

    private lateinit var dbHelper: DatabaseHelper
    private lateinit var sessionManager: SessionManager
    private lateinit var adapter: WisataAdapter
    private lateinit var featuredAdapter: FeaturedWisataAdapter

    private var currentSearch = ""
    private var currentCategory = "Semua"

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentHomeBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val context = requireContext()
        dbHelper = DatabaseHelper(context)
        sessionManager = SessionManager(context)

        setupRecyclerView()
        setupSearchAndFilter()
        setupFab()
    }

    override fun onResume() {
        super.onResume()
        loadData()
    }

    private fun setupRecyclerView() {
        featuredAdapter = FeaturedWisataAdapter { wisata ->
            val intent = Intent(requireContext(), WisataDetailActivity::class.java).apply {
                putExtra(WisataDetailActivity.EXTRA_WISATA, wisata)
            }
            startActivity(intent)
        }

        binding.rvFeatured.layoutManager =
            LinearLayoutManager(requireContext(), LinearLayoutManager.HORIZONTAL, false)
        binding.rvFeatured.adapter = featuredAdapter

        adapter = WisataAdapter(
            onItemClick = { wisata ->
                val intent = Intent(requireContext(), WisataDetailActivity::class.java).apply {
                    putExtra(WisataDetailActivity.EXTRA_WISATA, wisata)
                }
                startActivity(intent)
            },
            onFavoriteClick = { wisata ->
                dbHelper.toggleFavorite(sessionManager.getUserId(), wisata.id)
            }
        )

        binding.rvWisata.layoutManager = LinearLayoutManager(requireContext())
        binding.rvWisata.adapter = adapter
    }

    private fun setupSearchAndFilter() {
        binding.etSearch.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                currentSearch = s?.toString()?.trim() ?: ""
                binding.btnClearSearch.visibility = if (currentSearch.isNotEmpty()) View.VISIBLE else View.GONE
                loadData()
            }
            override fun afterTextChanged(s: Editable?) {}
        })

        binding.btnClearSearch.setOnClickListener {
            binding.etSearch.setText("")
        }

        binding.chipGroupCategory.setOnCheckedStateChangeListener { _, checkedIds ->
            if (checkedIds.isEmpty()) return@setOnCheckedStateChangeListener
            val selectedId = checkedIds.first()
            currentCategory = when (selectedId) {
                R.id.chipLake -> getString(R.string.category_lake)
                R.id.chipMountain -> getString(R.string.category_mountain)
                R.id.chipCulture -> getString(R.string.category_culture)
                R.id.chipAgro -> getString(R.string.category_agro)
                R.id.chipCulinary -> getString(R.string.category_culinary)
                else -> "Semua"
            }
            loadData()
        }
    }

    private fun setupFab() {
        if (sessionManager.isAdmin()) {
            binding.fabAddWisata.visibility = View.VISIBLE
            binding.fabAddWisata.setOnClickListener {
                startActivity(Intent(requireContext(), AddEditWisataActivity::class.java))
            }
        } else {
            binding.fabAddWisata.visibility = View.GONE
        }
    }

    private fun loadData() {
        val allWisata = dbHelper.getAllWisata(
            userId = sessionManager.getUserId(),
            searchQuery = "",
            kategori = "Semua"
        )
        val featuredList = allWisata.filter { it.rating >= 4.7 }.take(5)
        featuredAdapter.submitList(featuredList)

        if (currentSearch.isNotEmpty() || currentCategory != "Semua") {
            binding.layoutFeaturedSection.visibility = View.GONE
        } else {
            binding.layoutFeaturedSection.visibility = View.VISIBLE
        }

        val list = dbHelper.getAllWisata(
            userId = sessionManager.getUserId(),
            searchQuery = currentSearch,
            kategori = currentCategory
        )
        adapter.submitList(list)

        if (list.isEmpty()) {
            binding.layoutEmpty.visibility = View.VISIBLE
            binding.rvWisata.visibility = View.GONE
        } else {
            binding.layoutEmpty.visibility = View.GONE
            binding.rvWisata.visibility = View.VISIBLE
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
