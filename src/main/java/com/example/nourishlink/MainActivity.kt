
package com.example.nourishlink

import android.content.Intent
import android.content.res.ColorStateList
import android.graphics.Color
import android.graphics.drawable.GradientDrawable
import android.net.Uri
import android.os.Bundle
import android.view.Gravity
import android.view.View
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.appbar.MaterialToolbar
import com.google.android.material.bottomnavigation.BottomNavigationView
import com.google.android.material.button.MaterialButton
import com.google.android.material.card.MaterialCardView

class MainActivity : AppCompatActivity() {

    private lateinit var content: LinearLayout
    private lateinit var toolbar: MaterialToolbar
    private lateinit var nav: BottomNavigationView

    private var banks: List<FoodBankItem> = emptyList()
    private var banksLoaded = false
    private var banksLoading = false
    private var bankLoadError: String? = null

    private val guestMode
        get() = intent.getBooleanExtra("guest_mode", false) &&
                FirebaseRepository.auth.currentUser == null

    private fun dp(value: Int): Int {
        return (value * resources.displayMetrics.density).toInt()
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        content = findViewById(R.id.contentContainer)
        toolbar = findViewById(R.id.topAppBar)
        nav = findViewById(R.id.bottomNavigation)

        toolbar.title = "🌱 NourishLink"

        toolbar.setOnMenuItemClickListener { item ->

            if (item.itemId == R.id.action_logout) {

                if (guestMode) {
                    finish()
                } else {
                    showSignOutDialog()
                }

                true
            } else {
                false
            }
        }

        nav.setOnItemSelectedListener { item ->

            when (item.itemId) {
                R.id.nav_locator -> showLocator()
                R.id.nav_donations -> showDonations()
                R.id.nav_urgent -> showUrgentNeeds()
                R.id.nav_impact -> showImpact()
                else -> false
            }
        }

        nav.selectedItemId = R.id.nav_locator

        loadFoodBanks()
    }

    // --------------------------------------------------
    // SIGN OUT CONFIRMATION
    // --------------------------------------------------

    private fun showSignOutDialog() {

        val forestGreen = Color.parseColor("#183B35")
        val ivory = Color.parseColor("#F5F1E8")
        val textColor = Color.parseColor("#34443D")

        val box = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(24), dp(24), dp(24), dp(22))

            background = GradientDrawable().apply {
                setColor(ivory)
                cornerRadius = dp(22).toFloat()
            }
        }

        val title = TextView(this).apply {
            text = "Sign out"
            textSize = 21f
            setTextColor(forestGreen)
            setTypeface(null, android.graphics.Typeface.BOLD)
        }

        val message = TextView(this).apply {
            text = "Are you sure you want to sign out?"
            textSize = 15f
            setTextColor(textColor)
            setPadding(0, dp(12), 0, dp(8))
        }

        val buttonRow = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.END
        }

        val cancelButton = TextView(this).apply {
            text = "Cancel"
            textSize = 14f
            gravity = Gravity.CENTER
            setTypeface(null, android.graphics.Typeface.BOLD)
            setTextColor(forestGreen)
            setPadding(dp(20), dp(12), dp(20), dp(12))

            background = GradientDrawable().apply {
                setColor(Color.WHITE)
                cornerRadius = dp(13).toFloat()
                setStroke(dp(1), forestGreen)
            }

            isClickable = true
            isFocusable = true
        }

        val signOutButton = TextView(this).apply {
            text = "Sign out"
            textSize = 14f
            gravity = Gravity.CENTER
            setTypeface(null, android.graphics.Typeface.BOLD)
            setTextColor(Color.WHITE)
            setPadding(dp(20), dp(12), dp(20), dp(12))

            background = GradientDrawable().apply {
                setColor(forestGreen)
                cornerRadius = dp(13).toFloat()
            }

            isClickable = true
            isFocusable = true
        }

        val cancelParams = LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.WRAP_CONTENT,
            dp(48)
        )

        cancelParams.setMargins(0, dp(18), dp(10), 0)

        val signOutParams = LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.WRAP_CONTENT,
            dp(48)
        )

        signOutParams.setMargins(0, dp(18), 0, 0)

        buttonRow.addView(cancelButton, cancelParams)
        buttonRow.addView(signOutButton, signOutParams)

        box.addView(title)
        box.addView(message)
        box.addView(buttonRow)

        val dialog = AlertDialog.Builder(this)
            .setView(box)
            .create()

        dialog.setCanceledOnTouchOutside(true)

        dialog.setOnShowListener {

            dialog.window?.setBackgroundDrawableResource(
                android.R.color.transparent
            )

            dialog.window?.setLayout(
                resources.displayMetrics.widthPixels - dp(40),
                LinearLayout.LayoutParams.WRAP_CONTENT
            )
        }

        cancelButton.setOnClickListener {
            dialog.dismiss()
        }

        signOutButton.setOnClickListener {

            dialog.dismiss()

            FirebaseRepository.auth.signOut()

            startActivity(
                Intent(this, LoginActivity::class.java)
            )

            finishAffinity()
        }

        dialog.show()
    }

    // --------------------------------------------------
    // FOOD BANK DATA
    // --------------------------------------------------

    private fun loadFoodBanks() {

        if (banksLoading || banksLoaded) return

        banksLoading = true

        FirebaseRepository.loadFoodBanks { result, error ->

            banksLoading = false
            banksLoaded = true
            banks = result
            bankLoadError = error

            if (isFinishing || isDestroyed) return@loadFoodBanks

            when (nav.selectedItemId) {
                R.id.nav_locator -> showLocator()
                R.id.nav_urgent -> showUrgentNeeds()
            }
        }
    }

    private fun retryFoodBanks() {

        banksLoaded = false
        banksLoading = false
        bankLoadError = null
        banks = emptyList()

        when (nav.selectedItemId) {
            R.id.nav_locator -> showLocator()
            R.id.nav_urgent -> showUrgentNeeds()
        }

        loadFoodBanks()
    }

    // --------------------------------------------------
    // GENERAL UI HELPERS
    // --------------------------------------------------

    private fun heading(title: String, subtitle: String) {

        content.removeAllViews()
        toolbar.title = "🌱 NourishLink"

        val container = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(8), dp(12), dp(8), dp(12))
        }

        val titleView = TextView(this).apply {
            text = title
            textSize = 23f
            setTextColor(getColor(R.color.primary_green))
            setTypeface(null, android.graphics.Typeface.BOLD)
        }

        val subtitleView = TextView(this).apply {
            text = subtitle
            textSize = 14f
            setTextColor(getColor(R.color.text_gray))
            setPadding(0, dp(6), 0, dp(4))
            setLineSpacing(dp(3).toFloat(), 1f)
        }

        container.addView(titleView)
        container.addView(subtitleView)

        content.addView(container)
    }

    private fun messageCard(
        title: String,
        message: String
    ): MaterialCardView {

        val card = MaterialCardView(this).apply {
            radius = dp(20).toFloat()
            cardElevation = dp(1).toFloat()
            strokeWidth = dp(1)
            strokeColor = getColor(R.color.border_light)
            setCardBackgroundColor(getColor(R.color.white))
        }

        val inner = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(20), dp(22), dp(20), dp(22))
        }

        val titleView = TextView(this).apply {
            text = title
            textSize = 17f
            setTextColor(getColor(R.color.primary_green))
            setTypeface(null, android.graphics.Typeface.BOLD)
        }

        val messageView = TextView(this).apply {
            text = message
            textSize = 14f
            setTextColor(getColor(R.color.text_gray))
            setPadding(0, dp(8), 0, 0)
            gravity = Gravity.CENTER_VERTICAL
            setLineSpacing(dp(4).toFloat(), 1f)
        }

        inner.addView(titleView)
        inner.addView(messageView)
        card.addView(inner)

        val params = LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT,
            LinearLayout.LayoutParams.WRAP_CONTENT
        )

        params.setMargins(dp(8), dp(12), dp(8), dp(12))
        card.layoutParams = params

        return card
    }

    private fun actionButton(
        label: String,
        onClick: () -> Unit
    ): MaterialButton {

        return MaterialButton(this).apply {
            text = label
            isAllCaps = false
            textSize = 14f
            setTypeface(null, android.graphics.Typeface.BOLD)
            setTextColor(getColor(R.color.white))
            backgroundTintList = ColorStateList.valueOf(
                getColor(R.color.primary_green)
            )
            cornerRadius = dp(15)
            setOnClickListener { onClick() }
        }
    }

    private fun createRecyclerView(): RecyclerView {

        return RecyclerView(this).apply {
            layoutManager = LinearLayoutManager(this@MainActivity)
            clipToPadding = false
            setPadding(0, dp(4), 0, dp(12))
        }
    }

    // --------------------------------------------------
    // FOOD BANK LOCATOR
    // --------------------------------------------------

    private fun showLocator(): Boolean {

        heading(
            "Find food support",
            "Discover community food banks, explore their needs and find ways to help."
        )

        if (!banksLoaded) {

            content.addView(
                messageCard(
                    "Finding food banks",
                    "Please wait while NourishLink loads available food-bank listings."
                )
            )

            loadFoodBanks()
            return true
        }

        if (bankLoadError != null) {

            content.addView(
                messageCard(
                    "Couldn't load food banks",
                    bankLoadError ?: "Please try again."
                )
            )

            val retry = actionButton("Try again") {
                retryFoodBanks()
            }

            val params = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                dp(52)
            )

            params.setMargins(dp(12), dp(8), dp(12), dp(12))
            content.addView(retry, params)

            return true
        }

        if (banks.isEmpty()) {

            content.addView(
                messageCard(
                    "No food banks yet",
                    "Food-bank listings will appear here once they have been added to the NourishLink Firestore database."
                )
            )

            return true
        }

        val list = createRecyclerView()

        list.adapter = FoodBankAdapter(
            banks,
            { bank -> openCall(bank) },
            { bank -> openDirections(bank) },
            { bank -> showDonationForm(bank) }
        )

        content.addView(
            list,
            LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                0,
                1f
            )
        )

        return true
    }

    private fun openCall(bank: FoodBankItem) {

        if (bank.phone.isBlank()) {
            Toast.makeText(
                this,
                "No phone number listed.",
                Toast.LENGTH_SHORT
            ).show()

            return
        }

        try {
            startActivity(
                Intent(
                    Intent.ACTION_DIAL,
                    Uri.parse("tel:${bank.phone}")
                )
            )
        } catch (_: Exception) {
            Toast.makeText(
                this,
                "Unable to open the phone app.",
                Toast.LENGTH_SHORT
            ).show()
        }
    }

    private fun openDirections(bank: FoodBankItem) {

        val location = "${bank.name} ${bank.address}"

        val uri = Uri.parse(
            "geo:0,0?q=${Uri.encode(location)}"
        )

        try {
            startActivity(Intent(Intent.ACTION_VIEW, uri))
        } catch (_: Exception) {
            Toast.makeText(
                this,
                "No maps app is available.",
                Toast.LENGTH_SHORT
            ).show()
        }
    }

    // --------------------------------------------------
    // DONATION TRACKER
    // --------------------------------------------------

    private fun showDonations(): Boolean {

        heading(
            "Your donations",
            "Keep track of the food you have pledged and follow its progress."
        )

        if (guestMode) {

            content.addView(
                messageCard(
                    "Your donation journey starts here",
                    "Create an account or sign in as a donor to pledge food and track your donations."
                )
            )

            return true
        }

        val list = createRecyclerView()

        content.addView(
            list,
            LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                0,
                1f
            )
        )

        val emptyState = messageCard(
            "Your donation journey starts here",
            "When you pledge food to a community food bank, your donations and their progress will appear here."
        )

        emptyState.visibility = View.GONE
        content.addView(emptyState)

        val submitButton = actionButton(
            "＋  Pledge a food donation"
        ) {
            showBankPicker()
        }

        val buttonParams = LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT,
            dp(54)
        )

        buttonParams.setMargins(dp(8), dp(8), dp(8), dp(12))
        content.addView(submitButton, buttonParams)

        FirebaseRepository.loadDonations { result, error ->

            if (isFinishing || isDestroyed ||
                nav.selectedItemId != R.id.nav_donations
            ) {
                return@loadDonations
            }

            if (error != null) {

                list.visibility = View.GONE
                emptyState.visibility = View.GONE

                content.addView(
                    messageCard(
                        "Couldn't load your donations",
                        error
                    ),
                    content.indexOfChild(submitButton)
                )

                val retry = actionButton("Try again") {
                    showDonations()
                }

                val retryParams = LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT,
                    dp(52)
                )

                retryParams.setMargins(dp(8), dp(4), dp(8), dp(8))

                content.addView(
                    retry,
                    content.indexOfChild(submitButton),
                    retryParams
                )

                return@loadDonations
            }

            if (result.isEmpty()) {

                list.visibility = View.GONE
                emptyState.visibility = View.VISIBLE

            } else {

                emptyState.visibility = View.GONE
                list.visibility = View.VISIBLE

                list.adapter = DonationAdapter(
                    result,
                    true
                ) { donation ->

                    FirebaseRepository.advanceDonation(donation) { success, message ->

                        if (!isFinishing && !isDestroyed) {

                            Toast.makeText(
                                this,
                                message,
                                Toast.LENGTH_LONG
                            ).show()

                            if (success &&
                                nav.selectedItemId == R.id.nav_donations
                            ) {
                                showDonations()
                            }
                        }
                    }
                }
            }
        }

        return true
    }

    // --------------------------------------------------
    // FOOD BANK DESTINATION SELECTION
    // --------------------------------------------------

    private fun showBankPicker() {

        if (guestMode ||
            FirebaseRepository.auth.currentUser == null
        ) {
            Toast.makeText(
                this,
                "Please sign in with a donor account to donate.",
                Toast.LENGTH_LONG
            ).show()

            return
        }

        if (!banksLoaded) {

            Toast.makeText(
                this,
                "Food banks are still loading. Please try again shortly.",
                Toast.LENGTH_SHORT
            ).show()

            loadFoodBanks()
            return
        }

        if (bankLoadError != null) {

            AlertDialog.Builder(this)
                .setTitle("Food banks unavailable")
                .setMessage(bankLoadError ?: "Please try again.")
                .setNegativeButton("Cancel", null)
                .setPositiveButton("Retry") { _, _ ->
                    retryFoodBanks()
                }
                .show()

            return
        }

        if (banks.isEmpty()) {

            Toast.makeText(
                this,
                "There are currently no food banks available.",
                Toast.LENGTH_LONG
            ).show()

            return
        }

        val bankNames = banks.map { bank ->
            bank.name.ifBlank { "Food bank" }
        }.toTypedArray()

        AlertDialog.Builder(this)
            .setTitle("Choose a food bank")
            .setItems(bankNames) { _, position ->
                showDonationForm(banks[position])
            }
            .setNegativeButton("Cancel", null)
            .show()
    }

    // --------------------------------------------------
    // URGENT FOOD NEEDS
    // --------------------------------------------------

    private fun showUrgentNeeds(): Boolean {

        heading(
            "Urgent food needs",
            "See which food items community food banks currently need."
        )

        if (!banksLoaded) {

            content.addView(
                messageCard(
                    "Loading current needs",
                    "NourishLink is retrieving food-bank requirements."
                )
            )

            loadFoodBanks()
            return true
        }

        if (bankLoadError != null) {

            content.addView(
                messageCard(
                    "Unable to load urgent needs",
                    bankLoadError ?: "Please try again."
                )
            )

            val retry = actionButton("Try again") {
                retryFoodBanks()
            }

            val params = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                dp(52)
            )

            params.setMargins(dp(8), dp(8), dp(8), dp(12))
            content.addView(retry, params)

            return true
        }

        val banksWithNeeds = banks.filter {
            it.urgentNeeds.isNotEmpty()
        }

        if (banksWithNeeds.isEmpty()) {

            content.addView(
                messageCard(
                    "No urgent needs listed",
                    "There are no current food requirements listed by the available food banks. Check again later for updates."
                )
            )

            return true
        }

        val scrollView = ScrollView(this).apply {
            isFillViewport = true
            clipToPadding = false
        }

        val cardsContainer = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
        }

        scrollView.addView(cardsContainer)

        content.addView(
            scrollView,
            LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                0,
                1f
            )
        )

        banksWithNeeds.forEach { bank ->

            val card = MaterialCardView(this).apply {
                radius = dp(20).toFloat()
                cardElevation = dp(2).toFloat()
                strokeWidth = dp(1)
                strokeColor = getColor(R.color.border_light)
                setCardBackgroundColor(getColor(R.color.white))
            }

            val inner = LinearLayout(this).apply {
                orientation = LinearLayout.VERTICAL
                setPadding(dp(18), dp(18), dp(18), dp(18))
            }

            val label = TextView(this).apply {
                text = "CURRENTLY NEEDED"
                textSize = 11f
                setTextColor(getColor(R.color.urgent_red))
                setTypeface(null, android.graphics.Typeface.BOLD)
            }

            val bankName = TextView(this).apply {
                text = bank.name
                textSize = 18f
                setTextColor(getColor(R.color.primary_green))
                setTypeface(null, android.graphics.Typeface.BOLD)
                setPadding(0, dp(9), 0, dp(5))
            }

            val address = TextView(this).apply {
                text = bank.address
                textSize = 13f
                setTextColor(getColor(R.color.text_gray))
            }

            val needs = TextView(this).apply {
                text = bank.urgentNeeds.joinToString(
                    separator = "\n"
                ) { "•  $it" }

                textSize = 14f
                setTextColor(getColor(R.color.text_dark))
                setPadding(dp(12), dp(12), dp(12), dp(12))
                setBackgroundColor(
                    Color.rgb(255, 243, 232)
                )
                setLineSpacing(dp(5).toFloat(), 1f)
            }

            val donateButton = actionButton(
                "Donate to this food bank"
            ) {
                showDonationForm(bank)
            }

            inner.addView(label)
            inner.addView(bankName)
            inner.addView(address)

            val needsParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            )

            needsParams.setMargins(0, dp(14), 0, dp(14))

            inner.addView(needs, needsParams)
            inner.addView(donateButton)

            card.addView(inner)

            val cardParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            )

            cardParams.setMargins(
                dp(8),
                dp(8),
                dp(8),
                dp(10)
            )

            cardsContainer.addView(card, cardParams)
        }

        return true
    }

    // --------------------------------------------------
    // IMPACT DASHBOARD
    // --------------------------------------------------

    private fun showImpact(): Boolean {

        heading(
            "Your impact",
            "Every food donation is an opportunity to support a community."
        )

        if (guestMode) {

            content.addView(
                messageCard(
                    "Your impact starts here",
                    "Sign in to see your completed food donations and track your contribution to NourishLink."
                )
            )

            return true
        }

        content.addView(
            messageCard(
                "Calculating your impact",
                "Retrieving your completed donation records..."
            )
        )

        FirebaseRepository.loadImpact { delivered, _, error ->

            if (isFinishing || isDestroyed ||
                nav.selectedItemId != R.id.nav_impact
            ) {
                return@loadImpact
            }

            content.removeAllViews()

            if (error != null) {

                content.addView(
                    messageCard(
                        "Impact unavailable",
                        error
                    )
                )

                return@loadImpact
            }

            val card = MaterialCardView(this).apply {
                radius = dp(24).toFloat()
                cardElevation = dp(2).toFloat()
                strokeWidth = dp(1)
                strokeColor = getColor(R.color.border_light)
                setCardBackgroundColor(getColor(R.color.white))
            }

            val inner = LinearLayout(this).apply {
                orientation = LinearLayout.VERTICAL
                gravity = Gravity.CENTER
                setPadding(dp(24), dp(40), dp(24), dp(40))
            }

            val leaf = TextView(this).apply {
                text = "🌱"
                textSize = 38f
                gravity = Gravity.CENTER
            }

            val number = TextView(this).apply {
                text = delivered.toString()
                textSize = 52f
                setTextColor(getColor(R.color.primary_green))
                setTypeface(null, android.graphics.Typeface.BOLD)
                gravity = Gravity.CENTER
                setPadding(0, dp(12), 0, dp(4))
            }

            val label = TextView(this).apply {
                text = "Donations delivered"
                textSize = 17f
                setTextColor(getColor(R.color.primary_green))
                setTypeface(null, android.graphics.Typeface.BOLD)
                gravity = Gravity.CENTER
            }

            val description = TextView(this).apply {
                text = "Your completed donations help connect surplus food with communities that need support."
                textSize = 14f
                setTextColor(getColor(R.color.text_gray))
                gravity = Gravity.CENTER
                setPadding(0, dp(16), 0, 0)
                setLineSpacing(dp(4).toFloat(), 1f)
            }

            inner.addView(leaf)
            inner.addView(number)
            inner.addView(label)
            inner.addView(description)

            card.addView(inner)

            val params = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            )

            params.setMargins(dp(8), dp(20), dp(8), dp(12))

            content.addView(card, params)

            content.addView(
                messageCard(
                    "Small actions matter",
                    "Thank you for being part of NourishLink and helping make food sharing possible."
                )
            )
        }

        return true
    }

    // --------------------------------------------------
    // DONATION FORM
    // --------------------------------------------------

    private fun showDonationForm(bank: FoodBankItem) {

        if (guestMode ||
            FirebaseRepository.auth.currentUser == null
        ) {
            Toast.makeText(
                this,
                "Please create an account or sign in to donate.",
                Toast.LENGTH_LONG
            ).show()

            return
        }

        val forestGreen = Color.parseColor("#183B35")
        val ivory = Color.parseColor("#F5F1E8")
        val sage = Color.parseColor("#64756B")
        val hintGrey = Color.parseColor("#89948C")
        val border = Color.parseColor("#D6DDD5")

        // Entire custom form background
        val box = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(22), dp(24), dp(22), dp(22))

            background = GradientDrawable().apply {
                setColor(ivory)
                cornerRadius = dp(22).toFloat()
            }
        }

        // Form heading
        val formTitle = TextView(this).apply {
            text = "Pledge a donation"
            textSize = 22f
            setTextColor(forestGreen)
            setTypeface(null, android.graphics.Typeface.BOLD)
        }

        // Destination heading
        val destinationLabel = TextView(this).apply {
            text = "YOUR SELECTED DESTINATION"
            textSize = 11f
            setTextColor(sage)
            setTypeface(null, android.graphics.Typeface.BOLD)
            setPadding(0, dp(18), 0, dp(5))
        }

        // Selected food bank
        val destinationName = TextView(this).apply {
            text = bank.name
            textSize = 15f
            setTextColor(forestGreen)
            setTypeface(null, android.graphics.Typeface.BOLD)
            setPadding(0, 0, 0, dp(18))
        }

        // Reusable input styling
        fun styleInput(
            editText: EditText,
            minHeight: Int
        ) {
            editText.apply {
                setTextColor(forestGreen)
                setHintTextColor(hintGrey)
                textSize = 14f
                setPadding(dp(14), dp(12), dp(14), dp(12))

                background = GradientDrawable().apply {
                    setColor(Color.WHITE)
                    cornerRadius = dp(12).toFloat()
                    setStroke(dp(1), border)
                }

                this.minHeight = dp(minHeight)
            }
        }

        // Food item field
        val foodItemInput = EditText(this).apply {
            hint = "Food item (e.g. maize flour)"
            maxLines = 1
        }

        styleInput(foodItemInput, 52)

        // Quantity field
        val quantityInput = EditText(this).apply {
            hint = "Quantity (e.g. 10 kg)"
            maxLines = 1
        }

        styleInput(quantityInput, 52)

        // Additional details field
        val descriptionInput = EditText(this).apply {
            hint = "Additional details (optional)"
            minLines = 3
            maxLines = 4
            gravity = Gravity.TOP
        }

        styleInput(descriptionInput, 90)

        // Add an input field with spacing
        fun addInput(view: View, topMargin: Int) {
            val params = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            )

            params.setMargins(0, dp(topMargin), 0, 0)
            box.addView(view, params)
        }

        // Add all form content
        box.addView(formTitle)
        box.addView(destinationLabel)
        box.addView(destinationName)

        addInput(foodItemInput, 0)
        addInput(quantityInput, 12)
        addInput(descriptionInput, 12)

        // Button row
        val buttonRow = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.END
        }

        // Cancel button
        val cancelButton = TextView(this).apply {
            text = "Cancel"
            textSize = 14f
            gravity = Gravity.CENTER
            setTypeface(null, android.graphics.Typeface.BOLD)
            setTextColor(forestGreen)
            setPadding(dp(20), dp(13), dp(20), dp(13))

            background = GradientDrawable().apply {
                setColor(Color.WHITE)
                cornerRadius = dp(13).toFloat()
                setStroke(dp(1), forestGreen)
            }

            isClickable = true
            isFocusable = true
        }

        // Submit button
        val submitButton = TextView(this).apply {
            text = "Submit"
            textSize = 14f
            gravity = Gravity.CENTER
            setTypeface(null, android.graphics.Typeface.BOLD)
            setTextColor(Color.WHITE)
            setPadding(dp(22), dp(13), dp(22), dp(13))

            background = GradientDrawable().apply {
                setColor(forestGreen)
                cornerRadius = dp(13).toFloat()
            }

            isClickable = true
            isFocusable = true
        }

        val cancelParams = LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.WRAP_CONTENT,
            dp(48)
        )

        cancelParams.setMargins(0, dp(20), dp(10), 0)

        val submitParams = LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.WRAP_CONTENT,
            dp(48)
        )

        submitParams.setMargins(0, dp(20), 0, 0)

        buttonRow.addView(cancelButton, cancelParams)
        buttonRow.addView(submitButton, submitParams)

        box.addView(buttonRow)

        // Create dialog with no default title or button panels
        val dialog = AlertDialog.Builder(this)
            .setView(box)
            .create()

        dialog.setCanceledOnTouchOutside(true)

        dialog.setOnShowListener {

            // Remove the default grey dialog background
            dialog.window?.setBackgroundDrawableResource(
                android.R.color.transparent
            )

            // Set dialog width with comfortable side margins
            dialog.window?.setLayout(
                resources.displayMetrics.widthPixels - dp(40),
                LinearLayout.LayoutParams.WRAP_CONTENT
            )
        }

        // Cancel action
        cancelButton.setOnClickListener {
            dialog.dismiss()
        }

        // Submit action
        submitButton.setOnClickListener {

            if (foodItemInput.text.isBlank() ||
                quantityInput.text.isBlank()
            ) {
                Toast.makeText(
                    this,
                    "Enter the food item and quantity.",
                    Toast.LENGTH_SHORT
                ).show()

                return@setOnClickListener
            }

            submitButton.isEnabled = false
            submitButton.alpha = 0.6f

            FirebaseRepository.createDonation(
                foodItemInput.text.toString().trim(),
                quantityInput.text.toString().trim(),
                descriptionInput.text.toString().trim(),
                bank
            ) { success, message ->

                if (!isFinishing && !isDestroyed) {

                    Toast.makeText(
                        this,
                        message,
                        Toast.LENGTH_LONG
                    ).show()

                    if (success) {

                        if (dialog.isShowing) {
                            dialog.dismiss()
                        }

                        nav.selectedItemId = R.id.nav_donations

                    } else if (dialog.isShowing) {

                        submitButton.isEnabled = true
                        submitButton.alpha = 1f
                    }
                }
            }
        }

        dialog.show()
    }
}
