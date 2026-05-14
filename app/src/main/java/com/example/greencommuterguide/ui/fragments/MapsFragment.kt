package com.example.greencommuterguide.ui.fragments

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Color
import android.location.Location
import android.net.Uri
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.EditText
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.core.app.ActivityCompat
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import com.example.greencommuterguide.R
import com.example.greencommuterguide.data.model.DangerReport
import com.example.greencommuterguide.databinding.FragmentMapsBinding
import com.google.android.gms.maps.CameraUpdateFactory
import com.google.android.gms.maps.GoogleMap
import com.google.android.gms.maps.OnMapReadyCallback
import com.google.android.gms.maps.SupportMapFragment
import com.google.android.gms.maps.model.*
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await
import java.util.*

class MapsFragment : Fragment(), OnMapReadyCallback {

    private var _binding: FragmentMapsBinding? = null
    private val binding get() = _binding!!
    private lateinit var mMap: GoogleMap
    private val db = FirebaseFirestore.getInstance()
    private val auth = FirebaseAuth.getInstance()

    private var currentLatLng = LatLng(12.9716, 77.5946)
    private var destinationLatLng = LatLng(12.9650, 77.6000)
    
    private val dangerReports = mutableListOf<DangerReport>()
    private var safePolyline: Polyline? = null
    private var fastPolyline: Polyline? = null
    private var isSafeRouteSelected = true

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentMapsBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        val mapFragment = childFragmentManager.findFragmentById(R.id.map) as SupportMapFragment?
        mapFragment?.getMapAsync(this)

        setupClickListeners()
    }

    private fun setupClickListeners() {
        binding.btnStartNavigation.setOnClickListener {
            startGoogleMapsNavigation()
        }

        binding.llYourLocation.setOnClickListener {
            mMap.animateCamera(CameraUpdateFactory.newLatLngZoom(currentLatLng, 15f))
        }

        binding.llDestination.setOnClickListener {
            showDestinationSearchDialog()
        }

        // Toggle route types
        binding.tvRouteTitle.setOnClickListener {
            isSafeRouteSelected = !isSafeRouteSelected
            updateRouteUI()
        }
    }

    private fun showDestinationSearchDialog() {
        val input = EditText(requireContext())
        input.hint = "Search for a destination..."
        input.setPadding(60, 40, 60, 40)
        
        AlertDialog.Builder(requireContext())
            .setTitle("Set Destination")
            .setView(input)
            .setPositiveButton("Go") { _, _ ->
                val place = input.text.toString()
                if (place.isNotEmpty()) {
                    binding.tvDestination.text = place
                    // Simulate a destination search result
                    destinationLatLng = LatLng(destinationLatLng.latitude + 0.005, destinationLatLng.longitude + 0.005)
                    refreshMap()
                }
            }
            .setNegativeButton("Cancel", null)
            .show()
    }

    override fun onMapReady(googleMap: GoogleMap) {
        mMap = googleMap
        mMap.uiSettings.isZoomControlsEnabled = true
        
        mMap.setOnPolylineClickListener { polyline ->
            isSafeRouteSelected = (polyline == safePolyline)
            updateRouteUI()
        }

        mMap.setOnMapLongClickListener { latLng ->
            showReportDangerDialog(latLng)
        }

        enableMyLocation()
        fetchDangersAndDraw()
    }

    private fun fetchDangersAndDraw() {
        lifecycleScope.launch {
            try {
                val snapshot = db.collection("dangers").get().await()
                dangerReports.clear()
                for (doc in snapshot.documents) {
                    doc.toObject(DangerReport::class.java)?.let { dangerReports.add(it) }
                }
                refreshMap()
            } catch (e: Exception) {
                refreshMap() // Still draw basic route even if DB fails
            }
        }
    }

    private fun refreshMap() {
        mMap.clear()
        
        // Draw Markers for Dangers
        for (report in dangerReports) {
            mMap.addMarker(MarkerOptions()
                .position(LatLng(report.latitude, report.longitude))
                .title("Reported Danger: ${report.description}")
                .icon(BitmapDescriptorFactory.defaultMarker(BitmapDescriptorFactory.HUE_ORANGE)))
        }

        // Add Start and End Markers
        mMap.addMarker(MarkerOptions().position(currentLatLng).title("Start").icon(BitmapDescriptorFactory.defaultMarker(BitmapDescriptorFactory.HUE_BLUE)))
        mMap.addMarker(MarkerOptions().position(destinationLatLng).title(binding.tvDestination.text.toString()))

        calculateAndDrawRoutes()
    }

    private fun calculateAndDrawRoutes() {
        // 1. FASTEST ROUTE (Direct line)
        val fastPoints = mutableListOf(currentLatLng, destinationLatLng)
        fastPolyline = mMap.addPolyline(PolylineOptions()
            .addAll(fastPoints)
            .color(Color.LTGRAY)
            .width(10f)
            .clickable(true))

        // 2. SAFE ROUTE (Avoids danger markers)
        val safePoints = mutableListOf<LatLng>()
        safePoints.add(currentLatLng)

        // Detour Logic: If a danger is near the direct path, add a waypoint to avoid it
        for (danger in dangerReports) {
            val dangerPos = LatLng(danger.latitude, danger.longitude)
            if (isPointNearLine(dangerPos, currentLatLng, destinationLatLng)) {
                // Add a "safety" waypoint 200m away from danger
                safePoints.add(LatLng(danger.latitude + 0.002, danger.longitude + 0.002))
            }
        }
        
        // Add some "scenic/safe" points if none were added by logic
        if (safePoints.size == 1) {
            safePoints.add(LatLng((currentLatLng.latitude + destinationLatLng.latitude)/2, (currentLatLng.longitude + destinationLatLng.longitude)/2 + 0.003))
        }
        
        safePoints.add(destinationLatLng)

        safePolyline = mMap.addPolyline(PolylineOptions()
            .addAll(safePoints)
            .color(Color.parseColor("#4CAF50"))
            .width(18f)
            .clickable(true))

        updateRouteUI()
        mMap.animateCamera(CameraUpdateFactory.newLatLngZoom(destinationLatLng, 14f))
    }

    private fun isPointNearLine(p: LatLng, start: LatLng, end: LatLng): Boolean {
        val dist = FloatArray(1)
        Location.distanceBetween(p.latitude, p.longitude, (start.latitude + end.latitude)/2, (start.longitude + end.longitude)/2, dist)
        return dist[0] < 500 // Within 500 meters
    }

    private fun updateRouteUI() {
        if (isSafeRouteSelected) {
            safePolyline?.color = Color.parseColor("#4CAF50")
            safePolyline?.zIndex = 2f
            fastPolyline?.color = Color.LTGRAY
            fastPolyline?.zIndex = 1f
            
            binding.tvRouteTitle.text = "Safe Cycling Route (Selected)"
            binding.tvRouteTitle.setTextColor(Color.parseColor("#4CAF50"))
            updateStats(isSafe = true)
        } else {
            safePolyline?.color = Color.parseColor("#81C784")
            safePolyline?.zIndex = 1f
            fastPolyline?.color = Color.WHITE
            fastPolyline?.zIndex = 2f
            
            binding.tvRouteTitle.text = "Fastest Route (Direct)"
            binding.tvRouteTitle.setTextColor(Color.WHITE)
            updateStats(isSafe = false)
        }
    }

    private fun updateStats(isSafe: Boolean) {
        val results = FloatArray(1)
        Location.distanceBetween(currentLatLng.latitude, currentLatLng.longitude, destinationLatLng.latitude, destinationLatLng.longitude, results)
        val baseKm = results[0] / 1000.0

        if (isSafe) {
            binding.tvRouteDistance.text = String.format(Locale.US, "%.1f km", baseKm + 0.5)
            binding.tvRouteTime.text = "${((baseKm + 0.5) * 4).toInt() + 3} min"
            binding.tvRouteTraffic.text = "Low Traffic"
        } else {
            binding.tvRouteDistance.text = String.format(Locale.US, "%.1f km", baseKm)
            binding.tvRouteTime.text = "${(baseKm * 4).toInt()} min"
            binding.tvRouteTraffic.text = "High Traffic"
        }
    }

    private fun startGoogleMapsNavigation() {
        val mode = if (isSafeRouteSelected) "b" else "d" // b for bike
        val gmmIntentUri = Uri.parse("google.navigation:q=${destinationLatLng.latitude},${destinationLatLng.longitude}&mode=$mode")
        val mapIntent = Intent(Intent.ACTION_VIEW, gmmIntentUri)
        mapIntent.setPackage("com.google.android.apps.maps")
        if (mapIntent.resolveActivity(requireActivity().packageManager) != null) {
            startActivity(mapIntent)
        }
    }

    private fun enableMyLocation() {
        if (ActivityCompat.checkSelfPermission(requireContext(), Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED) {
            mMap.isMyLocationEnabled = true
        } else {
            requestPermissions(arrayOf(Manifest.permission.ACCESS_FINE_LOCATION), 1001)
        }
    }

    private fun showReportDangerDialog(latLng: LatLng) {
        val dialogView = LayoutInflater.from(context).inflate(R.layout.dialog_report_danger, null)
        val etDescription = dialogView.findViewById<EditText>(R.id.et_danger_description)

        AlertDialog.Builder(requireContext())
            .setTitle("Report Danger Here")
            .setView(dialogView)
            .setPositiveButton("Report") { _, _ ->
                val desc = etDescription.text.toString()
                if (desc.isNotEmpty()) saveDangerReport(latLng, desc)
            }
            .setNegativeButton("Cancel", null)
            .show()
    }

    private fun saveDangerReport(latLng: LatLng, description: String) {
        val report = DangerReport(id = UUID.randomUUID().toString(), reporterUid = auth.currentUser?.uid ?: "anon",
            latitude = latLng.latitude, longitude = latLng.longitude, description = description)

        lifecycleScope.launch {
            try {
                db.collection("dangers").document(report.id).set(report).await()
                dangerReports.add(report)
                Toast.makeText(context, "Danger reported! Recalculating safe route...", Toast.LENGTH_SHORT).show()
                refreshMap()
            } catch (e: Exception) {
                Toast.makeText(context, "Error reporting: ${e.message}", Toast.LENGTH_SHORT).show()
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
