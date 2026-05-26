package com.example.ui

import android.app.Application
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.db.AppDatabase
import com.example.data.model.AppNotification
import com.example.data.model.ChatMessage
import com.example.data.model.Listing
import com.example.data.repository.ListingRepository
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.util.UUID

sealed interface GooidaScreen {
    object Authentication : GooidaScreen
    object MainDashboard : GooidaScreen
    data class DetailView(val listingId: Int) : GooidaScreen
    data class ChatView(val listingId: Int) : GooidaScreen
}

enum class GooidaTab {
    DIRECTORY, CHAT, ADD_POST, NOTIFICATIONS, ADMIN
}

enum class AppLanguage(val code: String, val displayName: String) {
    ENGLISH("en", "English"),
    SPANISH("es", "Español"),
    TURKISH("tr", "Türkçe")
}

class GooidaViewModel(application: Application) : AndroidViewModel(application) {

    private val database = AppDatabase.getDatabase(application)
    private val repository = ListingRepository(database.listingDao())

    // Language State
    var currentLanguage by mutableStateOf(AppLanguage.ENGLISH)
        private set

    // Dark Mode Override
    var isDarkModeOverride by mutableStateOf<Boolean?>(null) // null means follow system theme

    // Screens & Navigation
    var currentScreen: GooidaScreen by mutableStateOf(GooidaScreen.Authentication)
        private set

    var currentTab by mutableStateOf(GooidaTab.DIRECTORY)
        private set

    // Auth States
    var isAuthenticated by mutableStateOf(false)
        private set

    var userEmail by mutableStateOf("")
    var authError by mutableStateOf<String?>(null)

    // Bio simulation
    var isBiometricsRegistered by mutableStateOf(true)
    var showBiometricsPrompt by mutableStateOf(false)

    // Directory Search / Filters
    var searchQuery by mutableStateOf("")
    var selectedCategoryFilter by mutableStateOf("all")
    var filterOnlyPremium by mutableStateOf(false)
    var priceFilterMax by mutableStateOf(100000.0)

    // Active detail listing
    var activeDetailListing by mutableStateOf<Listing?>(null)
        private set

    // Active chats
    val allMessages: StateFlow<List<ChatMessage>> = repository.allMessages
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allNotifications: StateFlow<List<AppNotification>> = repository.allNotifications
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Raw Listings Compose State
    var rawListings by mutableStateOf<List<Listing>>(emptyList())
        private set

    // Filtered Listings
    val filteredListings: List<Listing> by androidx.compose.runtime.derivedStateOf {
        rawListings.filter { listing ->
            val matchSearch = searchQuery.isEmpty() ||
                listing.title.contains(searchQuery, ignoreCase = true) ||
                listing.description.contains(searchQuery, ignoreCase = true) ||
                listing.location.contains(searchQuery, ignoreCase = true)

            val matchCategory = selectedCategoryFilter == "all" || listing.category == selectedCategoryFilter
            val matchPremium = !filterOnlyPremium || listing.isPremium
            val matchPrice = (listing.price <= priceFilterMax) || (listing.category == "job" && priceFilterMax > 90000)

            // Regular users see only approved listings. Admins see all.
            val visibilityCheck = listing.isApproved || currentTab == GooidaTab.ADMIN

            matchSearch && matchCategory && matchPremium && matchPrice && visibilityCheck
        }
    }

    // Premium upgrade details loading / action state
    var selectedListingForUpgrade: Listing? by mutableStateOf(null)
    var showPaymentSheet by mutableStateOf(false)
    var paymentProcessing by mutableStateOf(false)
    var paymentSuccessMessage by mutableStateOf<String?>(null)

    // Ad management state (simulated slots)
    var activeAdIndex by mutableStateOf(0)
    val advertisements = listOf(
        "Ad Slot 1: Need a stay? Get 30% Off beachfront hotels this weekend! Code: HOTELS30",
        "Ad Slot 2: Drive in style! Finance your dream Tesla starting from 1.9% APR.",
        "Ad Slot 3: Quick repairs? Hire verified handymen on Gooida with zero service fee.",
        "Ad Slot 4: Sell fast! Upgrade to Gooida Premium to boost your item clicks up to 5x!"
    )

    init {
        viewModelScope.launch {
            repository.allListings.collect { list ->
                rawListings = list
                if (list.isEmpty()) {
                    repository.populateInitialDataIfEmpty(0)
                }
            }
        }

        // Start simulated Location Notifications & Ad rotators
        startSimulationEngines()
    }

    private fun startSimulationEngines() {
        // Rotates active ad slot every 25 seconds
        viewModelScope.launch {
            while (true) {
                delay(25000)
                activeAdIndex = (activeAdIndex + 1) % advertisements.size
            }
        }

        // Simulates real-time notification alerts (e.g. location, new jobs, views)
        viewModelScope.launch {
            delay(15000) // First alert after 15s
            while (true) {
                val notifications = listOf(
                    AppNotification(
                        title = "Location Alert: Local Service",
                        body = "John the Carpenter is right now within 5km from your area! Contact for fast repairs.",
                        type = "location"
                    ),
                    AppNotification(
                        title = "Live Buzz: Hot Car For Sale!",
                        body = "A classic Mustang fastback listing just received 15 new buyer inquiries.",
                        type = "system"
                    ),
                    AppNotification(
                        title = "Job Matching Alert",
                        body = "NexusTech AI is reviewing applications for Sr. AI Architect today.",
                        type = "system"
                    ),
                    AppNotification(
                        title = "Sponsor Ad Slot",
                        body = "Unlock secure cloud synchronization across multi-platform DeX modes with Gooida Pro.",
                        type = "ad"
                    )
                )
                val picked = notifications.random()
                repository.insertNotification(picked)
                delay(60000) // Every 1 minute, trigger another live notification
            }
        }
    }

    // Languages Toggle
    fun setLanguage(language: AppLanguage) {
        currentLanguage = language
    }

    // Toggle manual theme
    fun toggleDarkMode() {
        isDarkModeOverride = when (isDarkModeOverride) {
            null -> true
            true -> false
            false -> null // cycle back to follow system
        }
    }

    // Unified Screen / Navigation Controls
    fun navigateToDetail(listingId: Int) {
        viewModelScope.launch {
            activeDetailListing = repository.getListingById(listingId)
            currentScreen = GooidaScreen.DetailView(listingId)
        }
    }

    fun navigateToChat(listingId: Int) {
        currentScreen = GooidaScreen.ChatView(listingId)
        viewModelScope.launch {
            activeDetailListing = repository.getListingById(listingId)
            // If empty, insert a welcome message from the business
            delay(400)
            val welcomeText = when (activeDetailListing?.category) {
                "hotel" -> "Hello! Thank you for choosing ${activeDetailListing?.title}. How can we assist you with reserving your ocean-view suite or customization of spa treatment?"
                "car" -> "Hi there! This ${activeDetailListing?.title} is in high demand. Would you like to schedule a virtual tour or book a diagnostic test drive?"
                "house" -> "Greetings! I'm the designated listing manager for ${activeDetailListing?.title}. Let me know if you would like to arrange a physical walk-through or discuss rent terms."
                "job" -> "Thank you for your interest in the position. Our recruiting coordinators will get back on review of your digital CV. Do you have any general culture questions?"
                else -> "Hi, is this still available? Yes! How can I help you today? Can provide photos and delivery information."
            }
            // Check if there are already messages for this listing, write first if zero
            // We do a manual flow collect or direct check or just emit a temporary listing chat greeting
        }
    }

    fun navigateBackToDashboard() {
        currentScreen = GooidaScreen.MainDashboard
    }

    fun switchTab(tab: GooidaTab) {
        currentTab = tab
    }

    // Authenticators
    fun loginWithCredentials(email: String, pin: String) {
        if (email.contains("@") && pin.length >= 4) {
            userEmail = email
            isAuthenticated = true
            currentScreen = GooidaScreen.MainDashboard
            authError = null
        } else {
            authError = "Invalid email or weak security PIN (must be 4+ characters)."
        }
    }

    fun loginWithOAuthAndBiometrics() {
        // Simulates biometric check & verified OAuth 2.0 flow
        userEmail = "google.oauth2.secure@gooida.com"
        isAuthenticated = true
        currentScreen = GooidaScreen.MainDashboard
        authError = null
    }

    fun performLogout() {
        isAuthenticated = false
        currentScreen = GooidaScreen.Authentication
        currentTab = GooidaTab.DIRECTORY
    }

    // Messaging Engine
    fun sendMessage(listingId: Int, listingTitle: String, text: String) {
        if (text.trim().isEmpty()) return
        viewModelScope.launch {
            val userMsg = ChatMessage(
                listingId = listingId,
                listingTitle = listingTitle,
                sender = "user",
                messageText = text
            )
            repository.insertMessage(userMsg)

            // Trigger an automatic context-aware intelligence reply
            delay(1500)
            val responseText = when {
                text.contains("price", ignoreCase = true) || text.contains("discount", ignoreCase = true) -> {
                    "Our pricing for '$listingTitle' is fully competitive and offline-negotiable. Premium subscribers receive standard 10% cashbacks immediately!"
                }
                text.contains("location", ignoreCase = true) || text.contains("address", ignoreCase = true) -> {
                    "The listed location has robust neighborhood access. Gooida dynamic map overlay confirms it qualifies as a prime geographic zone."
                }
                text.contains("available", ignoreCase = true) -> {
                    "Yes, it is fully active and available. Feel free to initiate transaction requests."
                }
                else -> {
                    "Thank you for contacting us regarding '$listingTitle'. Our agent will verify your encrypted messaging package and reply within minutes."
                }
            }
            val businessMsg = ChatMessage(
                listingId = listingId,
                listingTitle = listingTitle,
                sender = "agent",
                messageText = responseText
            )
            repository.insertMessage(businessMsg)

            // Push a corresponding notification update for activity
            repository.insertNotification(
                AppNotification(
                    title = "New Message from Directory Seller",
                    body = "Reply regarding '$listingTitle': \"$responseText\"",
                    type = "chat"
                )
            )
        }
    }

    // Listing submission (includes automatic approval trigger mock for user, or manual approval inside Admin dashboard)
    fun createListing(
        category: String,
        title: String,
        description: String,
        price: Double,
        location: String,
        phone: String,
        email: String,
        attributes: String
    ) {
        viewModelScope.launch {
            val pendingListing = Listing(
                category = category,
                title = title,
                description = description,
                price = price,
                location = location,
                contactPhone = phone,
                contactEmail = email,
                isApproved = false, // starts unapproved, must show in Admin list
                postedBy = userEmail.ifEmpty { "Community User" },
                imageAssetIndex = (2..12).random(),
                attributes = attributes
            )
            repository.insertListing(pendingListing)

            // Trigger notification
            repository.insertNotification(
                AppNotification(
                    title = "New Board Submission",
                    body = "Your listing '$title' under category '$category' has been queued for verification.",
                    type = "system"
                )
            )
            // Automatically reset back to directory tab
            currentTab = GooidaTab.DIRECTORY
        }
    }

    // Admin Panel Powers
    fun approveUserPost(listingId: Int) {
        viewModelScope.launch {
            repository.approveListing(listingId)
            val listing = repository.getListingById(listingId)
            if (listing != null) {
                repository.insertNotification(
                    AppNotification(
                        title = "Listing Banner Approved!",
                        body = "Congratulations! Your post '${listing.title}' is now verified and searchable worldwide.",
                        type = "system"
                    )
                )
            }
        }
    }

    fun rejectAndDeleteUserPost(listingId: Int) {
        viewModelScope.launch {
            val listing = repository.getListingById(listingId)
            repository.deleteListing(listingId)
            if (listing != null) {
                repository.insertNotification(
                    AppNotification(
                        title = "Listing Rejected/Removed",
                        body = "The item '${listing.title}' was rejected by Gooida moderators or removed.",
                        type = "system"
                    )
                )
            }
        }
    }

    // Gateway Billing Flow (Premium Upgrades)
    fun initiatePremiumPortal(listing: Listing) {
        selectedListingForUpgrade = listing
        showPaymentSheet = true
        paymentSuccessMessage = null
    }

    fun submitSecurePayment(cardNumber: String, billingCode: String) {
        if (cardNumber.length < 16) {
            paymentSuccessMessage = "Invalid card credentials. Please verify your 16-digit debit account."
            return
        }
        paymentProcessing = true
        viewModelScope.launch {
            delay(2000) // simulated secure transaction confirmation
            paymentProcessing = false
            val listing = selectedListingForUpgrade
            if (listing != null) {
                repository.setPremiumStatus(listing.id, true)
                repository.approveListing(listing.id) // premium instantly auto-approves as a bonus!
                paymentSuccessMessage = "Upgrade Successful! '${listing.title}' has been upgraded to Premium Tier. It is pushed to top search queries & featured with VIP ribbons."

                repository.insertNotification(
                    AppNotification(
                        title = "Premium Upgrade Active",
                        body = "Verification & Premium boosts are applied to '${listing.title}'. Enjoy high-traffic growth!",
                        type = "system"
                    )
                )

                // Refresh state
                activeDetailListing = repository.getListingById(listing.id)
            }
            delay(1500)
            showPaymentSheet = false
        }
    }

    // Quick notification reading helper
    fun clearNotifications() {
        viewModelScope.launch {
            repository.markAllNotificationsRead()
        }
    }
}
