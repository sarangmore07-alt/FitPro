package com.example.data

object CuratedDishes {
    val all: List<AiDishSuggestion> = listOf(
        AiDishSuggestion(
            name = "Tandoori Chicken Quinoa Power Bowl",
            mealType = MealType.LUNCH,
            proteinGrams = 48,
            calories = 540,
            carbsGrams = 46,
            fatGrams = 16,
            prepMinutes = 22,
            tag = "Chef's High-Protein",
            description = "Smoky spiced chicken breast over fluffy quinoa with cooling Greek yogurt mint raita and cucumber crunch.",
            ingredients = listOf(
                "180g chicken breast, cubed",
                "100g Greek yogurt",
                "1 tsp tandoori masala, turmeric & lemon juice",
                "1 cup cooked quinoa",
                "1/2 cucumber & cherry tomatoes"
            ),
            steps = listOf(
                "Marinate chicken in half the Greek yogurt, lemon juice, and tandoori spices for 15 min.",
                "Air-fry or pan-sear chicken on high heat for 8-10 minutes until lightly charred.",
                "Serve over warm quinoa with sliced cucumber, tomatoes, and mint yogurt drizzle."
            )
        ),
        AiDishSuggestion(
            name = "Crispy Masala Paneer & Edamame Skillet",
            mealType = MealType.DINNER,
            proteinGrams = 41,
            calories = 510,
            carbsGrams = 32,
            fatGrams = 22,
            prepMinutes = 18,
            tag = "Vegetarian Hero",
            description = "Golden seared low-fat paneer tossed with shelled edamame, bell peppers, and zesty ginger-garlic glaze.",
            ingredients = listOf(
                "160g firm low-fat paneer, diced",
                "1 cup shelled edamame",
                "1 red bell pepper, sliced",
                "1 tbsp soy sauce & crushed black pepper",
                "1 tsp olive oil & grated ginger"
            ),
            steps = listOf(
                "Sear paneer cubes in olive oil until edges turn crisp and golden.",
                "Toss in edamame, ginger, and bell pepper; stir-fry 4 minutes.",
                "Splash soy sauce and black pepper, cook 1 minute, and serve hot."
            )
        ),
        AiDishSuggestion(
            name = "Blueberry Cottage Cheese Protein Pancakes",
            mealType = MealType.BREAKFAST,
            proteinGrams = 36,
            calories = 420,
            carbsGrams = 44,
            fatGrams = 9,
            prepMinutes = 12,
            tag = "Morning Muscle",
            description = "Fluffy blender pancakes packed with slow-digesting casein and whey without any chalky protein aftertaste.",
            ingredients = listOf(
                "3/4 cup low-fat cottage cheese",
                "1/2 cup rolled oats",
                "2 eggs + 2 egg whites",
                "1/2 cup fresh blueberries",
                "1/2 tsp cinnamon & vanilla"
            ),
            steps = listOf(
                "Blend cottage cheese, oats, eggs, egg whites, cinnamon, and vanilla until silky smooth.",
                "Pour onto a lightly oiled skillet over medium-low heat and dot with blueberries.",
                "Flip once bubbles form and cook 2 more minutes per side."
            )
        ),
        AiDishSuggestion(
            name = "Miso-Glazed Salmon & Black Bean Crunch",
            mealType = MealType.DINNER,
            proteinGrams = 44,
            calories = 560,
            carbsGrams = 38,
            fatGrams = 24,
            prepMinutes = 20,
            tag = "Omega Recovery",
            description = "Caramelized Atlantic salmon paired with fiber-rich black beans, avocado lime slaw, and toasted sesame.",
            ingredients = listOf(
                "170g salmon fillet",
                "1 tbsp white miso paste + 1 tsp honey",
                "3/4 cup rinsed black beans",
                "1 cup shredded cabbage",
                "1/2 lime & sesame seeds"
            ),
            steps = listOf(
                "Brush salmon with miso paste, honey, and a splash of warm water.",
                "Broil or air-fry at 200C for 9-11 minutes until flaky and glazed.",
                "Serve beside lime-tossed cabbage slaw and warm seasoned black beans."
            )
        ),
        AiDishSuggestion(
            name = "Spicy Egg Bhurji Stuffed Moong Chilla",
            mealType = MealType.BREAKFAST,
            proteinGrams = 34,
            calories = 390,
            carbsGrams = 34,
            fatGrams = 12,
            prepMinutes = 15,
            tag = "Try Something New",
            description = "Savory golden lentil crepe folded around fluffy turmeric-chili scrambled eggs for unbeatable morning protein.",
            ingredients = listOf(
                "3/4 cup soaked yellow moong dal",
                "2 whole eggs + 2 egg whites",
                "1/4 cup chopped onion, tomato & cilantro",
                "1/2 tsp turmeric & green chili",
                "1 tsp ghee or olive oil"
            ),
            steps = listOf(
                "Blend soaked moong dal with ginger and water into a pourable batter.",
                "Scramble eggs with onion, tomato, turmeric, and green chili until fluffy.",
                "Cook a thin moong chilla on a skillet, fill with egg bhurji, fold and enjoy."
            )
        ),
        AiDishSuggestion(
            name = "Roasted Chickpea & Tempeh Tahini Wrap",
            mealType = MealType.LUNCH,
            proteinGrams = 35,
            calories = 520,
            carbsGrams = 50,
            fatGrams = 18,
            prepMinutes = 16,
            tag = "Plant Power",
            description = "Smoky crisp tempeh strips and paprika chickpeas wrapped in a whole-grain tortilla with lemon tahini.",
            ingredients = listOf(
                "120g tempeh, sliced into strips",
                "1/2 cup chickpeas, patted dry",
                "1 tsp smoked paprika & cumin",
                "1 high-protein whole wheat wrap",
                "1 tbsp tahini + lemon juice + spinach"
            ),
            steps = listOf(
                "Roast or pan-crisp tempeh and chickpeas with smoked paprika and cumin.",
                "Whisk tahini with lemon juice and warm water until creamy.",
                "Layer spinach, crispy tempeh, chickpeas, and drizzle inside the wrap."
            )
        ),
        AiDishSuggestion(
            name = "Chocolate Peanut Skyr Recovery Cup",
            mealType = MealType.SNACK,
            proteinGrams = 29,
            calories = 290,
            carbsGrams = 22,
            fatGrams = 9,
            prepMinutes = 5,
            tag = "5-Min Post-Workout",
            description = "Thick Icelandic skyr whipped with dark cocoa and powdered peanut butter—tastes like mousse, hits like a shake.",
            ingredients = listOf(
                "200g plain Icelandic skyr or Greek yogurt",
                "1.5 tbsp powdered peanut butter",
                "1 tbsp unsweetened cocoa powder",
                "1 tsp honey or maple syrup",
                "Sliced banana or cacao nibs"
            ),
            steps = listOf(
                "Whip skyr, powdered peanut butter, cocoa, and honey together until glossy.",
                "Top with banana slices or crunchy cacao nibs and chill 2 minutes."
            )
        ),
    )

    fun forPreference(preference: DietPreference): List<AiDishSuggestion> {
        return when (preference) {
            DietPreference.OMNIVORE -> all
            DietPreference.EGGETARIAN -> all.filter {
                !it.name.contains("Chicken", true) && !it.name.contains("Salmon", true)
            }
            DietPreference.VEGETARIAN -> all.filter {
                !it.name.contains("Chicken", true) &&
                    !it.name.contains("Salmon", true) &&
                    !it.name.contains("Egg", true)
            }
            DietPreference.PESCATARIAN -> all.filter { !it.name.contains("Chicken", true) }
            DietPreference.VEGAN -> all.filter {
                it.tag == "Plant Power" || it.name.contains("Tempeh", true)
            }.ifEmpty { all.takeLast(2) }
        }
    }
}
