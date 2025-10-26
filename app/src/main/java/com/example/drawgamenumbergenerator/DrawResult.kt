package com.example.drawgamenumbergenerator

import com.google.firebase.database.Exclude
import com.google.firebase.database.PropertyName

data class DrawResult(
    // Private properties to receive ANY type of data (String or List) from Firebase.
    // The @PropertyName annotation links this property to the "main_numbers" key in Firebase.
    @get:PropertyName("main_numbers") @set:PropertyName("main_numbers")
    var mainNumbersRaw: Any? = null,

    @get:PropertyName("extra_numbers") @set:PropertyName("extra_numbers")
    var extraNumbersRaw: Any? = null
) {
    // Public getters that will be used by our app's code (e.g., in the adapter).
    // These getters will safely convert the raw data into the List<Long> we need.
    @get:Exclude
    val main_numbers: List<Long>
        get() = convertToList(mainNumbersRaw)

    @get:Exclude
    val extra_numbers: List<Long>
        get() = convertToList(extraNumbersRaw)

    // @Exclude tells Firebase to ignore these fields during serialization/deserialization.
    @get:Exclude
    var lotteryName: String = ""

    @get:Exclude
    var drawDate: String = ""

    // Helper function to perform the safe conversion.
    private fun convertToList(data: Any?): List<Long> {
        return when (data) {
            // If the data is already a list (correct format), just use it.
            is List<*> -> data.mapNotNull { (it as? Number)?.toLong() }
            // If it's a string (incorrect format), split it and convert to a list.
            is String -> {
                if (data.isBlank()) {
                    emptyList()
                } else {
                    data.split(",", " ").mapNotNull { it.trim().toLongOrNull() }
                }
            }
            // If it's null or some other type, return an empty list.
            else -> emptyList()
        }
    }

    // Default constructor required by Firebase.
    constructor() : this(null, null)
}
