package com.example.astonmartinoutlet

import android.os.Bundle
import android.widget.Button
import android.widget.ImageView
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity

class HeritageDetailActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_heritage_detail)

        // 1. Initialize Views
        val imgCar = findViewById<ImageView>(R.id.imgHeritageCar)
        val tvName = findViewById<TextView>(R.id.tvHeritageName)
        val tvSpecs = findViewById<TextView>(R.id.tvHeritageSpecs)
        val btnBack = findViewById<Button>(R.id.btnHeritageBack)

        // 2. Get Data from Intent
        val name = intent.getStringExtra("CAR_NAME")
        val specs = intent.getStringExtra("CAR_SPECS")
        val imageResId = intent.getIntExtra("CAR_IMAGE", R.drawable.ic_launcher_background) // Default if missing

        // 3. Set Data
        tvName.text = name
        tvSpecs.text = specs
        imgCar.setImageResource(imageResId) // Sets the specific image passed!

        // 4. Back Button Logic
        btnBack.setOnClickListener {
            finish()
        }
    }
}