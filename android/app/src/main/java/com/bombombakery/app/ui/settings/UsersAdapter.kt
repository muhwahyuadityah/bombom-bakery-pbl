package com.bombombakery.app.ui.settings

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.bombombakery.app.data.model.UserDto
import com.bombombakery.app.databinding.ItemUserCardBinding

class UsersAdapter(
    private val onToggleActive: (UserDto, Boolean) -> Unit,
) : RecyclerView.Adapter<UsersAdapter.VH>() {

    private val items = mutableListOf<UserDto>()

    fun submitList(newItems: List<UserDto>) {
        items.clear()
        items.addAll(newItems)
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VH {
        val binding = ItemUserCardBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return VH(binding)
    }

    override fun onBindViewHolder(holder: VH, position: Int) {
        val user = items[position]
        val b = holder.binding
        b.tvUserName.text = user.name
        b.tvUserEmail.text = user.email
        b.tvUserRole.text = if (user.role == "superadmin") "Superadmin" else "Admin"

        b.switchActive.setOnCheckedChangeListener(null)
        b.switchActive.isChecked = user.isActive
        b.switchActive.isEnabled = user.role != "superadmin"
        b.switchActive.setOnCheckedChangeListener { _, isChecked ->
            onToggleActive(user, isChecked)
        }
    }

    override fun getItemCount(): Int = items.size

    class VH(val binding: ItemUserCardBinding) : RecyclerView.ViewHolder(binding.root)
}
