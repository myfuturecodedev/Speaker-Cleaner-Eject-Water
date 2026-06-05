package com.futurecode.speakercleanerejectwater.model
data class LanguageModel(
    val languageCode: String,
    val nativeName: Int,
    val localizedCountry: Int,
    val flagIconRes: Int,
    var isSelected: Boolean = false,
    val isSuggested: Boolean = false
)



//    val languageCode: String,
//    val nativeName: Int,       // Changed from String to Int
//    val localizedCountry: Int,    // Changed from String to Int
//    val flagIconRes: Int,
//    val isSelected: Boolean = false,
//    var isSuggested: Boolean = false