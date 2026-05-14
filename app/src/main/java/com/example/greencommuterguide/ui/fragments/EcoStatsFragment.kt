package com.example.greencommuterguide.ui.fragments

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import com.example.greencommuterguide.databinding.FragmentEcoStatsBinding

class EcoStatsFragment : Fragment() {

    private var _binding: FragmentEcoStatsBinding? = null
    private val binding get() = _binding!!

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentEcoStatsBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        // Load stats from Firestore
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
