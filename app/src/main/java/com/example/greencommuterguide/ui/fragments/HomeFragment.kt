package com.example.greencommuterguide.ui.fragments

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import com.example.greencommuterguide.R
import com.example.greencommuterguide.data.repository.FirebaseRepository
import com.example.greencommuterguide.data.repository.GeminiRepository
import com.example.greencommuterguide.databinding.FragmentHomeBinding
import kotlinx.coroutines.launch
import java.util.Locale

class HomeFragment : Fragment() {

    private var _binding: FragmentHomeBinding? = null
    private val binding get() = _binding!!

    private val firebaseRepository = FirebaseRepository()
    private val geminiRepository = GeminiRepository("YOUR_GEMINI_API_KEY")

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentHomeBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        setupFirebaseData()
        setupGeminiTips()
        setupClickListeners()
    }

    private fun setupClickListeners() {
        // 🚴 Start Ride
        binding.btnStartRide.setOnClickListener {
            findNavController().navigate(R.id.mapsFragment)
        }

        // 🗺️ Safe Route - Pass argument to highlight safe route
        binding.btnSafeRoute.setOnClickListener {
            val bundle = Bundle().apply { putBoolean("focus_safe", true) }
            findNavController().navigate(R.id.mapsFragment, bundle)
        }

        // ⚠️ Report Danger - Pass argument to enable reporting
        binding.btnReportDanger.setOnClickListener {
            val bundle = Bundle().apply { putBoolean("report_mode", true) }
            findNavController().navigate(R.id.mapsFragment, bundle)
        }

        // 👥 Find Buddy
        binding.btnFindBuddy.setOnClickListener {
            findNavController().navigate(R.id.buddyFragment)
        }
    }

    private fun setupFirebaseData() {
        lifecycleScope.launch {
            val user = firebaseRepository.getUserData()
            user?.let {
                binding.tvWelcome.text = String.format("Hello, %s!", it.name)
                binding.tvMonthlyCo2.text = String.format(Locale.getDefault(), "%.1fkg", it.totalCO2)
                binding.tvDistance.text = String.format(Locale.getDefault(), "%.1fkm", it.totalDistance)
                binding.tvTodayCo2.text = "0g"
            }
        }
    }

    private fun setupGeminiTips() {
        lifecycleScope.launch {
            val tip = geminiRepository.getEcoTips("Give me a short, inspiring eco-friendly tip for a cyclist today.")
            binding.tvGeminiTip.text = tip ?: "Keep cycling for a greener planet!"
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
