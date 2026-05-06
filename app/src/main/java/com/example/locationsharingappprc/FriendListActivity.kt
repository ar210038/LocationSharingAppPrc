package com.example.locationsharingappprc

import android.Manifest
import android.annotation.SuppressLint
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.ActivityCompat
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.locationsharingappprc.databinding.ActivityFriendListBinding
import java.util.Locale

class FriendListActivity : AppCompatActivity() {

    private lateinit var binding: ActivityFriendListBinding
    private val repo = UserRepository()
    private lateinit var adapter: UserAdapter

    private val viewModel by viewModels<FriendListViewModel> {
        object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                return FriendListViewModel(repo) as T
            }
        }
    }

    private var isMenuOpen = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityFriendListBinding.inflate(layoutInflater)
        setContentView(binding.root)

        val currentUid = repo.getCurrentUserId() ?: ""

        adapter = UserAdapter(currentUid, repo) { selectedUser ->
            startActivity(Intent(this, GoogleMapActivity::class.java).apply {
                putExtra("uid", selectedUser.userId)
            })
        }

        binding.userRecycler.layoutManager = LinearLayoutManager(this)
        binding.userRecycler.setHasFixedSize(true)
        binding.userRecycler.adapter = adapter

        repo.getUserLive(currentUid) { user ->
            adapter.updateCurrentUser(user)
            loadCurrentUserDisplay(user)
        }

        viewModel.fetchUsers()
        viewModel.usersList.observe(this) { list ->
            adapter.submitList(list.filter { it.userId != currentUid })
        }

        checkLocationPermission()
        setupClickListeners()
    }

    private fun setupClickListeners() {
        binding.fabMain.setOnClickListener {
            if (isMenuOpen) closeMenu() else openMenu()
        }

        binding.fabProfile.setOnClickListener {
            navigateToProfile()
            closeMenu()
        }

        binding.fabShowMap.setOnClickListener {
            startActivity(Intent(this, GoogleMapActivity::class.java).apply {
                putExtra("showAll", true)
            })
            closeMenu()
        }

        binding.fabLogout.setOnClickListener {
            viewModel.logout()
            startActivity(Intent(this, AuthActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
            })
        }
    }

    private fun navigateToProfile() {
        val uid = repo.getCurrentUserId() ?: return
        val email = repo.getCurrentUserEmail() ?: ""
        startActivity(Intent(this, MyProfileActivity::class.java).apply {
            putExtra("uid", uid)
            putExtra("email", email)
        })
    }

    @SuppressLint("SetTextI18n")
    private fun loadCurrentUserDisplay(user: AppUser?) {
        user?.let {
            binding.tvMyProfileName.text = it.displayName ?: "No Name"
            binding.tvMyProfileEmail.text = it.userEmail
            binding.tvMyProfileLat.text = "LAT: ${String.format(Locale.US, "%.4f", it.latitude ?: 0.0)}"
            binding.tvMyProfileLng.text = "LNG: ${String.format(Locale.US, "%.4f", it.longitude ?: 0.0)}"
        }
    }

    private fun hasLocationPermission(): Boolean {
        return ActivityCompat.checkSelfPermission(
            this,
            Manifest.permission.ACCESS_FINE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED
    }

    private fun checkLocationPermission() {
        if (!hasLocationPermission()) {
            ActivityCompat.requestPermissions(
                this,
                arrayOf(Manifest.permission.ACCESS_FINE_LOCATION, Manifest.permission.ACCESS_COARSE_LOCATION),
                100
            )
        } else {
            updateLocationAutomatically()
        }
    }

    override fun onRequestPermissionsResult(
        requestCode: Int,
        permissions: Array<out String>,
        grantResults: IntArray
    ) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
        if (requestCode == 100 && grantResults.isNotEmpty() && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
            updateLocationAutomatically()
        }
    }

    private fun updateLocationAutomatically() {
        repo.updateLocationAuto(this) { success ->
            if (!success) Toast.makeText(this, "Location update failed", Toast.LENGTH_SHORT).show()
        }
    }

    private fun openMenu() {
        binding.fabProfile.visibility = View.VISIBLE
        binding.fabShowMap.visibility = View.VISIBLE
        binding.fabLogout.visibility = View.VISIBLE
        isMenuOpen = true
    }

    private fun closeMenu() {
        binding.fabProfile.visibility = View.GONE
        binding.fabShowMap.visibility = View.GONE
        binding.fabLogout.visibility = View.GONE
        isMenuOpen = false
    }

    override fun onResume() {
        super.onResume()
        isMenuOpen = false
        closeMenu()
    }
}