package com.example.greencommuterguide.ui.fragments

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.greencommuterguide.data.repository.FirebaseRepository
import com.example.greencommuterguide.databinding.FragmentBuddyBinding
import com.example.greencommuterguide.ui.adapters.BuddyAdapter
import kotlinx.coroutines.launch

class BuddyFragment : Fragment() {

    private var _binding: FragmentBuddyBinding? = null
    private val binding get() = _binding!!
    private val firebaseRepository = FirebaseRepository()

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentBuddyBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        setupRecyclerView()
        setupClickListeners()
        loadBuddies()
    }

    private fun setupRecyclerView() {
        binding.rvBuddies.layoutManager = LinearLayoutManager(requireContext())
    }

    private fun setupClickListeners() {
        binding.fabFindBuddy.setOnClickListener {
            Toast.makeText(requireContext(), "Searching for nearby cycling buddies...", Toast.LENGTH_SHORT).show()
            loadBuddies() // Refresh buddies
        }
    }

    private fun loadBuddies() {
        lifecycleScope.launch {
            val buddies = firebaseRepository.getAllBuddies()
            if (buddies.isNotEmpty()) {
                binding.rvBuddies.adapter = BuddyAdapter(buddies)
            } else {
                Toast.makeText(requireContext(), "No buddies found nearby.", Toast.LENGTH_SHORT).show()
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
