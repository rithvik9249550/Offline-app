package com.example.data.local

object SeedData {

    val splitDays = listOf(
        SplitDayEntity(1, "Back & Biceps", "Back • Biceps • Rear Delts", isRestDay = false),
        SplitDayEntity(2, "Chest & Triceps", "Chest • Triceps • Forearms", isRestDay = false),
        SplitDayEntity(3, "Legs", "Quads • Hamstrings • Glutes • Calves", isRestDay = false),
        SplitDayEntity(4, "Shoulders & Abs", "Delts • Forearms • Core", isRestDay = false),
        SplitDayEntity(5, "Back & Biceps", "Back • Deadlift • Biceps", isRestDay = false),
        SplitDayEntity(6, "Chest & Triceps", "Chest • Triceps • Abs", isRestDay = false),
        SplitDayEntity(7, "Rest & Recovery", "Active Recovery • Mobility • Sleep", isRestDay = true)
    )

    val splitExercises: List<SplitExerciseEntity> = buildList {
        // DAY 1 – BACK & BICEPS
        addDay(
            1, "Back & Biceps",
            listOf(
                Triple("Lat Pulldown", 3, "WEIGHTED"),
                Triple("V-Grip Lat Pulldown", 3, "WEIGHTED"),
                Triple("Back Rows", 3, "WEIGHTED"),
                Triple("Wide-Grip Back Rows", 3, "WEIGHTED"),
                Triple("Single-Arm Lat Pulldown", 3, "UNILATERAL"),
                Triple("Rear Delts", 3, "WEIGHTED"),
                Triple("Back Extensions", 3, "BODYWEIGHT"),
                Triple("Biceps Curls", 3, "WEIGHTED"),
                Triple("Preacher Curls", 3, "WEIGHTED"),
                Triple("Hammer Curls", 3, "WEIGHTED"),
                Triple("Forearm Curls", 3, "WEIGHTED")
            )
        )
        // DAY 2 – CHEST & TRICEPS
        addDay(
            2, "Chest & Triceps",
            listOf(
                Triple("Flat Bench Press", 3, "WEIGHTED"),
                Triple("Incline Bench Press", 3, "WEIGHTED"),
                Triple("Cable Fly Up", 3, "WEIGHTED"),
                Triple("Cable Fly Down", 3, "WEIGHTED"),
                Triple("Chest Machine Fly", 3, "WEIGHTED"),
                Triple("Single-Arm Triceps", 3, "UNILATERAL"),
                Triple("Overhead Triceps", 3, "WEIGHTED"),
                Triple("Reverse-Grip Triceps", 3, "WEIGHTED"),
                Triple("Triceps Pushdown", 3, "WEIGHTED"),
                Triple("Forearms", 3, "WEIGHTED")
            )
        )
        // DAY 3 – LEGS
        addDay(
            3, "Legs",
            listOf(
                Triple("Leg Warm-up", 2, "BODYWEIGHT"),
                Triple("Squat Machine", 3, "WEIGHTED"),
                Triple("Leg Press", 3, "WEIGHTED"),
                Triple("Leg Raises", 3, "WEIGHTED"),
                Triple("Hamstrings", 3, "WEIGHTED"),
                Triple("Glutes", 3, "WEIGHTED"),
                Triple("Calf Raises", 3, "WEIGHTED")
            )
        )
        // DAY 4 – SHOULDERS & ABS
        addDay(
            4, "Shoulders & Abs",
            listOf(
                Triple("Lateral Raises", 3, "WEIGHTED"),
                Triple("Cable Lateral Raises", 3, "UNILATERAL"),
                Triple("Dumbbell Shoulder Press", 3, "WEIGHTED"),
                Triple("Arnold Press", 3, "WEIGHTED"),
                Triple("Front Raises", 3, "WEIGHTED"),
                Triple("Rear Delts", 3, "WEIGHTED"),
                Triple("Forearm Exercise", 3, "WEIGHTED"),
                Triple("Ab Crunches", 3, "BODYWEIGHT"),
                Triple("Russian Twists", 3, "BODYWEIGHT"),
                Triple("Leg Raises", 3, "BODYWEIGHT")
            )
        )
        // DAY 5 – BACK & BICEPS
        addDay(
            5, "Back & Biceps",
            listOf(
                Triple("Leg Warm-up", 2, "BODYWEIGHT"),
                Triple("Pull-ups", 3, "ASSISTED"),
                Triple("Cable Rows", 3, "WEIGHTED"),
                Triple("Wide Cable Rows", 3, "WEIGHTED"),
                Triple("Landmine Rows", 3, "WEIGHTED"),
                Triple("Barbell Rows", 3, "WEIGHTED"),
                Triple("Deadlift", 3, "WEIGHTED"),
                Triple("Lat Pushdown", 3, "WEIGHTED"),
                Triple("Serratus Exercise", 3, "WEIGHTED"),
                Triple("Biceps Curls", 3, "WEIGHTED"),
                Triple("Preacher Curls", 3, "WEIGHTED"),
                Triple("Hammer Curls", 3, "WEIGHTED")
            )
        )
        // DAY 6 – CHEST & TRICEPS
        addDay(
            6, "Chest & Triceps",
            listOf(
                Triple("Dumbbell Chest Fly", 3, "WEIGHTED"),
                Triple("Incline Dumbbell Chest Press", 3, "WEIGHTED"),
                Triple("Cable Fly Up", 3, "WEIGHTED"),
                Triple("Cable Fly Down", 3, "WEIGHTED"),
                Triple("Chest Machine Fly", 3, "WEIGHTED"),
                Triple("Single-Arm Triceps", 3, "UNILATERAL"),
                Triple("Overhead Triceps", 3, "WEIGHTED"),
                Triple("Reverse-Grip Triceps", 3, "WEIGHTED"),
                Triple("Triceps Pushdown", 3, "WEIGHTED"),
                Triple("ABS", 3, "BODYWEIGHT")
            )
        )
    }

    private fun MutableList<SplitExerciseEntity>.addDay(
        dayNumber: Int,
        muscleGroup: String,
        items: List<Triple<String, Int, String>>
    ) {
        items.forEachIndexed { idx, (name, sets, equip) ->
            add(
                SplitExerciseEntity(
                    dayNumber = dayNumber,
                    name = name,
                    muscleGroup = muscleGroup,
                    defaultSets = sets,
                    equipmentType = equip,
                    orderIndex = idx
                )
            )
        }
    }

    // Offline reference food catalog so logging meals works instantaneously without internet
    val foodCatalog = listOf(
        FoodCatalogItemEntity(name = "Chicken Breast (Cooked)", servingGrams = 150, caloriesPer100g = 165.0, proteinPer100g = 31.0, carbsPer100g = 0.0, fatPer100g = 3.6, fiberPer100g = 0.0, isFavorite = true),
        FoodCatalogItemEntity(name = "Whole Eggs (Boiled)", servingGrams = 100, caloriesPer100g = 155.0, proteinPer100g = 13.0, carbsPer100g = 1.1, fatPer100g = 11.0, fiberPer100g = 0.0, isFavorite = true),
        FoodCatalogItemEntity(name = "Egg Whites", servingGrams = 150, caloriesPer100g = 52.0, proteinPer100g = 11.0, carbsPer100g = 0.7, fatPer100g = 0.2, fiberPer100g = 0.0),
        FoodCatalogItemEntity(name = "Whey Protein Isolate", servingGrams = 32, caloriesPer100g = 375.0, proteinPer100g = 84.0, carbsPer100g = 4.0, fatPer100g = 1.5, fiberPer100g = 0.0, isFavorite = true),
        FoodCatalogItemEntity(name = "White Rice (Cooked)", servingGrams = 200, caloriesPer100g = 130.0, proteinPer100g = 2.7, carbsPer100g = 28.0, fatPer100g = 0.3, fiberPer100g = 0.4, isFavorite = true),
        FoodCatalogItemEntity(name = "Rolled Oats", servingGrams = 80, caloriesPer100g = 389.0, proteinPer100g = 16.9, carbsPer100g = 66.3, fatPer100g = 6.9, fiberPer100g = 10.6),
        FoodCatalogItemEntity(name = "Greek Yogurt (0%)", servingGrams = 170, caloriesPer100g = 59.0, proteinPer100g = 10.0, carbsPer100g = 3.6, fatPer100g = 0.4, fiberPer100g = 0.0),
        FoodCatalogItemEntity(name = "Paneer (Low Fat)", servingGrams = 100, caloriesPer100g = 265.0, proteinPer100g = 18.3, carbsPer100g = 1.2, fatPer100g = 20.8, fiberPer100g = 0.0),
        FoodCatalogItemEntity(name = "Salmon Fillet", servingGrams = 150, caloriesPer100g = 208.0, proteinPer100g = 20.4, carbsPer100g = 0.0, fatPer100g = 13.4, fiberPer100g = 0.0),
        FoodCatalogItemEntity(name = "Sweet Potato (Baked)", servingGrams = 150, caloriesPer100g = 90.0, proteinPer100g = 2.0, carbsPer100g = 20.7, fatPer100g = 0.2, fiberPer100g = 3.3),
        FoodCatalogItemEntity(name = "Banana", servingGrams = 120, caloriesPer100g = 89.0, proteinPer100g = 1.1, carbsPer100g = 22.8, fatPer100g = 0.3, fiberPer100g = 2.6),
        FoodCatalogItemEntity(name = "Peanut Butter", servingGrams = 32, caloriesPer100g = 588.0, proteinPer100g = 25.0, carbsPer100g = 20.0, fatPer100g = 50.0, fiberPer100g = 6.0),
        FoodCatalogItemEntity(name = "Almonds", servingGrams = 28, caloriesPer100g = 579.0, proteinPer100g = 21.2, carbsPer100g = 21.6, fatPer100g = 49.9, fiberPer100g = 12.5),
        FoodCatalogItemEntity(name = "Broccoli (Steamed)", servingGrams = 150, caloriesPer100g = 35.0, proteinPer100g = 2.4, carbsPer100g = 7.2, fatPer100g = 0.4, fiberPer100g = 3.3),
        FoodCatalogItemEntity(name = "Whole Milk", servingGrams = 250, caloriesPer100g = 61.0, proteinPer100g = 3.2, carbsPer100g = 4.8, fatPer100g = 3.3, fiberPer100g = 0.0),
        FoodCatalogItemEntity(name = "Avocado", servingGrams = 100, caloriesPer100g = 160.0, proteinPer100g = 2.0, carbsPer100g = 8.5, fatPer100g = 14.7, fiberPer100g = 6.7),
        FoodCatalogItemEntity(name = "Sourdough Bread", servingGrams = 60, caloriesPer100g = 272.0, proteinPer100g = 10.7, carbsPer100g = 51.9, fatPer100g = 1.9, fiberPer100g = 2.4),
        FoodCatalogItemEntity(name = "Dal / Lentils (Cooked)", servingGrams = 200, caloriesPer100g = 116.0, proteinPer100g = 9.0, carbsPer100g = 20.1, fatPer100g = 0.4, fiberPer100g = 7.9)
    )

    val dailyMotivations = listOf(
        "Consistency beats intensity. Show up and own today.",
        "One focused set at a time. Stronger than yesterday.",
        "Track every rep, trust the process, enjoy the craft.",
        "Small daily deposits compound into unmistakable strength.",
        "Control the eccentric, breathe deep, chase clean form.",
        "Discipline today creates freedom and power tomorrow.",
        "Recovery is where the muscle actually grows. Honor it."
    )

    val mealTypes = listOf("Breakfast", "Lunch", "Evening Snacks", "Dinner", "Extra")
}
