package com.sb.quickmart

import android.os.Bundle
import android.view.View
import android.view.ViewGroup
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.get
import androidx.fragment.app.Fragment
import androidx.fragment.app.FragmentManager
import com.google.android.material.bottomnavigation.BottomNavigationView

class HomeActivity : AppCompatActivity() {

    private lateinit var bottomNavigation: BottomNavigationView
    private var activeFragment: Fragment? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        enableEdgeToEdge()
        setContentView(R.layout.activity_home)

        // Apply system bar insets
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { view, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            view.setPadding(
                systemBars.left,
                systemBars.top,
                systemBars.right,
                0
            )
            insets
        }

        bottomNavigation = findViewById(R.id.bottomNavigation)

        // Remove Material 3 active indicator
        bottomNavigation.itemActiveIndicatorColor = null

        // Automatically monitor fragment changes
        registerFragmentVisibilityCallback()

        // Load default fragment
        if (savedInstanceState == null) {
            loadFragment(HomeFragment(), false)
            bottomNavigation.selectedItemId = R.id.nav_home
        } else {
            activeFragment =
                supportFragmentManager.findFragmentById(
                    R.id.homeFragmentContainer
                )
            handleBottomNavVisibility(activeFragment)
        }

        setupBottomNavigation()
    }

    // =========================================================
    // REGISTER FRAGMENT CALLBACK
    // =========================================================
    private fun registerFragmentVisibilityCallback() {
        supportFragmentManager.registerFragmentLifecycleCallbacks(
            object : FragmentManager.FragmentLifecycleCallbacks() {
                override fun onFragmentResumed(
                    fm: FragmentManager,
                    fragment: Fragment
                ) {
                    if (fragment.id == R.id.homeFragmentContainer) {
                        activeFragment = fragment
                        handleBottomNavVisibility(fragment)
                    }
                }
            },
            true
        )
    }

    // =========================================================
    // DEFINE FRAGMENTS THAT SHOULD HIDE BOTTOM NAV
    // =========================================================
    private fun shouldHideBottomNav(fragment: Fragment): Boolean {
        return fragment is CategoryProductsFragment ||
                fragment is CartFragment ||
                fragment is PaymentFragment ||
                fragment is AddressFragment ||
                fragment is AddAddressFragment ||
                fragment is OrderHistoryFragment ||
                fragment is SearchFragment ||
                fragment is OrderSuccessFragment
    }

    // =========================================================
    // HANDLE BOTTOM NAV VISIBILITY
    // =========================================================
    private fun handleBottomNavVisibility(fragment: Fragment?) {
        if (fragment == null) return

        if (shouldHideBottomNav(fragment)) {
            hideBottomNavigation()
        } else {
            showBottomNavigation()
        }
    }

    // =========================================================
    // BOTTOM NAVIGATION
    // =========================================================
    private fun setupBottomNavigation() {
        bottomNavigation.setOnItemSelectedListener { item ->

            animateSelectedItem(item.itemId)

            when (item.itemId) {

                R.id.nav_home -> {
                    loadFragment(HomeFragment(), false)
                    true
                }

                R.id.nav_cart -> {
                    loadFragment(CartFragment(), false)
                    true
                }

                R.id.nav_profile -> {
                    loadFragment(ProfileFragment(), false)
                    true
                }

                R.id.nav_menu -> {
                    showMenuBottomSheet()
                    false   // keep previous tab selected
                }

                else -> false
            }
        }
    }
    private fun showMenuBottomSheet() {
        val tag = "MenuBottomSheet"

        // Prevent opening multiple sheets
        val existing =
            supportFragmentManager.findFragmentByTag(tag)

        if (existing == null) {
            MenuBottomSheetFragment().show(
                supportFragmentManager,
                tag
            )
        }
    }
    private fun hideMenuBottomSheet() {
        (
                supportFragmentManager.findFragmentByTag("MenuBottomSheet")
                        as? MenuBottomSheetFragment
                )?.dismiss()
    }
    // =========================================================
    // LOAD FRAGMENT
    // =========================================================
    fun loadFragment(
        fragment: Fragment,
        addToBackStack: Boolean = true
    ) {
        val transaction =
            supportFragmentManager.beginTransaction()
                .replace(
                    R.id.homeFragmentContainer,
                    fragment
                )

        if (addToBackStack) {
            transaction.addToBackStack(
                fragment::class.java.simpleName
            )
        }

        transaction.commit()
    }

    // =========================================================
    // SHOW / HIDE BOTTOM NAV
    // =========================================================
    fun hideBottomNavigation() {
        bottomNavigation.visibility = View.GONE
    }

    fun showBottomNavigation() {
        bottomNavigation.visibility = View.VISIBLE
    }

    // =========================================================
    // CLICK ANIMATION
    // =========================================================
    private fun animateSelectedItem(selectedItemId: Int) {
        val menuView =
            bottomNavigation.getChildAt(0) as? ViewGroup
                ?: return

        for (i in 0 until menuView.childCount) {
            val itemView = menuView.getChildAt(i)

            if (bottomNavigation.menu[i].itemId == selectedItemId) {
                itemView.animate()
                    .scaleX(1.15f)
                    .scaleY(1.15f)
                    .setDuration(120)
                    .withEndAction {
                        itemView.animate()
                            .scaleX(1f)
                            .scaleY(1f)
                            .setDuration(120)
                            .start()
                    }
                    .start()
                break
            }
        }
    }

    // =========================================================
    // BACK PRESS
    // =========================================================
    @Deprecated("Deprecated in Java")
    override fun onBackPressed() {
        if (supportFragmentManager.backStackEntryCount > 0) {
            supportFragmentManager.popBackStack()
            return
        }

        if (bottomNavigation.selectedItemId != R.id.nav_home) {
            bottomNavigation.selectedItemId = R.id.nav_home
        } else {
            super.onBackPressed()
        }
    }
}