package com.example.data

data class FoodItem(
    val name: String,
    val nameTamil: String,
    val calories: Double,  // kcal
    val protein: Double,   // g
    val carbs: Double,     // g
    val fats: Double,      // g
    val fiber: Double = 0.0,
    val sugar: Double = 0.0,
    val sodium: Double = 0.0,
    val defaultQuantity: Double,
    val defaultUnit: String // "g", "cup", "piece", "serving", "tbsp", "pieces", "plate"
)

data class Recipe(
    val name: String,
    val nameTamil: String,
    val description: String,
    val descriptionTamil: String,
    val prepTimeMinutes: Int,
    val calories: Double,
    val protein: Double,
    val carbs: Double,
    val fats: Double,
    val fiber: Double,
    val ingredients: List<String>,
    val ingredientsTamil: List<String>,
    val instructions: List<String>,
    val instructionsTamil: List<String>
)

object SouthIndianFoodDb {
    val foods = listOf(
        FoodItem("Idli", "இட்லி", 40.0, 1.0, 8.0, 0.1, 0.5, 0.1, 120.0, 1.0, "piece"),
        FoodItem("Dosa / Plain Dosa", "தோசை", 120.0, 2.0, 24.0, 3.0, 1.2, 0.2, 180.0, 1.0, "piece"),
        FoodItem("Masala Dosa", "மசாலா தோசை", 250.0, 4.0, 38.0, 8.0, 2.5, 0.5, 320.0, 1.0, "piece"),
        FoodItem("Sambar Dosa", "சாம்பார் தோசை", 220.0, 5.0, 35.0, 5.0, 3.0, 1.5, 450.0, 1.0, "serving"),
        FoodItem("Rava Dosa", "ரவா தோசை", 180.0, 3.0, 28.0, 6.0, 1.5, 0.3, 240.0, 1.0, "piece"),
        FoodItem("Pongal / Ven Pongal", "பொங்கல்", 350.0, 8.0, 55.0, 12.0, 4.0, 0.5, 400.0, 1.0, "cup"),
        FoodItem("Parotta", "பரோட்டா", 260.0, 6.0, 45.0, 8.0, 2.0, 1.0, 320.0, 1.0, "piece"),
        FoodItem("Sambar", "சாம்பார்", 110.0, 4.0, 15.0, 3.5, 3.0, 2.0, 500.0, 1.0, "cup"),
        FoodItem("Rasam", "இரசம்", 60.0, 1.5, 8.0, 2.0, 1.0, 1.0, 450.0, 1.0, "cup"),
        FoodItem("White Rice (Cooked)", "வெள்ளை சாதம்", 200.0, 4.0, 44.0, 0.4, 1.0, 0.0, 5.0, 1.0, "cup"),
        FoodItem("Mushroom Stir Fry", "காளான் வறுவல்", 120.0, 4.0, 8.0, 6.0, 2.0, 2.0, 250.0, 1.0, "cup"),
        FoodItem("Chicken Breast (Cooked)", "கோழி நெஞ்சுக்கறி", 165.0, 31.0, 0.0, 3.6, 0.0, 0.0, 70.0, 100.0, "g"),
        FoodItem("Chicken Curry", "கோழிக் குழம்பு", 320.0, 24.0, 12.0, 18.0, 2.0, 3.0, 650.0, 1.0, "cup"),
        FoodItem("Fish Fry (South Indian)", "மீன் வறுவல்", 180.0, 22.0, 4.0, 10.0, 0.5, 0.2, 400.0, 1.0, "piece"),
        FoodItem("Paneer Butter Masala", "பன்னீர் பட்டர் மசாலா", 340.0, 12.0, 10.0, 28.0, 1.5, 4.0, 520.0, 1.0, "cup"),
        FoodItem("Paneer Tikka (South style)", "பன்னீர் டிக்கா", 250.0, 15.0, 8.0, 18.0, 1.0, 2.0, 350.0, 1.0, "serving"),
        FoodItem("Soya Chunks Curry", "சோயா மீல்ஸ் குழம்பு", 180.0, 18.0, 12.0, 6.0, 5.0, 1.5, 30.0, 1.0, "cup"),
        FoodItem("Chicken Biryani", "சிக்கன் பிரியாணி", 550.0, 22.0, 70.0, 18.0, 3.0, 2.0, 750.0, 1.0, "plate"),
        FoodItem("Mutton Biryani", "மட்டன் பிரியாணி", 620.0, 25.0, 68.0, 24.0, 3.0, 2.0, 800.0, 1.0, "plate"),
        FoodItem("Veg Biryani / Pulao", "காய்கறி பிரியாணி", 420.0, 8.0, 72.0, 10.0, 5.0, 3.0, 600.0, 1.0, "plate"),
        FoodItem("Mixed Vegetable Poriyal", "காய்கறி பொரியல்", 85.0, 2.5, 10.0, 4.0, 3.5, 2.5, 150.0, 1.0, "cup"),
        FoodItem("Medhu Vada / Ulundhu Vada", "மெது வடை", 95.0, 2.2, 12.0, 4.5, 1.5, 0.1, 150.0, 1.0, "piece"),
        FoodItem("Masala Vada / Paruppu Vada", "மசாலா வடை", 110.0, 3.0, 14.0, 5.0, 2.5, 0.2, 180.0, 1.0, "piece"),
        FoodItem("Appam", "ஆப்பம்", 120.0, 2.0, 22.0, 2.5, 0.8, 4.0, 110.0, 1.0, "piece"),
        FoodItem("Idiyappam", "இடியாப்பம்", 150.0, 3.0, 32.0, 0.5, 1.0, 0.2, 80.0, 2.0, "pieces"),
        FoodItem("Coconut Chutney", "தேங்காய் சட்னி", 120.0, 2.0, 4.0, 11.0, 2.0, 0.5, 220.0, 2.0, "tbsp"),
        FoodItem("Tomato Chutney", "தக்காளி சட்னி", 45.0, 1.0, 6.0, 2.0, 1.5, 2.5, 200.0, 2.0, "tbsp"),
        FoodItem("Muru Keerai Poriyal (Spinach)", "முருங்கைக்கீரை பொரியல்", 90.0, 4.0, 8.0, 5.0, 4.0, 1.0, 120.0, 1.0, "cup"),
        FoodItem("Kootu (Cabbage / Chow-Chow)", "கூட்டு", 110.0, 4.5, 14.0, 4.0, 3.0, 2.0, 320.0, 1.0, "cup"),
        FoodItem("Filter Coffee", "பில்டர் காபி", 75.0, 2.5, 9.0, 3.0, 0.0, 8.0, 40.0, 1.0, "cup")
    )

    val recipes = listOf(
        Recipe(
            name = "High-Fiber Semolina & Oats Idli",
            nameTamil = "உயர் நார்ச்சத்து ஓட்ஸ் இட்லி",
            description = "Light, fluffy, steamed oat cakes made with rolled oats, fine semolina and mixed vegetables for high fiber and high energy.",
            descriptionTamil = "நார்ச்சத்து மற்றும் ஆற்றல் நிறைந்த, ஓட்ஸ், ரவை மற்றும் காய்கறிகள் கொண்டு செய்யப்படும் மென்மையான ஆவி பறக்கும் இட்லி.",
            prepTimeMinutes = 20,
            calories = 190.0,
            protein = 6.2,
            carbs = 34.0,
            fats = 2.5,
            fiber = 4.5,
            ingredients = listOf(
                "1 cup Rolled Oats (powdered)",
                "1/2 cup Semolina (Rava)",
                "1/2 cup Low-Fat Curd (Yogurt)",
                "1/2 cup grated Carrot & French Beans",
                "A pinch of cooking soda or Fruit Salt",
                "Mustard seeds, curry leaves, and ginger for tempering"
            ),
            ingredientsTamil = listOf(
                "1 கப் நல்ல ஓட்ஸ் பொடி",
                "1/2 கப் ரவை",
                "1/2 கப் குறைந்த கொழுப்புள்ள தயிர்",
                "1/2 கப் துருவிய கேரட் மற்றும் பீன்ஸ்",
                "ஒரு சிட்டிகை ஆப்ப சோடா",
                "தாளிக்க கடுகு, கறிவேப்பிலை, இஞ்சி"
            ),
            instructions = listOf(
                "Dry roast oats powder and semolina separately for 3 mins.",
                "In a mixing bowl, combine roasted oats, semolina, yogurt, chopped green chilies, grated carrot, Beans, ginger and 1 cup of water. Let it rest for 15 minutes.",
                "Verify the consistency (add extra water if too dry, it should be idli batter consistency). Add salt and a pinch of baking soda just before steaming.",
                "Pour batter into grease-brushed idli plates. Steam cook for 10-12 minutes inside idli cooker on medium-high heat.",
                "Remove and serve hot with Tomato Chutney and Rasam."
            ),
            instructionsTamil = listOf(
                "பொடிசெய்த ஓட்ஸ் மற்றும் ரவையை தனித்தனியே 3 நிமிடங்கள் வறுக்கவும்.",
                "ஒரு கிண்ணத்தில் வறுத்த ஓட்ஸ், ரவை, தயிர், கேரட், பீன்ஸ், இஞ்சி மற்றும் 1 கப் தண்ணீர் சேர்த்து நன்கு கலந்து 15 நிமிடங்கள் ஊறவைக்கவும்.",
                "இட்லி மாவு பதத்திற்கு தண்ணீர் சேர்க்கவும். சமைப்பதற்கு முன் உப்பு மற்றும் சோடா சேர்க்கவும்.",
                "இட்லி தட்டுகளில் மாவை ஊற்றி, நெய் அல்லது எண்ணெய் தடவி, 10-12 நிமிடங்கள் வேகவைக்கவும்.",
                "தக்காளி சட்னி அல்லது ரசத்தோடு சூடாக பரிமாறவும்."
            )
        ),
        Recipe(
            name = "Iron-Rich Ragi (Finger Millet) Dosa",
            nameTamil = "இரும்புச்சத்து நிறைந்த கேழ்வரகு தோசை",
            description = "Crispy thin millet crepe packed with iron, calcium, and complex nutrients representing the finest core grain of rustic Tamil cuisine.",
            descriptionTamil = "இரும்புச்சத்து, கால்சியம் மற்றும் உடலுக்குத் தேவையான ஊட்டச்சத்துக்கள் நிறைந்த கேழ்வரகு மற்றும் உளுந்து கொண்டு செய்யப்படும் மொறுமொறுப்பான தோசை.",
            prepTimeMinutes = 15,
            calories = 210.0,
            protein = 5.0,
            carbs = 42.0,
            fats = 3.2,
            fiber = 5.8,
            ingredients = listOf(
                "1 cup Ragi Flour (Finger Millet)",
                "1/2 cup Rice Flour or Whole Wheat Flour",
                "1/4 cup Sour Buttermilk",
                "1 small Red Onion (finely chopped)",
                "1 green chili and ginger (grated)",
                "Fresh coriander leaves and curry leaves"
            ),
            ingredientsTamil = listOf(
                "1 கப் கேழ்வரகு (ராகி) மாவு",
                "1/2 கப் பச்சரிசி மாவு அல்லது கோதுமை மாவு",
                "1/4 கப் புளித்த மோர்",
                "1 சிறிய வெங்காயம் (நறுக்கியது)",
                "1 பச்சை மிளகாய் மற்றும் இஞ்சி துருவியது",
                "கொத்தமல்லி மற்றும் கறிவேப்பிலை"
            ),
            instructions = listOf(
                "In a large bowl, whisk ragi flour, rice flour, sour buttermilk, chopped onions, coriander, curry leaves, chili, grated ginger, and salt with 2 cups of water.",
                "The batter should be very thin and watery (like Rava Dosa consistency). Rest the batter for 10 minutes.",
                "Heat a non-stick tawa. Splash the thin batter from the outside of the pan towards the center, filling large holes.",
                "Drizzle 1/2 tsp of cold-pressed sesame oil along the edges. Cook on medium-high heat until the base turns crisp and golden brown (about 3 mins).",
                "No need to flip, fold and serve with Pudina (Mint) chutney or Coconut Chutney."
            ),
            instructionsTamil = listOf(
                "ஒரு பாத்திரத்தில் ராகி மாவு, அரிசி மாவு, புளித்த மோர், வெங்காயம், கொத்தமல்லி, கறிவேப்பிலை, மிளகாய், இஞ்சி, உப்பு மற்றும் 2 கப் தண்ணீர் சேர்த்து நன்கு கலக்கவும்.",
                "மாவு மிகவும் நீர்க்க (ரவா தோசை பதத்தில்) இருக்க வேண்டும். 10 நிமிடங்கள் ஊறவைக்கவும்.",
                "தோசைக் கல்லை சூடாக்கி, மாவை வெளியில் இருந்து உள்ளே தெளிப்பது போல் ஊற்றவும்.",
                "சுற்றிலும் 1/2 தேக்கரண்டி நல்லெண்ணெய் ஊற்றி, மிதமான தீயில் மொறுமொறுப்பாகும் வரை 3 நிமிடங்கள் வேகவிடவும்.",
                "திருப்பி போட தேவையில்லை, அப்படியே எடுத்து புதினா சட்னியுடன் பரிமாறவும்."
            )
        ),
        Recipe(
            name = "High Protein Paneer & Moong Dal Pongal",
            nameTamil = "உயர் புரத பன்னீர் மற்றும் பாசிப்பருப்பு பொங்கல்",
            description = "A healthy macro-balanced spin-off on traditional Ven Pongal, replacing fat with light moong dal and air-roasted paneer protein blocks.",
            descriptionTamil = "பாரம்பரிய வெண் பொங்கலின் ஆரோக்கியமான வடிவம். கொழுப்புக்கு பதிலாக பாசிப்பருப்பு மற்றும் வதக்கிய பன்னீர் சேர்க்கப்பட்டு புரதம் அதிகரிக்கப்பட்டுள்ளது.",
            prepTimeMinutes = 25,
            calories = 310.0,
            protein = 15.5,
            carbs = 40.0,
            fats = 8.0,
            fiber = 3.8,
            ingredients = listOf(
                "1/2 cup Yellow Moong Dal",
                "1/2 cup Brown Rice or Broken Wheat (Dalia)",
                "100g Fresh Paneer (cubed into small bites)",
                "1 tsp Cumin Seeds & Whole Black Peppercorns",
                "1 tsp Ginger (grated) and sliced cashew nuts (optional)",
                "1 tsp Ghee"
            ),
            ingredientsTamil = listOf(
                "1/2 கப் பாசிப்பருப்பு",
                "1/2 கப் பழுப்பு அரிசி அல்லது உடைத்த கோதுமை",
                "100 கிராம் புதிய பன்னீர் துண்டுகள்",
                "1 தேக்கரண்டி சீரகம் மற்றும் மிளகு",
                "1 தேக்கரண்டி இஞ்சி துருவியது, முந்திரி (தேவைப்பட்டால்)",
                "1 தேக்கரண்டி நெய்"
            ),
            instructions = listOf(
                "Dry roast Moong dal in a pressure cooker until fragrant. Rinse and add brown rice/broken wheat, cumin seeds, grated ginger, and 3.5 cups of water.",
                "Cook for 4 whistles until extremely soft and mashable. Mash light with a wooden spoon.",
                "In a secondary pan, heat 1 tsp of ghee. Toast pepper, cumin, ginger, and small paneer cubes until paneer is lightly golden.",
                "Mix the toasted paneer tempering into the mashed pongal. Stir in salt thoroughly.",
                "Serve hot with piping hot Sambar and Tomato chutney."
            ),
            instructionsTamil = listOf(
                "பாசிப்பருப்பை குக்கரில் பொன்னிறமாக வறுத்து, பழுப்பு அரிசி/கோதுமை, சீரகம், இஞ்சி மற்றும் 3.5 கப் தண்ணீர் சேர்த்து குழைய வேகவைக்கவும் (4 விசில்).",
                "கரண்டியால் நன்கு மசித்துக்கொள்ளவும்.",
                "மற்றொரு கடாயில் 1 தேக்கரண்டி நெய் ஊற்றி மிளகு, சீரகம், இஞ்சி, மற்றும் பன்னீர் துண்டுகளை பொன்னிறமாக வறுக்கவும்.",
                "வறுத்த பன்னீர் கலவையையும் உப்பையும் வெந்த பொங்கலில் சேர்த்து நன்கு கிளறவும்.",
                "சாம்பார் மற்றும் தக்காளி சட்னியுடன் சூடாக பரிமாறவும்."
            )
        )
    )
}
