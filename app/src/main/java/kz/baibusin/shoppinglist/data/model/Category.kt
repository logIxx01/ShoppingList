package kz.baibusin.shoppinglist.data.model

/**
 * Категории товаров в списке покупок.
 * В базе данных хранится [name] (через TypeConverter), на экране — [title] и [emoji].
 */
enum class Category(val title: String, val emoji: String) {
    FRUITS_VEGETABLES("Овощи и фрукты", "🥦"),
    DAIRY("Молочные продукты", "🥛"),
    MEAT_FISH("Мясо и рыба", "🥩"),
    BAKERY("Хлеб и выпечка", "🍞"),
    GROCERY("Бакалея", "🌾"),
    FROZEN("Заморозка", "🧊"),
    DRINKS("Напитки", "🧃"),
    SWEETS("Сладости и снеки", "🍫"),
    HOUSEHOLD("Бытовые товары", "🧴"),
    OTHER("Другое", "🛒");

    companion object {

        fun fromName(name: String?): Category =
            entries.firstOrNull { it.name == name } ?: OTHER

        /**
         * Подбирает категорию по тегам Open Food Facts
         * (поле categories_tags, например "en:dairies", "en:fresh-vegetables").
         * Порядок проверок важен: от более конкретных групп к более общим.
         */
        fun fromOffTags(tags: List<String>?): Category {
            if (tags.isNullOrEmpty()) return OTHER
            val text = tags.joinToString(separator = " ").lowercase()
            fun has(vararg keys: String) = keys.any { it in text }

            return when {
                has("frozen") -> FROZEN
                has("dairies", "dairy", "cheeses", "yogurts", "milks", "butters", "kefir") -> DAIRY
                has("meats", "poultry", "fishes", "seafood", "sausages", "hams") -> MEAT_FISH
                has("fruits", "vegetables", "fresh-plant") -> FRUITS_VEGETABLES
                has("breads", "pastries", "viennoiseries") -> BAKERY
                has("chocolates", "candies", "confectioneries", "biscuits", "sweet-snacks", "salty-snacks", "desserts") -> SWEETS
                has("beverages", "drinks", "waters", "juices", "sodas", "coffees", "en:teas") -> DRINKS
                has("cereals", "pastas", "rices", "flours", "legumes", "sugars", "oils", "canned", "condiments", "sauces", "groceries") -> GROCERY
                has("hygiene", "cleaning", "household") -> HOUSEHOLD
                else -> OTHER
            }
        }
    }
}
