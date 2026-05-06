package com.example.locationsharingappprc

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.ActivityCompat
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.google.android.gms.location.LocationServices
import com.example.locationsharingappprc.databinding.ActivityMyProfileBinding
import java.util.Locale

class MyProfileActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMyProfileBinding
    private val repo = UserRepository()
    private val viewModel by viewModels<MyProfileViewModel> {
        object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                return MyProfileViewModel(repo) as T
            }
        }
    }

    private var selectedUserId = ""
    private var selectedEmail = ""

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        binding = ActivityMyProfileBinding.inflate(layoutInflater)
        setContentView(binding.root)

        selectedUserId = intent.getStringExtra("uid") ?: run { finish(); return }
        selectedEmail = intent.getStringExtra("email") ?: ""

        binding.email.text = selectedEmail

        if (repo.getCurrentUserId() != selectedUserId) {
            binding.btnShare.visibility = View.GONE
            binding.btnUpdateUsername.visibility = View.GONE
            binding.edtUsername.isEnabled = false
        }

        viewModel.loadUser(selectedUserId)
        viewModel.user.observe(this) { user ->
            user?.let {
                binding.edtUsername.setText(it.displayName ?: "")
                binding.tvLatitude.text = "Lat: ${String.format(Locale.US, "%.4f", it.latitude ?: 0.0)}"
                binding.tvLongitude.text = "Lng: ${String.format(Locale.US, "%.4f", it.longitude ?: 0.0)}"
            }
        }

        viewModel.displayNameUpdateResult.observe(this) { success ->
            if (success) {
                Toast.makeText(this, "Display Name updated!", Toast.LENGTH_SHORT).show()
            } else {
                Toast.makeText(this, "Update failed", Toast.LENGTH_SHORT).show()
            }
        }

        binding.btnUpdateUsername.setOnClickListener {
            val displayName = binding.edtUsername.text.toString()
            if (displayName.isEmpty()) {
                Toast.makeText(this, "Display Name cannot be empty", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }
            viewModel.updateDisplayName(selectedUserId, displayName)
        }

        binding.btnMap.setOnClickListener {
            startActivity(Intent(this, GoogleMapActivity::class.java).apply {
                putExtra("uid", selectedUserId)
            })
        }

        binding.btnShare.setOnClickListener { shareMyLocation() }
    }

    private fun shareMyLocation() {
        val fusedLocation = LocationServices.getFusedLocationProviderClient(this)
        if (ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION)
            != PackageManager.PERMISSION_GRANTED
        ) {
            ActivityCompat.requestPermissions(this,
                arrayOf(Manifest.permission.ACCESS_FINE_LOCATION), 101)
            return
        }

        fusedLocation.lastLocation.addOnSuccessListener { loc ->
            if (loc != null) {
                viewModel.shareLocation(selectedUserId, loc.latitude, loc.longitude)
                Toast.makeText(this, "Location Updated!", Toast.LENGTH_SHORT).show()
            }
        }
    }
}