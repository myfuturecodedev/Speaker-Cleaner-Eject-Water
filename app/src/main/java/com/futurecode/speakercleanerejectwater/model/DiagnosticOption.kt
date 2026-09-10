package com.futurecode.speakercleanerejectwater.model

data class DiagnosticOption(
    val id: Int,
    val text: String,
    val iconResId: Int,
    var isSelected: Boolean = false
)

data class DiagnosticPageModel(
    val titleLine1: String,
    val titleLine2: String,
    val description: String,
    val illustrationResId: Int,
    val options: List<DiagnosticOption>,
    val isMultiSelect: Boolean = false
)