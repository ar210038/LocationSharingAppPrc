package com.example.locationsharingappprc

import android.os.Bundle
import android.widget.Toast
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.google.android.gms.maps.CameraUpdateFactory
import com.google.android.gms.maps.GoogleMap
import com.google.android.gms.maps.OnMapReadyCallback
import com.google.android.gms.maps.SupportMapFragment
import com.google.android.gms.maps.model.LatLng
import com.google.android.gms.maps.model.Marker
import com.google.android.gms.maps.model.MarkerOptions
import com.example.locationsharingappprc.databinding.ActivityMapsBinding

class GoogleMapActivity : AppCompatActivity(), OnMapReadyCallback {

    private lateinit var binding: ActivityMapsBinding
    private lateinit var map: GoogleMap
    private val markersMap = HashMap<String, Marker>()

    private val viewModel by viewModels<MapsViewModel> {
        object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T =
                MapsViewModel(UserRepository()) as T
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMapsBinding.inflate(layoutInflater)
        setContentView(binding.root)

        val mapFragment = supportFragmentManager
            .findFragmentById(R.id.map) as SupportMapFragment
        mapFragment.getMapAsync(this)
    }

    override fun onMapReady(googleMap: GoogleMap) {
        map = googleMap

        val showAll = intent.getBooleanExtra("showAll", false)
        val userId = intent.getStringExtra("uid")

        if (showAll) {
            viewModel.loadAllUsers()
        } else if (!userId.isNullOrEmpty()) {
            viewModel.loadSingleUser(userId)
        } else {
            Toast.makeText(this, "User ID not found", Toast.LENGTH_SHORT).show()
            finish()
        }

        viewModel.singleUser.observe(this) { user ->
            user?.let {
                if (it.latitude != null && it.longitude != null) {
                    val pos = LatLng(it.latitude, it.longitude)
                    updateMarker(it)
                    map.animateCamera(CameraUpdateFactory.newLatLngZoom(pos, 15f))
                }
            }
        }

        viewModel.allUsers.observe(this) { list ->
            list.forEach { user ->
                if (user.latitude != null && user.longitude != null) {
                    updateMarker(user)
                }
            }

            if (showAll && markersMap.isNotEmpty() && !hasCentered) {
                map.moveCamera(CameraUpdateFactory.newLatLngZoom(LatLng(23.6850, 90.3563), 6f))
                hasCentered = true
            }
        }
    }

    private var hasCentered = false

    private fun updateMarker(user: AppUser) {
        val pos = LatLng(user.latitude ?: 0.0, user.longitude ?: 0.0)
        val marker = markersMap[user.userId]

        if (marker != null) {
            marker.position = pos
            marker.title = user.displayName ?: user.userEmail
        } else {
            val newMarker = map.addMarker(
                MarkerOptions()
                    .position(pos)
                    .title(user.displayName ?: user.userEmail)
            )
            if (newMarker != null) {
                markersMap[user.userId] = newMarker
            }
        }
    }
}