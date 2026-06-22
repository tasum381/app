package com.example.data.models

object ProductsData {
    val categories = listOf(
        "চাল",
        "খাঁটি ঘি",
        "প্রাকৃতিক মধু",
        "খাঁটি মসলা",
        "বাদাম ও বীজ",
        "ডাল ও আটা"
    )

    val products = listOf(
        // --- চাল (Rice) ---
        Product(
            id = "rice_basmati",
            name = "প্রিমিয়াম বাসমতি চাল",
            category = "চাল",
            options = listOf(
                WeightOption("১ কেজি", 180.0),
                WeightOption("৫ কেজি", 850.0),
                WeightOption("১০ কেজি", 1650.0),
                WeightOption("২৫ কেজি", 4000.0)
            ),
            tags = listOf("টপ সেলিং", "সেরা অফার"),
            originalPrice = 200.0,
            isFlashSale = true,
            description = "সুগন্ধি, ঝরঝরে ও প্রিমিয়াম গ্রেডের বাসমতি চাল। কাচ্চি বিরিয়ানি, পোলাও বা যেকোনো উৎসবের খাবারের জন্য সেরা পছন্দ।"
        ),
        Product(
            id = "rice_chinigura",
            name = "খাঁটি চিনিগুঁড়া চাল (সুগন্ধি)",
            category = "চাল",
            options = listOf(
                WeightOption("১ কেজি", 140.0),
                WeightOption("৫ কেজি", 680.0),
                WeightOption("১০ কেজি", 1320.0)
            ),
            tags = listOf("নতুন আগমন", "১০% ছাড়"),
            originalPrice = 155.0,
            isFlashSale = false,
            description = "উত্তরবঙ্গের ঐতিহ্যবাহী সুগন্ধি চিনিগুঁড়া পোলাও চাল। অত্যন্ত সুস্বাদু এবং সুঘ্রাণ ছড়ায়।"
        ),
        Product(
            id = "rice_nazirshail",
            name = "প্রিমিয়াম নাজিরশাইল চাল",
            category = "চাল",
            options = listOf(
                WeightOption("৫ কেজি", 420.0),
                WeightOption("১০ কেজি", 810.0),
                WeightOption("২৫ কেজি", 1980.0)
            ),
            tags = listOf("জনপ্রিয়"),
            isFlashSale = false,
            description = "উচ্চ পুষ্টিগুণ সম্পন্ন চিকন ও লম্বাকৃতির নাজিরশাইল চাল। প্রতিদিনের আহারের জন্য চমৎকার ও স্বাস্থ্যকর।"
        ),
        Product(
            id = "rice_miniket",
            name = "মিনিকেট চাল (স্ট্যান্ডার্ড)",
            category = "চাল",
            options = listOf(
                WeightOption("৫ কেজি", 350.0),
                WeightOption("১০ কেজি", 680.0),
                WeightOption("২৫ কেজি", 1650.0)
            ),
            tags = emptyList(),
            isFlashSale = false,
            description = "স্বচ্ছ, পরিষ্কার ও দারুণ ঝরঝরে মিনিকেট চাল। রান্নার পর ভাত চমৎকার বাড়ে ও নরম থাকে।"
        ),

        // --- খাঁটি ঘি (Ghee) ---
        Product(
            id = "ghee_cow",
            name = "গাওয়া ঘি (খাঁটি গাভী)",
            category = "খাঁটি ঘি",
            options = listOf(
                WeightOption("২৫০ গ্রাম", 350.0),
                WeightOption("৫০০ গ্রাম", 680.0),
                WeightOption("১ কেজি", 1300.0)
            ),
            tags = listOf("টপ সেলিং", "১৫% ছাড়"),
            originalPrice = 410.0,
            isFlashSale = true,
            description = "শতভাগ খাঁটি দুধের সর থেকে ঐতিহ্যবাহী পদ্ধতিতে তৈরি গাওয়া ঘি। তীব্র সুঘ্রাণ ও অনন্য স্বাদের নিশ্চয়তা।"
        ),
        Product(
            id = "ghee_buffalo",
            name = "খাঁটি মহিষের ঘি",
            category = "খাঁটি ঘি",
            options = listOf(
                WeightOption("৫০০ গ্রাম", 600.0),
                WeightOption("১ কেজি", 1150.0)
            ),
            tags = listOf("নতুন আগমন"),
            isFlashSale = false,
            description = "মহিষের ঘন দুধ থেকে তৈরি উৎকৃষ্ট মানের ঘি। পুষ্টিগুণে ভরপুর ও রান্নার স্বাদ দ্বিগুণ করে।"
        ),

        // --- প্রাকৃতিক মধু (Honey) ---
        Product(
            id = "honey_sundarban",
            name = "সুন্দরবনের খলিশা ফুলের মধু",
            category = "প্রাকৃতিক মধু",
            options = listOf(
                WeightOption("২৫০ গ্রাম", 250.0),
                WeightOption("৫০০ গ্রাম", 480.0),
                WeightOption("১ কেজি", 900.0)
            ),
            tags = listOf("টপ সেলিং"),
            isFlashSale = false,
            description = "সুন্দরবনের গহীন বনের খলিশা ফুল থেকে সংগৃহীত শতভাগ খাঁটি ও প্রাকৃতিক মধু। কোনো কৃত্রিম প্রিজারভেটিভ নেই।"
        ),
        Product(
            id = "honey_kalojira",
            name = "খাঁটি কালোজিরা ফুলের মধু",
            category = "প্রাকৃতিক মধু",
            options = listOf(
                WeightOption("২৫০ গ্রাম", 300.0),
                WeightOption("৫০০ গ্রাম", 580.0),
                WeightOption("১ কেজি", 1100.0)
            ),
            tags = listOf("প্রিমিয়াম"),
            isFlashSale = false,
            description = "কালোজিরা ফুলের নেক্টার থেকে সংগৃহীত বিশেষ মধু। অনন্য ভেষজ গুণসম্পন্ন ও রোগ প্রতিরোধ ক্ষমতা বাড়ায়।"
        ),

        // --- খাঁটি মসলা (Spices) ---
        Product(
            id = "spice_turmeric",
            name = "খাঁটি গুড়া হলুদ (হাতে ভাঙানো)",
            category = "খাঁটি মসলা",
            options = listOf(
                WeightOption("২০০ গ্রাম", 90.0),
                WeightOption("৫০০ গ্রাম", 210.0)
            ),
            tags = emptyList(),
            isFlashSale = false,
            description = "বাছাইকৃত সেরা মানের হলুদ শুকিয়ে ঐতিহ্যবাহী জাঁতায় ভাঙানো। সম্পূর্ণ রাসায়নিক ও ধুলোবালি মুক্ত।"
        ),
        Product(
            id = "spice_chili",
            name = "ঝাল লাল মরিচ গুড়া",
            category = "খাঁটি মসলা",
            options = listOf(
                WeightOption("২০০ গ্রাম", 110.0),
                WeightOption("৫০০ গ্রাম", 250.0)
            ),
            tags = listOf("নতুন আগমন"),
            isFlashSale = false,
            description = "ঝাল ও লাল রঙের দারুণ ব্যালেন্স। খাঁটি শুকনা মরিচ থেকে প্রস্তুতকৃত প্রিমিয়াম মরিচ গুড়া।"
        ),

        // --- বাদাম ও বীজ (Nuts & Seeds) ---
        Product(
            id = "nuts_mixed",
            name = "প্রিমিয়াম ড্রাইড মিক্সড বাদাম",
            category = "বাদাম ও বীজ",
            options = listOf(
                WeightOption("২৫০ গ্রাম", 290.0),
                WeightOption("৫০০ গ্রাম", 550.0),
                WeightOption("১ কেজি", 1050.0)
            ),
            tags = listOf("টপ সেলিং", "২০% ছাড়"),
            originalPrice = 360.0,
            isFlashSale = true,
            description = "কাঠবাদাম, কাজুবাদাম, পেস্তাবাদাম, আখরোট ও ড্রাই ফ্রুটসের একটি চমৎকার পুষ্টিকর সংমিশ্রণ। বিকেলের হেলদি স্ন্যাকস।"
        ),
        Product(
            id = "nuts_almond",
            name = "খাঁটি কাঠবাদাম (Almonds)",
            category = "বাদাম ও বীজ",
            options = listOf(
                WeightOption("২৫০ গ্রাম", 240.0),
                WeightOption("৫০০ gram", 470.0)
            ),
            tags = emptyList(),
            isFlashSale = false,
            description = "আমদানি করা ক্রিস্পি ও পুষ্ট কাঠবাদাম। ব্রেইনের কার্যকারিতা বাড়াতে ও ফিটনেস ধরে রাখতে অতুলনীয়।"
        ),

        // --- ডাল ও আটা (Lentils & Flour) ---
        Product(
            id = "lentil_deshi",
            name = "দেশী মসুর ডাল (ছোট দানা)",
            category = "ডাল ও আটা",
            options = listOf(
                WeightOption("১ কেজি", 140.0),
                WeightOption("২ কেজি", 270.0),
                WeightOption("৫ কেজি", 650.0)
            ),
            tags = listOf("নিত্যদিনের দরকার"),
            isFlashSale = false,
            description = "দেশী ছোট দানার অত্যন্ত সুস্বাদু মসুর ডাল। অতি দ্রুত সেদ্ধ হয় এবং রান্নার পর চমৎকার স্বাদ দেয়।"
        ),
        Product(
            id = "flour_red",
            name = "অর্গানিক লাল আটা (হাতে ভাঙানো)",
            category = "ডাল ও আটা",
            options = listOf(
                WeightOption("১ কেজি", 75.0),
                WeightOption("২ কেজি", 145.0),
                WeightOption("৫ কেজি", 350.0)
            ),
            tags = listOf("ডায়েট স্পেশাল"),
            isFlashSale = false,
            description = "আস্ত লাল গম থেকে তৈরি ফাইবার সমৃদ্ধ লাল আটা। ডায়াবেটিস ও রক্তচাপ নিয়ন্ত্রণে সাহায্য করে।"
        ),

        // --- কম্বো ডিল (Combo Deals) ---
        Product(
            id = "combo_ghee_honey",
            name = "মেগা ঘি ও মধু কম্বো অফার",
            category = "কম্বো ডিল",
            options = listOf(
                WeightOption("কম্বো প্যাক", 1050.0)
            ),
            tags = listOf("১১০ টাকা সাশ্রয়", "সেরা কম্বো"),
            originalPrice = 1160.0,
            isCombo = true,
            description = "গাওয়া ঘি ৫০০ গ্রাম এবং সুন্দরবনের খলিশা মধু ৫০০ গ্রামের সেরা কম্বো জোড়। পরিবারের দৈনিক রোগ প্রতিরোধে একদম পারফেক্ট!"
        ),
        Product(
            id = "combo_rice_lentil",
            name = "নিত্যপ্রয়োজনীয় চাল ও ডাল কম্বো",
            category = "কম্বো ডিল",
            options = listOf(
                WeightOption("ফ্যামিলি প্যাক", 1080.0)
            ),
            tags = listOf("কম্বো ডিল"),
            originalPrice = 1120.0,
            isCombo = true,
            description = "প্রিমিয়াম বাসমতি চাল ৫ কেজি + দেশী ছোট মসুর ডাল ২ কোজির একটি সাশ্রয়ী ও দারুণ ফ্যামিলি কম্বো প্যাক।"
        ),
        Product(
            id = "combo_daily_organic",
            name = "অর্গানিক স্টার্টার কম্বো ডিল",
            category = "কম্বো ডিল",
            options = listOf(
                WeightOption("স্টার্টার প্যাক", 550.0)
            ),
            tags = listOf("বড় ছাড়"),
            originalPrice = 580.0,
            isCombo = true,
            description = "পোলাও এর সুগন্ধি চিনিগুঁড়া চাল ১ কেজি + গাওয়া ঘি ২৫০ গ্রাম + খাঁটি গুড়া হলুদ ২০০ গ্রামের একটি দরকারি অর্গানিক বাজার কম্বো!"
        )
    )
}
