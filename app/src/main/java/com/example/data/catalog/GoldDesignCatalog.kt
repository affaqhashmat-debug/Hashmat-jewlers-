package com.example.data.catalog

import com.example.model.GoldDesignItem
import com.example.model.JewelryCategory
import com.example.model.JewelryCollection
import com.example.model.KaratPurity

object GoldDesignCatalog {
    val items: List<GoldDesignItem> = listOf(
        // BANGLES
        GoldDesignItem(
            id = "hz_bng_01",
            sku = "HZH-KNG-2101",
            name = "Shahi Carved Gold Kangan Pair",
            traditionalTitle = "Miras Filigree Kangan",
            category = JewelryCategory.BANGLES,
            collection = JewelryCollection.SHAHI_BRIDAL,
            karat = KaratPurity.K21,
            weightGrams = 34.99, // ~3 Tola
            makingPerGramPkr = 1950.0,
            wastagePercent = 5f,
            craftDetails = "Hand-chiseled Mughlai floral relief with concealed screw hinge and 875 hallmark stamp.",
            stoneAccent = "21K Solid Gold • Ruby & Emerald Accent",
            availableSizes = "2.2, 2.4, 2.6, 2.8",
            isBridalFeatured = true
        ),
        GoldDesignItem(
            id = "hz_bng_02",
            sku = "HZH-KRA-2204",
            name = "Patiala Heritage Gold Kara",
            traditionalTitle = "Rawa Beaded Kara",
            category = JewelryCategory.BANGLES,
            collection = JewelryCollection.ZARGARI_HERITAGE,
            karat = KaratPurity.K22,
            weightGrams = 23.33, // ~2 Tola
            makingPerGramPkr = 1750.0,
            wastagePercent = 4f,
            craftDetails = "Traditional heavy-wall 22K Punjabi kara finished with diamond-cut rope borders.",
            stoneAccent = "Pure 22K (916) All-Gold",
            availableSizes = "2.4, 2.6, 2.8"
        ),
        GoldDesignItem(
            id = "hz_bng_03",
            sku = "HZH-CHR-2108",
            name = "Rich-in-Gold Churiyan Set (4-Pc)",
            traditionalTitle = "Daily Satin Gold Bangles",
            category = JewelryCategory.BANGLES,
            collection = JewelryCollection.RICH_IN_GOLD,
            karat = KaratPurity.K21,
            weightGrams = 46.65, // ~4 Tola
            makingPerGramPkr = 1450.0,
            wastagePercent = 3f,
            craftDetails = "Set of four seamless daily-wear bangles combining mirror polish and CNC laser facets.",
            stoneAccent = "Pure 21K (875) All-Gold",
            availableSizes = "2.2, 2.4, 2.6"
        ),
        GoldDesignItem(
            id = "hz_bng_04",
            sku = "HZH-KNG-2209",
            name = "Gulposh Polki Bridal Kangan",
            traditionalTitle = "Jadau Kundan Pair",
            category = JewelryCategory.BANGLES,
            collection = JewelryCollection.SHAHI_BRIDAL,
            karat = KaratPurity.K22,
            weightGrams = 40.82, // ~3.5 Tola
            makingPerGramPkr = 2250.0,
            wastagePercent = 6f,
            craftDetails = "Bespoke meenakari inner enamel paired with uncut polki-inspired setting.",
            stoneAccent = "22K Gold • Meenakari & Polki Detail",
            availableSizes = "2.4, 2.6",
            isBridalFeatured = true
        ),

        // NECKLACE
        GoldDesignItem(
            id = "hz_nck_01",
            sku = "HZH-HAR-2101",
            name = "Taj Mahal Bridal Haar Set",
            traditionalTitle = "Gehnawa Rani Haar & Jhumka",
            category = JewelryCategory.NECKLACE,
            collection = JewelryCollection.SHAHI_BRIDAL,
            karat = KaratPurity.K21,
            weightGrams = 69.98, // ~6 Tola
            makingPerGramPkr = 2100.0,
            wastagePercent = 5f,
            craftDetails = "Signature multi-tier bridal necklace with matching earrings & tikka; intricate paisley zargari.",
            stoneAccent = "21K Gold • Freshwater Pearl & Ruby Drops",
            availableSizes = "Adjustable Silk Dori / Gold Chain",
            isBridalFeatured = true
        ),
        GoldDesignItem(
            id = "hz_nck_02",
            sku = "HZH-CHK-2203",
            name = "Zargari Heritage Guluband Choker",
            traditionalTitle = "Nauratan Bridal Choker",
            category = JewelryCategory.NECKLACE,
            collection = JewelryCollection.ZARGARI_HERITAGE,
            karat = KaratPurity.K22,
            weightGrams = 52.49, // ~4.5 Tola
            makingPerGramPkr = 2200.0,
            wastagePercent = 6f,
            craftDetails = "Articulated velvet-backed bridal choker crafted for comfortable neck drape.",
            stoneAccent = "22K Gold • Navratan Gem Accents",
            availableSizes = "14 - 18 inch adjustable",
            isBridalFeatured = true
        ),
        GoldDesignItem(
            id = "hz_nck_03",
            sku = "HZH-MLA-2105",
            name = "Patiala Rich-in-Gold Mala",
            traditionalTitle = "Kundan Gold Chain Set",
            category = JewelryCategory.NECKLACE,
            collection = JewelryCollection.RICH_IN_GOLD,
            karat = KaratPurity.K21,
            weightGrams = 29.16, // ~2.5 Tola
            makingPerGramPkr = 1650.0,
            wastagePercent = 4f,
            craftDetails = "Graceful formal-wear necklace balancing light comfort with bold gold presence.",
            stoneAccent = "Pure 21K (875) Gold",
            availableSizes = "18 inch"
        ),
        GoldDesignItem(
            id = "hz_nck_04",
            sku = "HZH-PND-1802",
            name = "Noor Solitaire Gold Pendant Set",
            traditionalTitle = "Modern Necklace & Studs",
            category = JewelryCategory.NECKLACE,
            collection = JewelryCollection.NOOR_SOLITAIRE,
            karat = KaratPurity.K18,
            weightGrams = 14.50,
            makingPerGramPkr = 2300.0,
            wastagePercent = 4f,
            craftDetails = "Sleek contemporary collar pendant crafted in resilient 18K gold with matching tops.",
            stoneAccent = "18K (750) Gold • Zircon Solitaire Cut",
            availableSizes = "16 - 18 inch"
        ),

        // RINGS
        GoldDesignItem(
            id = "hz_rng_01",
            sku = "HZH-RNG-2102",
            name = "Gulposh Royal Filigree Ring",
            traditionalTitle = "Bridal Statement Challa",
            category = JewelryCategory.RINGS,
            collection = JewelryCollection.SHAHI_BRIDAL,
            karat = KaratPurity.K21,
            weightGrams = 7.80,
            makingPerGramPkr = 1850.0,
            wastagePercent = 4f,
            craftDetails = "Broad domed cocktail ring featuring hand-soldered granulation and central ruby stone.",
            stoneAccent = "21K Gold • Center Ruby Halo",
            availableSizes = "12 to 22 (Pakistani Ring Scale)",
            isBridalFeatured = true
        ),
        GoldDesignItem(
            id = "hz_rng_02",
            sku = "HZH-RNG-1804",
            name = "Noor Illusion Solitaire Ring",
            traditionalTitle = "Engagement Gold Ring",
            category = JewelryCategory.RINGS,
            collection = JewelryCollection.NOOR_SOLITAIRE,
            karat = KaratPurity.K18,
            weightGrams = 4.65,
            makingPerGramPkr = 2400.0,
            wastagePercent = 3f,
            craftDetails = "Four-prong raised gallery engineered to maximize brilliance for engagement ceremonies.",
            stoneAccent = "18K Gold • Brilliant Cut Center",
            availableSizes = "10 to 20"
        ),
        GoldDesignItem(
            id = "hz_rng_03",
            sku = "HZH-RNG-2207",
            name = "Ehed Heritage Gents Signet",
            traditionalTitle = "Classic Plain Gold Band",
            category = JewelryCategory.RINGS,
            collection = JewelryCollection.RICH_IN_GOLD,
            karat = KaratPurity.K22,
            weightGrams = 8.75,
            makingPerGramPkr = 1400.0,
            wastagePercent = 3f,
            craftDetails = "Comfort-fit brushed satin interior with beveled mirror edges.",
            stoneAccent = "Pure 22K (916) All-Gold",
            availableSizes = "18 to 28"
        ),
        GoldDesignItem(
            id = "hz_rng_04",
            sku = "HZH-RNG-2401",
            name = "Sovereign 24K Asharfi Ring",
            traditionalTitle = "Pure 24K Coin Ring",
            category = JewelryCategory.RINGS,
            collection = JewelryCollection.ZARGARI_HERITAGE,
            karat = KaratPurity.K24,
            weightGrams = 11.66, // 1 Tola
            makingPerGramPkr = 1200.0,
            wastagePercent = 2f,
            craftDetails = "Investment-grade 24K pure gold bezel housing an embossed Hashmat Zargari coin.",
            stoneAccent = "999 Pure 24K Gold",
            availableSizes = "16 to 26"
        ),

        // EARRINGS
        GoldDesignItem(
            id = "hz_ear_01",
            sku = "HZH-JHM-2101",
            name = "Shahi Dome Filigree Jhumkas",
            traditionalTitle = "Kundan Pearl Jhumka",
            category = JewelryCategory.EARRINGS,
            collection = JewelryCollection.SHAHI_BRIDAL,
            karat = KaratPurity.K21,
            weightGrams = 17.50, // ~1.5 Tola
            makingPerGramPkr = 2050.0,
            wastagePercent = 5f,
            craftDetails = "Bell-domed heritage jhumkas with delicate ghungroo pearl drops and secure screw posts.",
            stoneAccent = "21K Gold • Pearl & Ruby Fringe",
            availableSizes = "Standard Screw-Back",
            isBridalFeatured = true
        ),
        GoldDesignItem(
            id = "hz_ear_02",
            sku = "HZH-BAL-2104",
            name = "Patiala Traditional Baliyaan",
            traditionalTitle = "Carved Gold Hoops",
            category = JewelryCategory.EARRINGS,
            collection = JewelryCollection.RICH_IN_GOLD,
            karat = KaratPurity.K21,
            weightGrams = 9.72, // ~10 Masha
            makingPerGramPkr = 1600.0,
            wastagePercent = 4f,
            craftDetails = "Classic Punjabi twisted-wire hoops designed for everyday elegance and heirloom wear.",
            stoneAccent = "Pure 21K (875) All-Gold",
            availableSizes = "28mm / 34mm Diameter"
        ),
        GoldDesignItem(
            id = "hz_ear_03",
            sku = "HZH-CHN-2206",
            name = "Miras Chandbali Drops",
            traditionalTitle = "Crescent Bridal Earrings",
            category = JewelryCategory.EARRINGS,
            collection = JewelryCollection.ZARGARI_HERITAGE,
            karat = KaratPurity.K22,
            weightGrams = 20.41, // ~1.75 Tola
            makingPerGramPkr = 2150.0,
            wastagePercent = 5f,
            craftDetails = "Crescent-moon silhouette adorned with jaali cutwork and multi-strand pearl tassels.",
            stoneAccent = "22K Gold • Jaali & Seed Pearls",
            availableSizes = "Push + Screw Support"
        ),
        GoldDesignItem(
            id = "hz_ear_04",
            sku = "HZH-TOP-1809",
            name = "Noor Floral Diamond-Cut Tops",
            traditionalTitle = "Daily Gold Studs",
            category = JewelryCategory.EARRINGS,
            collection = JewelryCollection.NOOR_SOLITAIRE,
            karat = KaratPurity.K18,
            weightGrams = 4.20,
            makingPerGramPkr = 1900.0,
            wastagePercent = 3f,
            craftDetails = "Lightweight everyday floral studs with high-luster facets and locking backs.",
            stoneAccent = "18K (750) Gold",
            availableSizes = "Standard Stud Post"
        )
    )
}
