package com.example.astonmartinoutlet

import android.os.Bundle
import android.view.ContextMenu
import android.view.MenuItem
import android.view.View
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.ImageButton
import android.widget.PopupMenu
import android.widget.Spinner
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.google.android.material.appbar.MaterialToolbar
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class ConfiguratorActivity : AppCompatActivity() {

    private lateinit var db: AppDatabase

    val paints = listOf("Aston Martin Racing Green", "Jet Black", "Lunar White", "Hyper Red", "Satin Xenon Grey")
    val wheels = listOf("21 Inch Twin Spoke", "22 Inch Ribbon", "23 Inch Forged")
    val calipers = listOf("Dark Anodised", "Red", "Yellow", "Bronze")
    val carbon = listOf("None", "Lower Body Package", "Upper Body Package")
    val roofs = listOf("Body Color", "Gloss Black", "Carbon Fibre")
    val leathers = listOf("Onyx Black", "Bitter Chocolate", "Oxford Tan", "Spicy Red")

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.fragment_configurator)

        db = AppDatabase.getDatabase(this)

        val modelName = intent.getStringExtra("MODEL_NAME") ?: "Car"
        val userEmail = intent.getStringExtra("USER_EMAIL") ?: "guest"

        // ==========================================
        // 1. TOOLBAR SETUP (Title & Back Button)
        // ==========================================
        val toolbar = findViewById<MaterialToolbar>(R.id.configToolbar)
        toolbar.title = "CONFIGURE $modelName"
        toolbar.setNavigationOnClickListener { finish() }

        // ==========================================
        // 2. SHARE BUTTON (Popup Menu)
        // ==========================================
        val btnPopup = findViewById<ImageButton>(R.id.btnPopupMenu)
        btnPopup?.setOnClickListener { v ->
            val popup = PopupMenu(this, v)
            popup.menuInflater.inflate(R.menu.menu_popup, popup.menu)
            popup.setOnMenuItemClickListener { item ->
                when (item.itemId) {
                    R.id.popup_share -> {
                        Toast.makeText(this, "Preparing to share...", Toast.LENGTH_SHORT).show()
                        true
                    }
                    R.id.popup_copy -> {
                        Toast.makeText(this, "Copied to clipboard", Toast.LENGTH_SHORT).show()
                        true
                    }
                    else -> false
                }
            }
            popup.show()
        }

        // ==========================================
        // 3. YOUR NEW LAYER ICON (Options Menu)
        // ==========================================
        val btnOptions = findViewById<ImageButton>(R.id.btnOptionsManual)
        btnOptions?.setOnClickListener { v ->
            val popup = PopupMenu(this, v)
            popup.menuInflater.inflate(R.menu.menu_options, popup.menu)
            popup.setOnMenuItemClickListener { item ->
                when (item.itemId) {
                    R.id.action_help -> {
                        Toast.makeText(this, "Select your preferred materials from the dropdowns.", Toast.LENGTH_LONG).show()
                        true
                    }
                    R.id.action_dealer -> {
                        Toast.makeText(this, "Locating nearest Aston Martin dealer...", Toast.LENGTH_SHORT).show()
                        true
                    }
                    else -> false
                }
            }
            popup.show()
        }

        // Setup Spinners
        setupSpinner(R.id.spinPaint, paints)
        setupSpinner(R.id.spinWheel, wheels)
        setupSpinner(R.id.spinCaliper, calipers)
        setupSpinner(R.id.spinCarbon, carbon)
        setupSpinner(R.id.spinRoof, roofs)
        setupSpinner(R.id.spinLeather, leathers)

        // ==========================================
        // 4. CONTEXT MENU (Long-Press Save Button)
        // ==========================================
        val btnSave = findViewById<Button>(R.id.btnSaveConfig)
        registerForContextMenu(btnSave)

        btnSave.setOnClickListener {
            val paint = getSpinnerValue(R.id.spinPaint)
            val wheel = getSpinnerValue(R.id.spinWheel)
            val leather = getSpinnerValue(R.id.spinLeather)
            val fullConfig = "$paint | $wheel Wheels | $leather Interior"

            lifecycleScope.launch {
                withContext(Dispatchers.IO) {
                    val newItem = WishlistItem(
                        modelName = modelName,
                        price = "Configured Spec",
                        userEmail = userEmail,
                        configuration = fullConfig
                    )
                    db.appDao().insertWishlist(newItem)
                }
                Toast.makeText(this@ConfiguratorActivity, "Configuration Saved!", Toast.LENGTH_SHORT).show()
                finish()
            }
        }
    }

    // --- CONTEXT MENU OVERRIDES ---
    override fun onCreateContextMenu(menu: ContextMenu, v: View, menuInfo: ContextMenu.ContextMenuInfo?) {
        super.onCreateContextMenu(menu, v, menuInfo)
        menuInflater.inflate(R.menu.menu_context, menu)
    }

    override fun onContextItemSelected(item: MenuItem): Boolean {
        return when (item.itemId) {
            R.id.context_reset -> {
                Toast.makeText(this, "Selection Reset", Toast.LENGTH_SHORT).show()
                findViewById<Spinner>(R.id.spinPaint).setSelection(0)
                findViewById<Spinner>(R.id.spinWheel).setSelection(0)
                findViewById<Spinner>(R.id.spinLeather).setSelection(0)
                true
            }
            R.id.context_save_draft -> {
                Toast.makeText(this, "Saved as Draft", Toast.LENGTH_SHORT).show()
                true
            }
            else -> super.onContextItemSelected(item)
        }
    }

    private fun setupSpinner(id: Int, data: List<String>) {
        val spinner = findViewById<Spinner>(id) ?: return
        val adapter = ArrayAdapter(this, R.layout.item_spinner, data)
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        spinner.adapter = adapter
    }

    private fun getSpinnerValue(id: Int): String {
        return findViewById<Spinner>(id)?.selectedItem.toString()
    }
}