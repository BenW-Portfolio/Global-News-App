package com.example.android_news_app

import android.content.Context
import android.content.SharedPreferences
import com.google.android.gms.maps.model.LatLng

class PreferenceManager(context: Context) {

    private val sharedPreferences: SharedPreferences =
        context.getSharedPreferences("NewsAppPrefs", Context.MODE_PRIVATE)

    companion object {
        const val KEY_SEARCH_TERM = "search_term"
        const val KEY_TOP_HEADLINE_CATEGORY = "top_headline_category"
        const val KEY_MAP_LAT = "map_lat"
        const val KEY_MAP_LNG = "map_lng"
    }

    fun saveSearchTerm(term: String) {
        sharedPreferences.edit().putString(KEY_SEARCH_TERM, term).apply()
    }

    fun getSearchTerm(): String {
        return sharedPreferences.getString(KEY_SEARCH_TERM, "") ?: ""
    }

    fun saveTopHeadlineCategory(category: String) {
        sharedPreferences.edit().putString(KEY_TOP_HEADLINE_CATEGORY, category).apply()
    }

    fun getTopHeadlineCategory(defaultCategory: String): String {
        return sharedPreferences.getString(KEY_TOP_HEADLINE_CATEGORY, defaultCategory) ?: defaultCategory
    }

    fun saveMapLocation(latLng: LatLng) {
        sharedPreferences.edit().apply {
            putFloat(KEY_MAP_LAT, latLng.latitude.toFloat())
            putFloat(KEY_MAP_LNG, latLng.longitude.toFloat())
            apply()
        }
    }

    fun getMapLocation(): LatLng? {
        val lat = sharedPreferences.getFloat(KEY_MAP_LAT, -999f)
        val lng = sharedPreferences.getFloat(KEY_MAP_LNG, -999f)
        return if (lat != -999f && lng != -999f) {
            LatLng(lat.toDouble(), lng.toDouble())
        } else {
            null
        }
    }
}