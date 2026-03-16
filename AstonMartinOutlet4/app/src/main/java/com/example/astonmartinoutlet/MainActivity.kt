package com.example.astonmartinoutlet

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.ActionBarDrawerToggle
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.GravityCompat
import androidx.drawerlayout.widget.DrawerLayout
import androidx.fragment.app.Fragment
import com.google.android.material.appbar.MaterialToolbar
import com.google.android.material.navigation.NavigationView

class MainActivity : AppCompatActivity() {

    private lateinit var drawerLayout: DrawerLayout

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        drawerLayout = findViewById(R.id.drawerLayout)
        val toolbar = findViewById<MaterialToolbar>(R.id.mainToolbar)
        val navView = findViewById<NavigationView>(R.id.navigationView)

        // 1. SETUP THE HAMBURGER ICON
        setSupportActionBar(toolbar)
        val toggle = ActionBarDrawerToggle(this, drawerLayout, toolbar, R.string.open, R.string.close)
        drawerLayout.addDrawerListener(toggle)
        toggle.syncState()

        // 2. LOAD DEFAULT SCREEN (Showroom)
        if (savedInstanceState == null) {
            replaceFragment(HomeFragment())
            navView.setCheckedItem(R.id.nav_home)
        }

        // 3. HANDLE DRAWER CLICKS
        navView.setNavigationItemSelectedListener { item ->
            when (item.itemId) {
                R.id.nav_home -> replaceFragment(HomeFragment())
                R.id.nav_wishlist -> replaceFragment(WishlistFragment())
                R.id.nav_sms -> sendSMS()
                R.id.nav_email -> sendEmail()
            }
            // Close the drawer smoothly after clicking
            drawerLayout.closeDrawer(GravityCompat.START)
            true
        }
    }

    private fun replaceFragment(fragment: Fragment) {
        val bundle = Bundle()
        bundle.putString("USER_EMAIL", intent.getStringExtra("USER_EMAIL") ?: "guest")
        fragment.arguments = bundle

        supportFragmentManager.beginTransaction()
            .replace(R.id.fragmentContainer, fragment)
            .commit()
    }

    // ==========================================
    // REQUIREMENT 1: SENDING SMS
    // ==========================================
    private fun sendSMS() {
        val intent = Intent(Intent.ACTION_SENDTO).apply {
            data = Uri.parse("smsto:18005550199") // Fake Dealership Number
            putExtra("sms_body", "Hello Aston Martin Dealership, I am interested in booking a test drive.")
        }
        try {
            startActivity(intent)
        } catch (e: Exception) {
            Toast.makeText(this, "No SMS app found", Toast.LENGTH_SHORT).show()
        }
    }

    // ==========================================
    // REQUIREMENT 2: SENDING EMAIL
    // ==========================================
    private fun sendEmail() {
        val intent = Intent(Intent.ACTION_SENDTO).apply {
            data = Uri.parse("mailto:sales@astonmartin.com") // Dealership Email
            putExtra(Intent.EXTRA_SUBJECT, "Aston Martin Inquiry")
            putExtra(Intent.EXTRA_TEXT, "Hello, I would like to request more information about the current 2026 model range.")
        }
        try {
            startActivity(intent)
        } catch (e: Exception) {
            Toast.makeText(this, "No Email app found", Toast.LENGTH_SHORT).show()
        }
    }

    // Handle the back button so it closes the drawer if it's open, rather than exiting the app
    override fun onBackPressed() {
        if (drawerLayout.isDrawerOpen(GravityCompat.START)) {
            drawerLayout.closeDrawer(GravityCompat.START)
        } else {
            super.onBackPressed()
        }
    }
}