package com.example.astonmartinoutlet

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.ScrollView
import android.widget.TextView
import androidx.fragment.app.Fragment

class HomeFragment : Fragment(R.layout.fragment_home) {
    private val TAG = "LifecycleTracker"

    override fun onAttach(context: android.content.Context) {
        super.onAttach(context)
        android.util.Log.d(TAG, "1. onAttach: Fragment is attached to the Activity")
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        android.util.Log.d(TAG, "2. onCreate: Fragment is created")
    }

    // (Your existing onViewCreated is right here. Add this log to the top of it:)
    // android.util.Log.d(TAG, "3. onViewCreated: The XML layout is built and ready")

    override fun onStart() {
        super.onStart()
        android.util.Log.d(TAG, "4. onStart: Fragment is visible on screen")
    }

    override fun onResume() {
        super.onResume()
        android.util.Log.d(TAG, "5. onResume: Fragment is actively running and clickable")
    }

    override fun onPause() {
        super.onPause()
        android.util.Log.d(TAG, "6. onPause: Fragment is losing focus (partially covered)")
    }

    override fun onStop() {
        super.onStop()
        android.util.Log.d(TAG, "7. onStop: Fragment is completely hidden")
    }

    override fun onDestroyView() {
        super.onDestroyView()
        android.util.Log.d(TAG, "8. onDestroyView: The XML layout is destroyed to save memory")
    }

    override fun onDestroy() {
        super.onDestroy()
        android.util.Log.d(TAG, "9. onDestroy: Fragment is completely destroyed")
    }

    override fun onDetach() {
        super.onDetach()
        android.util.Log.d(TAG, "10. onDetach: Fragment is disconnected from the Activity")
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        // --- 1. TOP NAVIGATION SCROLL LOGIC ---
        val scrollView = view.findViewById<ScrollView>(R.id.mainScrollView)

        view.findViewById<Button>(R.id.btnNavModels).setOnClickListener {
            scrollView.smoothScrollTo(0, 0)
        }
        view.findViewById<Button>(R.id.btnNavHeritage).setOnClickListener {
            val target = view.findViewById<TextView>(R.id.tvHeritageHeader)
            scrollView.smoothScrollTo(0, target.top)
        }
        view.findViewById<Button>(R.id.btnNavAccessories).setOnClickListener {
            val target = view.findViewById<TextView>(R.id.tvAccessoriesHeader)
            scrollView.smoothScrollTo(0, target.top)
        }
        view.findViewById<Button>(R.id.btnNavAbout).setOnClickListener {
            val target = view.findViewById<TextView>(R.id.tvAboutHeader)
            scrollView.smoothScrollTo(0, target.top)
        }

        // --- 2. BIND ALL CURRENT MODELS ---
        setupClick(view, R.id.cardDB12, "DB12", "4.0L V8 Twin-Turbo", "$245,000", R.drawable.car_db12)
        setupClick(view, R.id.cardVantage, "Vantage", "4.0L V8 - 656HP", "$190,000", R.drawable.car_vantage)
        setupClick(view, R.id.cardDBX, "DBX 707", "707HP Luxury SUV", "$242,000", R.drawable.car_dbx)
        setupClick(view, R.id.cardValhalla, "Valhalla", "Hybrid Supercar", "$800,000", R.drawable.car_valhalla)
        setupClick(view, R.id.cardDBS, "DBS 770 Ultimate", "5.2L V12", "$387,000", R.drawable.car_dbs)
        setupClick(view, R.id.cardValkyrie, "Valkyrie", "6.5L V12 Hybrid", "$3,000,000", R.drawable.car_valkyrie)

        // --- 3. BIND ALL HERITAGE CARS ---
        setupClick(view, R.id.cardDB5, "DB5", "Classic Icon", "Price on Request", R.drawable.car_db5)
        setupClick(view, R.id.cardOne77, "One-77", "7.3L V12", "$1,800,000", R.drawable.car_one77)
        setupClick(view, R.id.cardVulcan, "Vulcan", "Track-Only V12", "$2,300,000", R.drawable.car_vulcan)
        setupClick(view, R.id.cardLagonda, "Lagonda Taraf", "Luxury Saloon", "$1,000,000", R.drawable.car_lagonda)

        // --- 4. BIND ALL ACCESSORIES ---
        setupClick(view, R.id.cardAccWatch, "AM Tourbillon", "Limited Edition", "$50,000", R.drawable.acc_watch)
        setupClick(view, R.id.cardAccLuggage, "Leather Luggage", "Bespoke Fit", "$5,000", R.drawable.acc_luggage)
        setupClick(view, R.id.cardAccHelmet, "Racing Helmet", "Carbon Fibre", "$3,000", R.drawable.acc_helmet)
        setupClick(view, R.id.cardAccKey, "Sapphire ECU Key", "Glass ECU", "$2,000", R.drawable.acc_key)

        // --- 5. STREET SPOTTER CAMERA BUTTON ---
        val fabCamera = view.findViewById<com.google.android.material.floatingactionbutton.FloatingActionButton>(R.id.fabStreetSpotter)
        fabCamera?.setOnClickListener {
            val intent = Intent(requireContext(), StreetSpotterActivity::class.java)
            startActivity(intent)
        }
    }

    private fun setupClick(parent: View, cardId: Int, name: String, specs: String, price: String, imgId: Int) {
        parent.findViewById<View>(cardId)?.setOnClickListener {
            val userEmail = arguments?.getString("USER_EMAIL") ?: "guest"
            val intent = Intent(requireContext(), DetailActivity::class.java).apply {
                putExtra("MODEL_NAME", name)
                putExtra("ENGINE_SPEC", specs)
                putExtra("PRICE", price)
                putExtra("CAR_IMAGE", imgId)
                putExtra("USER_EMAIL", userEmail)
            }
            startActivity(intent)
        }
    }
}