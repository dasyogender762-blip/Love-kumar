package com.example.data

import androidx.compose.ui.graphics.Color

enum class ProductCategory(val label: String) {
    ALL("सभी"),
    RATION("राशन"),
    ESSENTIALS("दैनिक"),
    SNACKS("नाश्ता"),
}

enum class PaymentMethod(val label: String, val isUpi: Boolean) {
    COD("Cash on Delivery", false),
    GPAY("UPI - Google Pay", true),
    PHONEPE("UPI - PhonePe", true),
    PAYTM("UPI - Paytm", true),
}

enum class StoreTab(val label: String) {
    PRODUCTS("सामान"),
    CART("मेरा कार्ट"),
    ORDER("ऑर्डर करें"),
}

data class Product(
    val id: String,
    val name: String,
    val englishHint: String,
    val price: Int,
    val unit: String,
    val emoji: String,
    val category: ProductCategory,
    val tintColor: Color,
)

data class CartItem(
    val product: Product,
    val quantity: Int,
) {
    val subtotal: Int get() = product.price * quantity
}

object StoreCatalog {
    val products: List<Product> = listOf(
        Product(
            id = "rice",
            name = "चावल",
            englishHint = "Rice",
            price = 50,
            unit = "किलो",
            emoji = "🍚",
            category = ProductCategory.RATION,
            tintColor = Color(0xFFEBF5EE),
        ),
        Product(
            id = "atta",
            name = "आटा",
            englishHint = "Flour Atta",
            price = 35,
            unit = "किलो",
            emoji = "🌾",
            category = ProductCategory.RATION,
            tintColor = Color(0xFFFDF3E1),
        ),
        Product(
            id = "arhar_dal",
            name = "अरहर दाल",
            englishHint = "Toor Dal",
            price = 120,
            unit = "किलो",
            emoji = "🫘",
            category = ProductCategory.RATION,
            tintColor = Color(0xFFFEF0DA),
        ),
        Product(
            id = "sugar",
            name = "चीनी",
            englishHint = "Sugar Chini",
            price = 45,
            unit = "किलो",
            emoji = "🛍️",
            category = ProductCategory.RATION,
            tintColor = Color(0xFFF1F5F8),
        ),
        Product(
            id = "oil",
            name = "खाने का तेल",
            englishHint = "Cooking Oil Tel",
            price = 140,
            unit = "लीटर",
            emoji = "🫗",
            category = ProductCategory.RATION,
            tintColor = Color(0xFFFFF4DC),
        ),
        Product(
            id = "salt",
            name = "नमक",
            englishHint = "Salt Namak",
            price = 20,
            unit = "पैकेट",
            emoji = "🧂",
            category = ProductCategory.ESSENTIALS,
            tintColor = Color(0xFFEEF3F7),
        ),
        Product(
            id = "tea",
            name = "चायपत्ती",
            englishHint = "Tea Chai Patti",
            price = 60,
            unit = "पैक",
            emoji = "🍵",
            category = ProductCategory.ESSENTIALS,
            tintColor = Color(0xFFE9F4EC),
        ),
        Product(
            id = "turmeric",
            name = "हल्दी",
            englishHint = "Turmeric Haldi",
            price = 30,
            unit = "पैक",
            emoji = "🫚",
            category = ProductCategory.ESSENTIALS,
            tintColor = Color(0xFFFFF2CF),
        ),
        Product(
            id = "soap",
            name = "साबुन",
            englishHint = "Soap Sabun",
            price = 35,
            unit = "पीस",
            emoji = "🧼",
            category = ProductCategory.ESSENTIALS,
            tintColor = Color(0xFFE8F4FA),
        ),
        Product(
            id = "biscuit",
            name = "बिस्कुट",
            englishHint = "Biscuit",
            price = 10,
            unit = "पैक",
            emoji = "🍪",
            category = ProductCategory.SNACKS,
            tintColor = Color(0xFFF9EFE4),
        ),
        Product(
            id = "maggi",
            name = "मैगी",
            englishHint = "Maggi Noodles",
            price = 15,
            unit = "पैक",
            emoji = "🍜",
            category = ProductCategory.SNACKS,
            tintColor = Color(0xFFFFF1E0),
        ),
        Product(
            id = "milk",
            name = "दूध",
            englishHint = "Milk Doodh",
            price = 30,
            unit = "पैक",
            emoji = "🥛",
            category = ProductCategory.SNACKS,
            tintColor = Color(0xFFEEF5FB),
        ),
    )
}
