package com.example.astonmartinoutlet

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.ImageButton
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.google.android.material.floatingactionbutton.FloatingActionButton
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class DetailActivity : AppCompatActivity() {

    private lateinit var db: AppDatabase
    private var isSaved = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_detail) // Points to your renamed XML

        db = AppDatabase.getDatabase(this)

        val imgCar = findViewById<ImageView>(R.id.imgDetailCar)
        val tvName = findViewById<TextView>(R.id.tvDetailName)
        val tvPrice = findViewById<TextView>(R.id.tvDetailPrice)
        val tvEngine = findViewById<TextView>(R.id.tvDetailEngine)
        // 1. Added the binding for your new SDG 13 Material Card TextView
        val tvCarbonEmissions = findViewById<TextView>(R.id.tvCarbonEmissions)

        val fabAction = findViewById<FloatingActionButton>(R.id.fabAddWishlist)
        val btnBack = findViewById<ImageButton>(R.id.btnDetailBack)

        val name = intent.getStringExtra("MODEL_NAME") ?: "Car"
        val engine = intent.getStringExtra("ENGINE_SPEC") ?: "Specs"
        val price = intent.getStringExtra("PRICE") ?: "Price"
        val imgId = intent.getIntExtra("CAR_IMAGE", 0)
        val userEmail = intent.getStringExtra("USER_EMAIL") ?: "guest"

        tvName.text = name
        tvEngine.text = engine
        tvPrice.text = price
        if (imgId != 0) imgCar.setImageResource(imgId)

        // ==========================================
        // 🌱 2. SDG 13: Climate Action Logic
        // ==========================================
        val emissionsText = when (name) {
            "DB12", "Aston Martin DB12" -> "276 g/km CO2"
            "Vantage", "Aston Martin Vantage" -> "274 g/km CO2"
            "DBX707", "DBX", "Aston Martin DBX" -> "323 g/km CO2"
            "Vanquish", "Aston Martin Vanquish" -> "312 g/km CO2"
            "Valhalla", "Aston Martin Valhalla" -> "200 g/km CO2 (Hybrid Estimate)"
            "Valkyrie", "Aston Martin Valkyrie" -> "Track Focused - Hypercar Class"
            else -> "Data Pending WLTP Certification"
        }

        // Inject the specific emissions data into the UI
        tvCarbonEmissions.text = "Estimated Carbon Emissions: $emissionsText"
        // ==========================================
        val btnViewStats = findViewById<Button>(R.id.btnViewStats)
        btnViewStats.setOnClickListener {
            val intent = Intent(this, StatsActivity::class.java)
            // Note: We use "name" here because that is the variable you used earlier in DetailActivity
            intent.putExtra("CAR_NAME", name)
            startActivity(intent)
        }
        btnBack.setOnClickListener { finish() } // Simply closes the screen

        fabAction.setOnClickListener {
            if (!isSaved) {
                // First click: Save standard car to database
                lifecycleScope.launch {
                    withContext(Dispatchers.IO) {
                        val item = WishlistItem(
                            modelName = name,
                            price = price,
                            userEmail = userEmail,
                            configuration = "Standard Spec"
                        )
                        db.appDao().insertWishlist(item)
                    }
                    isSaved = true
                    // Change icon to a pencil/edit icon to indicate configuration is now available
                    fabAction.setImageResource(android.R.drawable.ic_menu_edit)
                    Toast.makeText(this@DetailActivity, "Added to Wishlist! Click again to Configure.", Toast.LENGTH_LONG).show()
                }
            } else {
                // Second click: Launch the Configurator Activity!
                val intent = Intent(this@DetailActivity, ConfiguratorActivity::class.java).apply {
                    putExtra("MODEL_NAME", name)
                    putExtra("USER_EMAIL", userEmail)
                }
                startActivity(intent)
            }
        }
    }
}