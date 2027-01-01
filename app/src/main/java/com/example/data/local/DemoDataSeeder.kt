package com.example.data.local

import com.example.data.model.AdminLog
import com.example.data.model.Booking
import com.example.data.model.BookingStatus
import com.example.data.model.NotificationItem
import com.example.data.model.QueueEntry
import com.example.data.model.QueueStatus
import com.example.data.model.Review
import com.example.data.model.Salon
import com.example.data.model.SalonService
import com.example.data.model.ServiceCategory
import com.example.data.model.StaffMember
import com.example.data.model.User
import com.example.data.model.UserRole
import com.example.data.model.VerificationStatus

object DemoDataSeeder {

    val demoUsers = listOf(
        User(
            uid = "user_alex",
            name = "Alex Morgan",
            email = "alex.morgan@trimo.io",
            phone = "+1 (555) 234-5678",
            photoUrl = "https://images.unsplash.com/photo-1534528741775-53994a69daeb?w=150",
            role = UserRole.CUSTOMER
        ),
        User(
            uid = "user_marcus",
            name = "Marcus Vance",
            email = "marcus@gentsparlour.com",
            phone = "+1 (555) 876-5432",
            photoUrl = "https://images.unsplash.com/photo-1507003211169-0a1dd7228f2d?w=150",
            role = UserRole.SALON_OWNER
        ),
        User(
            uid = "user_elena",
            name = "Elena Rostova",
            email = "admin@trimo.io",
            phone = "+1 (555) 999-0011",
            photoUrl = "https://images.unsplash.com/photo-1573496359142-b8d87734a5a2?w=150",
            role = UserRole.ADMIN
        ),
        User(
            uid = "user_daniel",
            name = "Daniel Kim",
            email = "daniel.k@example.com",
            phone = "+1 (555) 345-6789",
            role = UserRole.CUSTOMER
        ),
        User(
            uid = "user_sam",
            name = "Sam Taylor",
            email = "sam.t@example.com",
            phone = "+1 (555) 456-7890",
            role = UserRole.CUSTOMER
        )
    )

    val demoCategories = listOf(
        ServiceCategory("cat_haircut", "Haircut & Styling", "ContentCut", 24),
        ServiceCategory("cat_beard", "Beard & Shave", "Face", 18),
        ServiceCategory("cat_color", "Hair Coloring", "Palette", 12),
        ServiceCategory("cat_spa", "Spa & Facial", "Spa", 15),
        ServiceCategory("cat_grooming", "Manicure & Grooming", "CleanHands", 10),
        ServiceCategory("cat_kids", "Kids Cut", "ChildCare", 8)
    )

    val demoSalons = listOf(
        Salon(
            salonId = "salon_1",
            ownerId = "user_marcus",
            name = "The Gent's Parlour Barber & Lounge",
            description = "Award-winning artisanal barbershop offering tailored scissor cuts, hot towel shaves, and premium styling lounge.",
            address = "424 Grand Ave, Suite 101",
            city = "Downtown Metro",
            latitude = 40.7128,
            longitude = -74.0060,
            phone = "+1 (555) 123-4567",
            imageUrl = "https://images.unsplash.com/photo-1503951914875-452162b0f3f1?w=600",
            rating = 4.9,
            reviewCount = 214,
            isOpen = true,
            openingHours = "09:00 AM - 08:00 PM",
            isQueuePaused = false,
            verificationStatus = VerificationStatus.APPROVED,
            startingPrice = 30.0,
            distanceKm = 0.8,
            totalChairs = 4
        ),
        Salon(
            salonId = "salon_2",
            ownerId = "owner_2",
            name = "Luxe Studio & Color Bar",
            description = "High-fashion hair artistry, balayage specialists, and scalp relaxation rituals using organic botanicals.",
            address = "782 Fashion Blvd",
            city = "Westside District",
            latitude = 40.7180,
            longitude = -74.0100,
            phone = "+1 (555) 234-9876",
            imageUrl = "https://images.unsplash.com/photo-1560066984-138dadb4c035?w=600",
            rating = 4.8,
            reviewCount = 185,
            isOpen = true,
            openingHours = "10:00 AM - 07:30 PM",
            isQueuePaused = false,
            verificationStatus = VerificationStatus.APPROVED,
            startingPrice = 45.0,
            distanceKm = 1.4,
            totalChairs = 6
        ),
        Salon(
            salonId = "salon_3",
            ownerId = "owner_3",
            name = "Urban Blade Grooming Hub",
            description = "Fast, razor-sharp modern fades, line-ups, and contemporary men's haircuts with digital queue priority.",
            address = "120 Broadway Street",
            city = "Midtown Central",
            latitude = 40.7220,
            longitude = -73.9980,
            phone = "+1 (555) 345-1234",
            imageUrl = "https://images.unsplash.com/photo-1585747860715-2ba37e788b70?w=600",
            rating = 4.7,
            reviewCount = 142,
            isOpen = true,
            openingHours = "08:30 AM - 09:00 PM",
            isQueuePaused = false,
            verificationStatus = VerificationStatus.APPROVED,
            startingPrice = 28.0,
            distanceKm = 1.9,
            totalChairs = 3
        ),
        Salon(
            salonId = "salon_4",
            ownerId = "owner_4",
            name = "Velvet & Comb Hair Spa",
            description = "Quiet sanctuary for revitalizing hair therapies, keratin smoothing, and bespoke bridal hair designs.",
            address = "901 Parkview Lane",
            city = "Uptown Ridge",
            latitude = 40.7300,
            longitude = -73.9920,
            phone = "+1 (555) 456-7891",
            imageUrl = "https://images.unsplash.com/photo-1522337360788-8b13dee7a37e?w=600",
            rating = 4.9,
            reviewCount = 318,
            isOpen = true,
            openingHours = "09:30 AM - 06:30 PM",
            isQueuePaused = false,
            verificationStatus = VerificationStatus.APPROVED,
            startingPrice = 50.0,
            distanceKm = 2.5,
            totalChairs = 5
        ),
        Salon(
            salonId = "salon_5",
            ownerId = "owner_5",
            name = "Ace Barbershop & Beard Co.",
            description = "Old-school atmosphere, leather chairs, precision beard shaping, and traditional straight razor shaves.",
            address = "315 North Bridge Rd",
            city = "North District",
            latitude = 40.7350,
            longitude = -74.0040,
            phone = "+1 (555) 567-2345",
            imageUrl = "https://images.unsplash.com/photo-1512690459411-b9245aed614b?w=600",
            rating = 4.6,
            reviewCount = 96,
            isOpen = true,
            openingHours = "09:00 AM - 08:00 PM",
            isQueuePaused = false,
            verificationStatus = VerificationStatus.APPROVED,
            startingPrice = 22.0,
            distanceKm = 3.1,
            totalChairs = 4
        ),
        Salon(
            salonId = "salon_6",
            ownerId = "owner_6",
            name = "Sleek Cut & Style Collective",
            description = "Trendy unisex salon specializing in textured cuts, vibrant hair dyes, and quick digital express blowouts.",
            address = "55 Market Square",
            city = "SoHo Plaza",
            latitude = 40.7250,
            longitude = -74.0010,
            phone = "+1 (555) 678-8765",
            imageUrl = "https://images.unsplash.com/photo-1633681926022-84c23e8cb2d6?w=600",
            rating = 4.8,
            reviewCount = 176,
            isOpen = true,
            openingHours = "10:00 AM - 08:00 PM",
            isQueuePaused = false,
            verificationStatus = VerificationStatus.APPROVED,
            startingPrice = 35.0,
            distanceKm = 2.1,
            totalChairs = 4
        ),
        Salon(
            salonId = "salon_7",
            ownerId = "owner_7",
            name = "Pure Glow Beauty & Care",
            description = "Holistic grooming, detox scalpmassages, natural clay facials, and luxury eyebrow threading.",
            address = "210 Blossom Hill Road",
            city = "Garden District",
            latitude = 40.7080,
            longitude = -74.0150,
            phone = "+1 (555) 789-3456",
            imageUrl = "https://images.unsplash.com/photo-1521590832167-7bcbfaa6381f?w=600",
            rating = 4.7,
            reviewCount = 112,
            isOpen = false,
            openingHours = "10:00 AM - 07:00 PM",
            isQueuePaused = true,
            verificationStatus = VerificationStatus.APPROVED,
            startingPrice = 25.0,
            distanceKm = 4.0,
            totalChairs = 4
        ),
        Salon(
            salonId = "salon_8",
            ownerId = "owner_8",
            name = "Crown & Shave Gentlemen's Club",
            description = "Executive grooming experience with complimentary espresso, private grooming booths, and hot steam facials.",
            address = "88 Wall Street, 2nd Fl",
            city = "Financial Center",
            latitude = 40.7050,
            longitude = -74.0090,
            phone = "+1 (555) 890-4567",
            imageUrl = "https://images.unsplash.com/photo-1622286342621-4bd786c2447c?w=600",
            rating = 4.9,
            reviewCount = 294,
            isOpen = true,
            openingHours = "08:00 AM - 08:00 PM",
            isQueuePaused = false,
            verificationStatus = VerificationStatus.APPROVED,
            startingPrice = 40.0,
            distanceKm = 1.2,
            totalChairs = 5
        )
    )

    val demoServices = listOf(
        // Salon 1: The Gent's Parlour
        SalonService("srv_101", "salon_1", "Signature Master Haircut", "Precision scissor and clipper cut, hot towel nape clean, wash & style.", 35.0, 30, "Haircut & Styling"),
        SalonService("srv_102", "salon_1", "Beard Sculpt & Hot Towel Shave", "Beard shaping, straight-razor detailing with essential oil hot compress.", 25.0, 20, "Beard & Shave"),
        SalonService("srv_103", "salon_1", "The Executive Combo", "Signature cut, beard sculpt, deep scalp massage, and cleansing shampoo.", 55.0, 45, "Haircut & Styling"),
        SalonService("srv_104", "salon_1", "Clarifying Scalp Detox", "Exfoliating mint scrub, steam towel, and revitalizing hair toner.", 28.0, 25, "Spa & Facial"),

        // Salon 2: Luxe Studio
        SalonService("srv_201", "salon_2", "Custom Designer Haircut & Blowout", "Wash, deep condition, custom layered cut, and bouncy salon blowout.", 55.0, 45, "Haircut & Styling"),
        SalonService("srv_202", "salon_2", "Sun-Kissed Balayage & Gloss", "Hand-painted highlights with nourishing glaze toner and blow-dry.", 140.0, 90, "Hair Coloring"),
        SalonService("srv_203", "salon_2", "Keratin Smoothing Infusion", "Intense anti-frizz treatment for ultra silky, manageable hair.", 120.0, 75, "Spa & Facial"),

        // Salon 3: Urban Blade
        SalonService("srv_301", "salon_3", "Urban Fade & Line-Up", "Skin fade, tapers, razor sharp perimeter outline with matte finish.", 28.0, 25, "Haircut & Styling"),
        SalonService("srv_302", "salon_3", "Express Beard Trim", "Fast machine trim with razor mustache cleanup.", 18.0, 15, "Beard & Shave"),

        // Salon 4: Velvet & Comb
        SalonService("srv_401", "salon_4", "Hydra-Spa Scalp & Hair Therapy", "Deep hydration steam cocoon, relaxing shoulder and neck massage.", 65.0, 50, "Spa & Facial"),
        SalonService("srv_402", "salon_4", "Creative Color Transformation", "Full head tint or creative pastel toner with restorative mask.", 95.0, 70, "Hair Coloring"),

        // Salon 5: Ace Barbershop
        SalonService("srv_501", "salon_5", "Traditional Barber Cut", "Classic crew cut, side part or pompadour with bay rum finish.", 24.0, 25, "Haircut & Styling"),
        SalonService("srv_502", "salon_5", "Traditional Straight Razor Shave", "Pre-shave oil, double warm lather, cold towel astringent splash.", 22.0, 20, "Beard & Shave"),

        // Salon 6: Sleek Cut
        SalonService("srv_601", "salon_6", "Express Cut & Wash", "Fast modern haircut for active lifestyle.", 35.0, 25, "Haircut & Styling"),

        // Salon 7: Pure Glow
        SalonService("srv_701", "salon_7", "Botanical Haircut & Glow Facial", "Gentle trimming followed by 20-min herbal facial refresh.", 48.0, 40, "Spa & Facial"),

        // Salon 8: Crown & Shave
        SalonService("srv_801", "salon_8", "Royal Presidential Grooming", "Haircut, royal shave, collagen face mask, espresso bar beverage.", 75.0, 55, "Haircut & Styling")
    )

    val demoStaff = listOf(
        StaffMember("stf_1", "salon_1", "Marcus Vance (Master Barber)", "Lead Stylist & Owner", true, 1),
        StaffMember("stf_2", "salon_1", "Leo Martinez", "Senior Barber", true, 2),
        StaffMember("stf_3", "salon_1", "David Brody", "Fade Specialist", true, 3),
        StaffMember("stf_4", "salon_1", "Chloe Bennett", "Colorist & Stylist", false, 4),

        StaffMember("stf_5", "salon_2", "Sarah Jenkins", "Creative Director", true, 1),
        StaffMember("stf_6", "salon_2", "Aria Lin", "Master Colorist", true, 2),

        StaffMember("stf_7", "salon_3", "Tariq Ali", "Barber & Stylist", true, 1)
    )

    val demoQueueEntries = listOf(
        // Salon 1 active queue: Daniel Kim is currently in progress, Sam Taylor is #1, Alex Morgan is #2!
        QueueEntry(
            queueId = "q_101",
            salonId = "salon_1",
            salonName = "The Gent's Parlour Barber & Lounge",
            customerId = "user_daniel",
            customerName = "Daniel Kim",
            customerPhone = "+1 (555) 345-6789",
            bookingId = "bk_sample_1",
            serviceId = "srv_101",
            serviceName = "Signature Master Haircut",
            serviceDuration = 30,
            ticketNumber = "T-042",
            position = 1,
            status = QueueStatus.IN_PROGRESS,
            estimatedWaitMinutes = 0,
            joinedAt = System.currentTimeMillis() - 15 * 60 * 1000,
            startedAt = System.currentTimeMillis() - 10 * 60 * 1000,
            staffId = "stf_1",
            staffName = "Marcus Vance"
        ),
        QueueEntry(
            queueId = "q_102",
            salonId = "salon_1",
            salonName = "The Gent's Parlour Barber & Lounge",
            customerId = "user_sam",
            customerName = "Sam Taylor",
            customerPhone = "+1 (555) 456-7890",
            bookingId = "bk_sample_2",
            serviceId = "srv_102",
            serviceName = "Beard Sculpt & Hot Towel Shave",
            serviceDuration = 20,
            ticketNumber = "T-043",
            position = 2,
            status = QueueStatus.WAITING,
            estimatedWaitMinutes = 12,
            joinedAt = System.currentTimeMillis() - 8 * 60 * 1000
        ),
        QueueEntry(
            queueId = "q_103",
            salonId = "salon_1",
            salonName = "The Gent's Parlour Barber & Lounge",
            customerId = "user_alex",
            customerName = "Alex Morgan",
            customerPhone = "+1 (555) 234-5678",
            bookingId = "bk_alex_active",
            serviceId = "srv_101",
            serviceName = "Signature Master Haircut",
            serviceDuration = 30,
            ticketNumber = "T-044",
            position = 3,
            status = QueueStatus.WAITING,
            estimatedWaitMinutes = 24,
            joinedAt = System.currentTimeMillis() - 3 * 60 * 1000
        )
    )

    val demoBookings = listOf(
        Booking(
            bookingId = "bk_alex_active",
            customerId = "user_alex",
            customerName = "Alex Morgan",
            customerPhone = "+1 (555) 234-5678",
            salonId = "salon_1",
            salonName = "The Gent's Parlour Barber & Lounge",
            serviceId = "srv_101",
            serviceName = "Signature Master Haircut",
            servicePrice = 35.0,
            serviceDuration = 30,
            date = "Today",
            timeSlot = "Live Queue Ticket T-044",
            status = BookingStatus.CONFIRMED,
            isQueueBooking = true,
            queuePosition = 3,
            notes = "Joined digital queue directly.",
            createdAt = System.currentTimeMillis() - 3 * 60 * 1000
        ),
        Booking(
            bookingId = "bk_alex_completed",
            customerId = "user_alex",
            customerName = "Alex Morgan",
            customerPhone = "+1 (555) 234-5678",
            salonId = "salon_3",
            salonName = "Urban Blade Grooming Hub",
            serviceId = "srv_301",
            serviceName = "Urban Fade & Line-Up",
            servicePrice = 28.0,
            serviceDuration = 25,
            date = "Yesterday",
            timeSlot = "02:30 PM",
            status = BookingStatus.COMPLETED,
            isQueueBooking = false,
            notes = "Flawless skin fade experience.",
            createdAt = System.currentTimeMillis() - 86400 * 1000
        ),
        Booking(
            bookingId = "bk_alex_upcoming",
            customerId = "user_alex",
            customerName = "Alex Morgan",
            customerPhone = "+1 (555) 234-5678",
            salonId = "salon_2",
            salonName = "Luxe Studio & Color Bar",
            serviceId = "srv_201",
            serviceName = "Custom Designer Haircut & Blowout",
            servicePrice = 55.0,
            serviceDuration = 45,
            date = "Tomorrow",
            timeSlot = "11:00 AM",
            status = BookingStatus.CONFIRMED,
            isQueueBooking = false,
            notes = "Requested stylist Aria Lin.",
            createdAt = System.currentTimeMillis() - 40000 * 1000
        )
    )

    val demoReviews = listOf(
        Review(
            reviewId = "rev_1",
            bookingId = "bk_hist_1",
            salonId = "salon_1",
            customerId = "user_daniel",
            customerName = "Daniel Kim",
            rating = 5,
            comment = "Absolute gold standard! Marcus gave the cleanest skin fade and the hot towel shave was pure luxury. Live queue saved me 40 minutes.",
            createdAt = System.currentTimeMillis() - 2 * 86400 * 1000
        ),
        Review(
            reviewId = "rev_2",
            bookingId = "bk_hist_2",
            salonId = "salon_1",
            customerId = "user_sam",
            customerName = "Sam Taylor",
            rating = 5,
            comment = "Trimo live queue is a game changer. Walked in exactly when my phone buzzed 'Your turn is approaching'. Zero waiting room boredom!",
            createdAt = System.currentTimeMillis() - 4 * 86400 * 1000
        ),
        Review(
            reviewId = "rev_3",
            bookingId = "bk_alex_completed",
            salonId = "salon_3",
            customerId = "user_alex",
            customerName = "Alex Morgan",
            rating = 5,
            comment = "Quick, sharp line-up and great vibes. The estimated wait time in Trimo was accurate to the minute.",
            createdAt = System.currentTimeMillis() - 86400 * 1000
        )
    )

    val demoNotifications = listOf(
        NotificationItem(
            notificationId = "notif_1",
            userId = "user_alex",
            title = "Queue Update: You are #3 in Line",
            message = "Estimated wait time is ~24 minutes at The Gent's Parlour. We will alert you when you are next!",
            type = "QUEUE_UPDATE",
            isRead = false,
            timestamp = System.currentTimeMillis() - 3 * 60 * 1000,
            relatedId = "q_103"
        ),
        NotificationItem(
            notificationId = "notif_2",
            userId = "user_alex",
            title = "Appointment Confirmed",
            message = "Your appointment for Custom Designer Haircut at Luxe Studio is confirmed for Tomorrow at 11:00 AM.",
            type = "BOOKING_CONFIRMED",
            isRead = true,
            timestamp = System.currentTimeMillis() - 40000 * 1000,
            relatedId = "bk_alex_upcoming"
        ),
        NotificationItem(
            notificationId = "notif_3",
            userId = "user_alex",
            title = "Service Completed",
            message = "Your haircut at Urban Blade was completed yesterday. Tap here to leave a review!",
            type = "SERVICE_COMPLETED",
            isRead = true,
            timestamp = System.currentTimeMillis() - 86400 * 1000,
            relatedId = "bk_alex_completed"
        )
    )

    val demoAdminLogs = listOf(
        AdminLog(
            logId = "log_1",
            adminId = "user_elena",
            adminName = "Elena Rostova",
            action = "APPROVE_SALON",
            targetType = "Salon",
            targetId = "salon_1",
            details = "Approved salon verification documents for The Gent's Parlour.",
            timestamp = System.currentTimeMillis() - 10 * 86400 * 1000
        ),
        AdminLog(
            logId = "log_2",
            adminId = "user_elena",
            adminName = "Elena Rostova",
            action = "ADD_CATEGORY",
            targetType = "Category",
            targetId = "cat_spa",
            details = "Added new category 'Spa & Facial' to the platform registry.",
            timestamp = System.currentTimeMillis() - 5 * 86400 * 1000
        )
    )
}
