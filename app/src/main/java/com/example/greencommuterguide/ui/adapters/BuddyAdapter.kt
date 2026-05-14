package com.example.greencommuterguide.ui.adapters

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.example.greencommuterguide.R
import com.example.greencommuterguide.data.model.Buddy
import com.example.greencommuterguide.databinding.ItemBuddyBinding

class BuddyAdapter(private val buddies: List<Buddy>) : RecyclerView.Adapter<BuddyAdapter.BuddyViewHolder>() {

    class BuddyViewHolder(private val binding: ItemBuddyBinding) : RecyclerView.ViewHolder(binding.root) {
        fun bind(buddy: Buddy) {
            binding.tvName.text = buddy.name
            binding.tvStatus.text = buddy.status
            binding.tvDistance.text = buddy.distance

            // Set status color
            val statusColor = when (buddy.status.lowercase()) {
                "online", "riding" -> android.R.color.holo_green_dark
                else -> android.R.color.darker_gray
            }
            binding.tvStatus.setTextColor(ContextCompat.getColor(itemView.context, statusColor))

            // Load profile image or placeholder
            if (buddy.profileImage.isNotEmpty()) {
                Glide.with(itemView.context)
                    .load(buddy.profileImage)
                    .circleCrop()
                    .placeholder(android.R.drawable.ic_menu_gallery)
                    .into(binding.ivProfile)
            } else {
                binding.ivProfile.setImageResource(android.R.drawable.ic_menu_gallery)
            }
            
            binding.root.setOnClickListener {
                // Potential action: Start chat or view profile
            }
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): BuddyViewHolder {
        val binding = ItemBuddyBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return BuddyViewHolder(binding)
    }

    override fun onBindViewHolder(holder: BuddyViewHolder, position: Int) {
        holder.bind(buddies[position])
    }

    override fun getItemCount(): Int = buddies.size
}
