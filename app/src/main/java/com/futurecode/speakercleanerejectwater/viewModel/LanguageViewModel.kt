package com.futurecode.speakercleanerejectwater.viewModel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import com.futurecode.speakercleanerejectwater.R
import com.futurecode.speakercleanerejectwater.model.LanguageModel
import com.futurecode.speakercleanerejectwater.utils.PrefManager
class LanguageViewModel(application: Application) : AndroidViewModel(application) {

    private val prefManager = PrefManager.get(application)
    private val masterLanguageList = mutableListOf<LanguageModel>()
    private var currentSearchQuery: String = ""

    private val _uiLanguageList = MutableLiveData<List<LanguageModel>>()
    val uiLanguageList: LiveData<List<LanguageModel>> = _uiLanguageList

    private val _selectedLanguage = MutableLiveData<LanguageModel?>()
    val selectedLanguage: LiveData<LanguageModel?> = _selectedLanguage

    init {
        loadMockLanguages()
    }

    private fun loadMockLanguages() {
        val savedLanguageCode = prefManager.selectedLanguage

        val baseLanguages = listOf(
            LanguageModel("en", R.string.lang_name_en, R.string.lang_country_us, R.drawable.ic_flag_us, isSuggested = true),
            LanguageModel("vi", R.string.lang_name_vi, R.string.lang_country_vn, R.drawable.ic_flag_vn, isSuggested = true),
            LanguageModel("ko", R.string.lang_name_ko, R.string.lang_country_kr, R.drawable.ic_flag_kr),
            LanguageModel("id", R.string.lang_name_id, R.string.lang_country_id, R.drawable.ic_flag_id),
            LanguageModel("hi", R.string.lang_name_hi, R.string.lang_country_in, R.drawable.ic_flag_in),
            LanguageModel("es", R.string.lang_name_es, R.string.lang_country_es, R.drawable.ic_flag_es),
            LanguageModel("fr", R.string.lang_name_fr, R.string.lang_country_fr, R.drawable.ic_flag_fr),
            LanguageModel("de", R.string.lang_name_de, R.string.lang_country_de, R.drawable.ic_flag_de),
            LanguageModel("ja", R.string.lang_name_ja, R.string.lang_country_jp, R.drawable.ic_flag_jp),
            LanguageModel("den", R.string.lang_name_da, R.string.lang_country_dk, R.drawable.ic_flag_den),
            LanguageModel("gr", R.string.lang_name_el, R.string.lang_country_gr, R.drawable.ic_flag_gr)
        )

        val targetMatch = baseLanguages.find { it.languageCode == savedLanguageCode }

        if (targetMatch != null) {
            targetMatch.isSelected = true
        } else {
            baseLanguages.firstOrNull()?.isSelected = true
        }

        masterLanguageList.clear()
        masterLanguageList.addAll(baseLanguages)

        _selectedLanguage.value = masterLanguageList.find { it.isSelected }
        applyCurrentFilterAndEmit()
    }

    fun selectLanguage(target: LanguageModel) {
        masterLanguageList.forEach { it.isSelected = (it.languageCode == target.languageCode) }
        _selectedLanguage.value = target
        applyCurrentFilterAndEmit()
    }

    // ✅ Cleaned up gateway: Updates the query and processes the list using AndroidViewModel Context
    fun filterLanguages(query: String) {
        currentSearchQuery = query
        applyCurrentFilterAndEmit()
    }

    // ✅ Optimized: Private internal worker function resolves resources safely using the application layer context
    private fun applyCurrentFilterAndEmit() {
        if (currentSearchQuery.isBlank()) {
            _uiLanguageList.value = ArrayList(masterLanguageList)
        } else {
            // Get the application level context safely
            val context = getApplication<Application>()

            val filtered = masterLanguageList.filter {
                val nativeNameString = context.getString(it.nativeName)
                val countryString = context.getString(it.localizedCountry)

                nativeNameString.contains(currentSearchQuery, ignoreCase = true) ||
                        countryString.contains(currentSearchQuery, ignoreCase = true)
            }
            _uiLanguageList.value = ArrayList(filtered)
        }
    }
}