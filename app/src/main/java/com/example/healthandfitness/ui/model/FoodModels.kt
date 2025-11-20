package com.example.healthandfitness.ui.model

data class FoodItem(
    val name: String,
    // per 100g or per serving baseline
    val calories: Int,
    val carbs: Int,
    val protein: Int,
    val fat: Int,
    val perGrams: Int = 100
)

object FoodCatalog {
    val items = listOf(
        FoodItem("Oatmeal (dry)", calories = 389, carbs = 66, protein = 17, fat = 7, perGrams = 100),
        FoodItem("Chicken Breast (cooked)", calories = 165, carbs = 0, protein = 31, fat = 3, perGrams = 100),
        FoodItem("White Rice (cooked)", calories = 130, carbs = 28, protein = 2, fat = 0, perGrams = 100),
        FoodItem("Egg (1pc 50g)", calories = 72, carbs = 0, protein = 6, fat = 5, perGrams = 50),
        FoodItem("Apple (1pc 182g)", calories = 95, carbs = 25, protein = 0, fat = 0, perGrams = 182),
        FoodItem("Banana (1pc 118g)", calories = 105, carbs = 27, protein = 1, fat = 0, perGrams = 118),
        FoodItem("Greek Yogurt (plain)", calories = 59, carbs = 3, protein = 10, fat = 0, perGrams = 100),
        FoodItem("Almonds", calories = 579, carbs = 22, protein = 21, fat = 50, perGrams = 100)
    )
}
