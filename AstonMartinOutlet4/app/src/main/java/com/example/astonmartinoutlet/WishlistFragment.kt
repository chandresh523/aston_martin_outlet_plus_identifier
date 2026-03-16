package com.example.astonmartinoutlet

import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.floatingactionbutton.FloatingActionButton
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class WishlistFragment : Fragment(R.layout.fragment_wishlist) {

    private lateinit var db: AppDatabase
    private lateinit var adapter: WishlistAdapter

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        db = AppDatabase.getDatabase(requireContext())

        // 1. SETUP RECYCLERVIEW
        val recyclerView = view.findViewById<RecyclerView>(R.id.recyclerViewWishlist)
        recyclerView.layoutManager = LinearLayoutManager(requireContext())

        // Define what happens when a user clicks a car in the list (AlertDialog #1)
        adapter = WishlistAdapter(emptyList()) { clickedItem ->
            showDeleteDialog(clickedItem)
        }
        recyclerView.adapter = adapter

        // 2. SETUP THE FAB (AlertDialog #2)
        val fabCheckout = view.findViewById<FloatingActionButton>(R.id.fabCheckout)
        fabCheckout.setOnClickListener {
            showCheckoutDialog()
        }

        // Load data immediately
        loadWishlist()
    }

    // Refresh data whenever the screen becomes visible again
    override fun onResume() {
        super.onResume()
        loadWishlist()
    }

    private fun loadWishlist() {
        val userEmail = arguments?.getString("USER_EMAIL") ?: "guest"
        lifecycleScope.launch {
            val items = withContext(Dispatchers.IO) {
                db.appDao().getWishlistForUser(userEmail)
            }
            adapter.updateData(items)
        }
    }

    // --- ACTION BOX 1: Delete Confirmation ---
    private fun showDeleteDialog(item: WishlistItem) {
        // FIXED: Removed the unresolved theme style so it uses default system dark mode
        AlertDialog.Builder(requireContext())
            .setTitle("Remove Vehicle")
            .setMessage("Are you sure you want to remove the ${item.modelName} from your garage?")
            .setPositiveButton("Delete") { dialog, _ ->
                lifecycleScope.launch {
                    withContext(Dispatchers.IO) {
                        db.appDao().deleteWishlist(item)
                    }
                    loadWishlist() // Refresh the list
                    Toast.makeText(requireContext(), "Vehicle removed", Toast.LENGTH_SHORT).show()
                }
                dialog.dismiss()
            }
            .setNegativeButton("Cancel") { dialog, _ ->
                dialog.dismiss()
            }
            .show()
    }

    // --- ACTION BOX 2: Checkout Confirmation ---
    private fun showCheckoutDialog() {
        // FIXED: Removed the unresolved theme style
        AlertDialog.Builder(requireContext())
            .setTitle("Confirm Order")
            .setMessage("Would you like to send this entire configuration list to your nearest Aston Martin dealership for a formal quote?")
            .setPositiveButton("Send to Dealer") { dialog, _ ->
                Toast.makeText(requireContext(), "Order details sent securely!", Toast.LENGTH_LONG).show()
                dialog.dismiss()
            }
            .setNegativeButton("Keep Browsing") { dialog, _ ->
                dialog.dismiss()
            }
            .show()
    }
}