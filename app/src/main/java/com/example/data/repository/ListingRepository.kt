package com.example.data.repository

import com.example.data.db.ListingDao
import com.example.data.model.Listing
import com.example.data.model.ChatMessage
import com.example.data.model.AppNotification
import kotlinx.coroutines.flow.Flow

class ListingRepository(private val listingDao: ListingDao) {

    val allListings: Flow<List<Listing>> = listingDao.getAllListings()
    val allMessages: Flow<List<ChatMessage>> = listingDao.getAllMessages()
    val allNotifications: Flow<List<AppNotification>> = listingDao.getAllNotifications()

    fun getMessagesForListing(listingId: Int): Flow<List<ChatMessage>> {
        return listingDao.getMessagesForListing(listingId)
    }

    suspend fun getListingById(id: Int): Listing? {
        return listingDao.getListingById(id)
    }

    suspend fun insertListing(listing: Listing): Long {
        return listingDao.insertListing(listing)
    }

    suspend fun updateListing(listing: Listing) {
        listingDao.updateListing(listing)
    }

    suspend fun deleteListing(id: Int) {
        listingDao.deleteListingById(id)
    }

    suspend fun approveListing(id: Int) {
        listingDao.approveListing(id)
    }

    suspend fun setPremiumStatus(id: Int, isPremium: Boolean) {
        listingDao.setPremiumStatus(id, isPremium)
    }

    suspend fun insertMessage(message: ChatMessage): Long {
        return listingDao.insertMessage(message)
    }

    suspend fun insertNotification(notification: AppNotification): Long {
        return listingDao.insertNotification(notification)
    }

    suspend fun markAllNotificationsRead() {
        listingDao.markAllNotificationsRead()
    }

    // Prepopulate standard listings with high-quality descriptions and details
    suspend fun populateInitialDataIfEmpty(currentCount: Int) = kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.IO) {
        if (currentCount > 0) return@withContext

        val initialListings = listOf(
            // Hotels
            Listing(
                category = "hotel",
                title = "The Grand Horizon Resort",
                description = "Luxury 5-star ocean-view suites featuring top-tier private infinity pools, world-class spa facilities, and fine dining. Located at the heart of the business and entertainment strip.",
                price = 350.0,
                currency = "$",
                location = "Seaside Boulevard, Sector 4",
                contactPhone = "+1 555-0101",
                contactEmail = "booking@grandhorizon.com",
                rating = 4.9f,
                isPremium = true,
                isApproved = true,
                postedBy = "Hotel Manager",
                imageAssetIndex = 1,
                attributes = "Free WiFi, Pool, Spa, Ocean View, Breakfast Included"
            ),
            Listing(
                category = "hotel",
                title = "Serene Alpine Lodge",
                description = "Charming timber lodge located in the mountains. Perfect for winter skiing or summer hiking. Relax with an indoor fireplace and outdoor natural hot springs.",
                price = 180.0,
                currency = "$",
                location = "Aspen Trail, Peak Ridge",
                contactPhone = "+1 555-0102",
                contactEmail = "serene_alpine@resorts.net",
                rating = 4.7f,
                isPremium = false,
                isApproved = true,
                postedBy = "John Alpine",
                imageAssetIndex = 2,
                attributes = "Fireplace, Ski-In Ski-Out, Hot Springs, Free Parking"
            ),
            // Cars
            Listing(
                category = "car",
                title = "Tesla Model S Plaid",
                description = "Sleek and blisteringly fast electric sedan. 1,020 HP, 0-60 in 1.99s, dual motor AWD. Pristine condition with Full Self-Driving preloaded.",
                price = 78000.0,
                currency = "$",
                location = "Main Auto Plaza, Downtown",
                contactPhone = "+1 555-0201",
                contactEmail = "sales@tesla-plaza.com",
                rating = 4.8f,
                isPremium = true,
                isApproved = true,
                postedBy = "Future Motors Depot",
                imageAssetIndex = 3,
                attributes = "FSD Enabled, AWD, EV, 1020 HP, Red Multi-coat"
            ),
            Listing(
                category = "car",
                title = "Vintage Ford Mustang (1967)",
                description = "Flawlessly restored classic Mustang Fastback. Red on black leather, original V8 engine, manual transmission. A collector's dream in absolute peak performance.",
                price = 55000.0,
                currency = "$",
                location = "Heritage Classics, Outskirts",
                contactPhone = "+1 555-0202",
                contactEmail = "heritage@vintagegarage.com",
                rating = 4.6f,
                isPremium = false,
                isApproved = true,
                postedBy = "ClassicCollector99",
                imageAssetIndex = 4,
                attributes = "V8 Engine, Original Parts, Manual, Red Exterior"
            ),
            // House
            Listing(
                category = "house",
                title = "Ultra-Modern Minimalist Villa",
                description = "Architectural masterpiece with floor-to-ceiling smart glass, smart home automation, solar roof, and spacious patio. Perfect for families looking for high-class security.",
                price = 2200.0,
                currency = "$",
                location = "Hilltop Crest, Westside",
                contactPhone = "+1 555-0301",
                contactEmail = "rental@modernvillas.com",
                rating = 4.9f,
                isPremium = true,
                isApproved = true,
                postedBy = "Elite Real Estate LLC",
                imageAssetIndex = 5,
                attributes = "Smart Home, 4 Bedrooms, 3.5 Baths, Fully Furnished, Solar"
            ),
            Listing(
                category = "house",
                title = "Cozy Downtown Studio Apartment",
                description = "Modern compact studio right near the central subway station. High-speed internet included, laundry in-unit. Excellent for young professionals or students.",
                price = 950.0,
                currency = "$",
                location = "Commerce Street, Downtown",
                contactPhone = "+1 555-0302",
                contactEmail = "realty_group@metrorentals.com",
                rating = 4.2f,
                isPremium = false,
                isApproved = true,
                postedBy = "MetroRentals Ltd.",
                imageAssetIndex = 6,
                attributes = "Studio, 1 Bath, Close to Subway, Laundry In-Unit"
            ),
            // Jobs
            Listing(
                category = "job",
                title = "Senior AI & Machine Learning Architect",
                description = "Join our cutting-edge generative AI scaleup to build massive language model frameworks and scalable intelligence architectures. Deep learning experience required.",
                price = 165000.0,
                currency = "$",
                location = "Silicon District (Hybrid)",
                contactPhone = "+1 555-0401",
                contactEmail = "careers@nexustech.ai",
                rating = 4.7f,
                isPremium = true,
                isApproved = true,
                postedBy = "NexusTech AI",
                imageAssetIndex = 7,
                attributes = "Full-Time, Hybrid, Equity Options, Top Health Benefits"
            ),
            Listing(
                category = "job",
                title = "UI/UX Creative Designer",
                description = "Develop high-fidelity design systems, user journeys, and sleek beautiful interface concepts. Must have highly-polished interactive Figma portfolio.",
                price = 85000.0,
                currency = "$",
                location = "Creative Agency Hub (Remote)",
                contactPhone = "+1 555-0402",
                contactEmail = "design@creativeminds.com",
                rating = 4.5f,
                isPremium = false,
                isApproved = true,
                postedBy = "CreativeMinds Agency",
                imageAssetIndex = 8,
                attributes = "Remote, Full-Time, Flex Hours, Learning Stipend"
            ),
            // Local Services
            Listing(
                category = "service",
                title = "Expert Handyman & Carpentry Services",
                description = "Quick, reliable home repairs, custom furniture crafting, kitchen shelving, and drywall installation. Certified team with 15+ years of active field experience.",
                price = 60.0,
                currency = "$",
                location = "Servicing All Metropolitan Sectors",
                contactPhone = "+1 555-0501",
                contactEmail = "repairs@metroprepairs.com",
                rating = 4.8f,
                isPremium = true,
                isApproved = true,
                postedBy = "MetroRepairs & Sons",
                imageAssetIndex = 9,
                attributes = "Hourly, Licensed, Guaranteed Work, 24/7 Support"
            ),
            // Sell Items
            Listing(
                category = "item",
                title = "iPad Pro M2 12.9\" (128GB, Cellular)",
                description = "Practically brand-new Apple tablet. Liquid Retina XDR screen, ultra-fast M2 chip, excellent battery health. Included cover sleeve and Apple Pencil 2.",
                price = 890.0,
                currency = "$",
                location = "North Ridge Mall Plaza",
                contactPhone = "+1 555-0601",
                contactEmail = "seller_jack@personalmail.com",
                rating = 4.5f,
                isPremium = false,
                isApproved = true,
                postedBy = "Jack S.",
                imageAssetIndex = 10,
                attributes = "M2 Chip, XDR Display, Apple Pencil Included, Mint Condition"
            ),
            // Pending Listing (for Admin approval showcase)
            Listing(
                category = "item",
                title = "Rolex Submariner Date (Pending Review)",
                description = "Oystersteel and yellow gold luxury timekeeper. Beautiful blue dial, brand new box and original papers included. To showcase user-submitted listing workflow.",
                price = 14500.0,
                currency = "$",
                location = "Prestige Watchmakers, Financial District",
                contactPhone = "+1 555-0999",
                contactEmail = "approval@gooida.com",
                rating = 5.0f,
                isPremium = false,
                isApproved = false,
                postedBy = "UserPremium88",
                imageAssetIndex = 11,
                attributes = "Swiss Automatic, Yellow Gold, Box and Papers, Mint Condition"
            )
        )

        for (listing in initialListings) {
            listingDao.insertListing(listing)
        }

        // Add some welcome notifications
        listingDao.insertNotification(
            AppNotification(
                title = "Welcome to gooida directory!",
                body = "Discover fine hotels, vehicles, apartments, jobs, items, and local services in one unified responsive dashboard.",
                type = "system"
            )
        )
        listingDao.insertNotification(
            AppNotification(
                title = "Location Alert: Premium Hotel Nearby!",
                body = "The Grand Horizon Resort has an active promo. 15% discount code applied for gooida premium users.",
                type = "location"
            )
        )
    }
}
