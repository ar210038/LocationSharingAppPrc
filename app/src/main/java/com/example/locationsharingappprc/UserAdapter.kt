package com.example.locationsharingappprc

import android.annotation.SuppressLint
import android.graphics.Color
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.example.locationsharingappprc.databinding.ItemUserBinding
import java.util.Locale

class UserAdapter(
    private val currentUserId: String,
    private val repo: UserRepository,
    private val onItemClick: (AppUser) -> Unit
) : ListAdapter<AppUser, UserAdapter.UserViewHolder>(DIFF_CALLBACK) {

    private var currentUser: AppUser? = null

    fun updateCurrentUser(user: AppUser?) {
        this.currentUser = user
        notifyDataSetChanged()
    }

    companion object {
        private val DIFF_CALLBACK = object : DiffUtil.ItemCallback<AppUser>() {
            override fun areItemsTheSame(oldItem: AppUser, newItem: AppUser) =
                oldItem.userId == newItem.userId

            override fun areContentsTheSame(oldItem: AppUser, newItem: AppUser) =
                oldItem == newItem
        }
    }

    class UserViewHolder(val binding: ItemUserBinding) :
        RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): UserViewHolder {
        val binding = ItemUserBinding.inflate(
            LayoutInflater.from(parent.context), parent, false
        )
        return UserViewHolder(binding)
    }

    @SuppressLint("SetTextI18n")
    override fun onBindViewHolder(holder: UserViewHolder, position: Int) {
        val user = getItem(position)
        // Requirement 18: Show User Name and Email Address. If User Name is Null, show default Text.
        holder.binding.tvUsername.text = user.displayName ?: "Default Name"
        holder.binding.tvEmail.text = user.userEmail
        holder.binding.tvLat.text = "LAT: ${String.format(Locale.US, "%.4f", user.latitude ?: 0.0)}"
        holder.binding.tvLng.text = "LNG: ${String.format(Locale.US, "%.4f", user.longitude ?: 0.0)}"

        if (currentUser != null && user.latitude != null && user.longitude != null &&
            currentUser!!.latitude != null && currentUser!!.longitude != null) {

            val distance = repo.calculateDistance(
                currentUser!!.latitude!!, currentUser!!.longitude!!,
                user.latitude!!, user.longitude!!
            )

            if (distance < 1000) {
                holder.binding.tvDistance.text = "${distance.toInt()}m NEARBY"
                holder.binding.tvDistance.setTextColor(Color.parseColor("#FF4B4B"))
                holder.binding.sideBar.setBackgroundColor(Color.parseColor("#FF4B4B"))
            } else {
                holder.binding.tvDistance.text = "${String.format(Locale.US, "%.1f", distance / 1000)}km"
                holder.binding.tvDistance.setTextColor(Color.parseColor("#00FF41"))
                holder.binding.sideBar.setBackgroundColor(Color.parseColor("#00FFFF"))
            }
        } else {
            holder.binding.tvDistance.text = "N/A"
            holder.binding.sideBar.setBackgroundColor(Color.parseColor("#00FFFF"))
        }

        holder.itemView.setOnClickListener {
            onItemClick(user)
        }
    }
}