package week11.st991708434.finalproject.model

data class UserPreferences(
    val dietaryPreferences: List<DietaryType> = emptyList(),
    val allergies: List<Allergen> = emptyList(),
    val medicalConditions: List<MedicalCondition> = emptyList(),
    val healthGoals: List<HealthGoal> = emptyList(),
    val favoriteCuisines: List<CuisineType> = emptyList(),
    val cookingTimePreference: CookingTime = CookingTime.THIRTY_TO_SIXTY,
    val skillLevel: SkillLevel = SkillLevel.INTERMEDIATE,
    val servingSizePreference: ServingSize = ServingSize.TWO_PEOPLE,
    val excludedIngredients: List<String> = emptyList()
)

enum class DietaryType(val displayName: String) {
    OMNIVORE("Omnivore"),
    VEGETARIAN("Vegetarian"),
    VEGAN("Vegan"),
    PESCATARIAN("Pescatarian"),
    KETO("Keto"),
    PALEO("Paleo"),
    MEDITERRANEAN("Mediterranean"),
    LOW_CARB("Low Carb"),
    GLUTEN_FREE("Gluten Free")
}

enum class Allergen(val displayName: String) {
    PEANUTS("Peanuts"),
    TREE_NUTS("Tree Nuts"),
    DAIRY("Dairy"),
    EGGS("Eggs"),
    SHELLFISH("Shellfish"),
    SOY("Soy"),
    WHEAT("Wheat"),
    FISH("Fish"),
    SESAME("Sesame"),
    GLUTEN("Gluten")
}

enum class MedicalCondition(val displayName: String) {
    DIABETES_TYPE_1("Diabetes Type 1"),
    DIABETES_TYPE_2("Diabetes Type 2"),
    HYPERTENSION("Hypertension"),
    CELIAC("Celiac Disease"),
    GERD("GERD"),
    KIDNEY_DISEASE("Kidney Disease"),
    HEART_DISEASE("Heart Disease"),
    NONE("None")
}

enum class HealthGoal(val displayName: String) {
    WEIGHT_LOSS("Weight Loss"),
    MUSCLE_GAIN("Muscle Gain"),
    MAINTENANCE("Maintenance"),
    ENERGY_BOOST("Energy Boost"),
    HEART_HEALTH("Heart Health")
}

enum class CuisineType(val displayName: String) {
    ITALIAN("Italian"),
    MEXICAN("Mexican"),
    ASIAN("Asian"),
    MEDITERRANEAN("Mediterranean"),
    INDIAN("Indian"),
    AMERICAN("American"),
    MIDDLE_EASTERN("Middle Eastern"),
    FRENCH("French")
}

enum class CookingTime(val displayName: String) {
    UNDER_15("Under 15 min"),
    FIFTEEN_TO_THIRTY("15-30 min"),
    THIRTY_TO_SIXTY("30-60 min"),
    OVER_ONE_HOUR("Over 1 hour")
}

enum class SkillLevel(val displayName: String) {
    BEGINNER("Beginner"),
    INTERMEDIATE("Intermediate"),
    ADVANCED("Advanced")
}

enum class ServingSize(val displayName: String) {
    ONE("1 person"),
    TWO_PEOPLE("2 people"),
    THREE_TO_FOUR("3-4 people"),
    FIVE_PLUS("5+ people")
}
