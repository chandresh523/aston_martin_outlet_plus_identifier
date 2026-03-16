package com.example.astonmartinoutlet

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView

class WishlistAdapter(
    private var items: List<WishlistItem>,
    private val onItemClicked: (WishlistItem) -> Unit
) : RecyclerView.Adapter<WishlistAdapter.WishlistViewHolder>() {

    class WishlistViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val tvName: TextView = view.findViewById(R.id.tvSavedName)
        val tvConfig: TextView = view.findViewById(R.id.tvSavedConfig)
        val tvPrice: TextView = view.findViewById(R.id.tvSavedPrice)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): WishlistViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_wishlist, parent, false)
        return WishlistViewHolder(view)
    }

    override fun onBindViewHolder(holder: WishlistViewHolder, position: Int) {
        val currentItem = items[position]
        holder.tvName.text = currentItem.modelName
        holder.tvConfig.text = currentItem.configuration
        holder.tvPrice.text = currentItem.price

        // Listen for clicks to trigger our Action Box!
        holder.itemView.setOnClickListener {
            onItemClicked(currentItem)
        }
    }

    override fun getItemCount(): Int = items.size

    fun updateData(newItems: List<WishlistItem>) {
        items = newItems
        notifyDataSetChanged()
    }
}