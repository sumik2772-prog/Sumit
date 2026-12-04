package com.example.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.data.model.AppLanguage
import com.example.data.model.AppThemePreset
import com.example.data.model.PlanConfig
import com.example.data.model.PlanType
import com.example.data.model.RestaurantProfile
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "srgo_prefs")

class PreferencesRepository(private val context: Context) {

    private object Keys {
        val MONTHLY_PRICE = intPreferencesKey("monthly_price")
        val YEARLY_PRICE = intPreferencesKey("yearly_price")
        val RECEIVER_UPI_ID = stringPreferencesKey("receiver_upi_id")
        val RECEIVER_NAME = stringPreferencesKey("receiver_name")
        val EVENT_OFFER_ENABLED = booleanPreferencesKey("event_offer_enabled")
        val EVENT_OFFER_NAME = stringPreferencesKey("event_offer_name")
        val EVENT_DISCOUNT_PERCENT = intPreferencesKey("event_discount_percent")
        val FIRST_TIME_OFFER_ENABLED = booleanPreferencesKey("first_time_offer_enabled")
        val FIRST_TIME_DISCOUNT_PERCENT = intPreferencesKey("first_time_discount_percent")

        val PROFILE_NAME = stringPreferencesKey("profile_name")
        val PROFILE_OWNER_NAME = stringPreferencesKey("profile_owner_name")
        val PROFILE_MOBILE = stringPreferencesKey("profile_mobile")
        val PROFILE_EMAIL = stringPreferencesKey("profile_email")
        val PROFILE_PASSWORD = stringPreferencesKey("profile_password")
        val PROFILE_UPI_ID = stringPreferencesKey("profile_upi_id")
        val PROFILE_ADDRESS = stringPreferencesKey("profile_address")
        val PROFILE_CITY = stringPreferencesKey("profile_city")
        val PROFILE_GST_FSSAI = stringPreferencesKey("profile_gst_fssai")
        val PROFILE_RESTAURANT_PHOTO_PATH = stringPreferencesKey("profile_restaurant_photo_path")
        val PROFILE_IS_SUBSCRIBED = booleanPreferencesKey("profile_is_subscribed")
        val PROFILE_HAS_EVER_SUBSCRIBED = booleanPreferencesKey("profile_has_ever_subscribed")
        val PROFILE_PLAN_TYPE = stringPreferencesKey("profile_plan_type")
        val PROFILE_EXPIRY = stringPreferencesKey("profile_expiry")
        val PROFILE_IS_LOGGED_IN = booleanPreferencesKey("profile_is_logged_in")
        val MENU_SEEDED = booleanPreferencesKey("menu_seeded")
        val QR_CODES_SEEDED = booleanPreferencesKey("qr_codes_seeded")
        val APP_THEME = stringPreferencesKey("app_theme")
        val APP_LANGUAGE = stringPreferencesKey("app_language")
    }

    val planConfig: Flow<PlanConfig> = context.dataStore.data.map { prefs ->
        PlanConfig(
            monthlyPrice = prefs[Keys.MONTHLY_PRICE] ?: 499,
            yearlyPrice = prefs[Keys.YEARLY_PRICE] ?: 4999,
            receiverUpiId = prefs[Keys.RECEIVER_UPI_ID] ?: "9572873396-2@axl",
            receiverName = prefs[Keys.RECEIVER_NAME] ?: "Sumit Kumar Prasad",
            eventOfferEnabled = prefs[Keys.EVENT_OFFER_ENABLED] ?: false,
            eventOfferName = prefs[Keys.EVENT_OFFER_NAME] ?: "Special Event Offer",
            eventDiscountPercent = prefs[Keys.EVENT_DISCOUNT_PERCENT] ?: 20,
            firstTimeOfferEnabled = prefs[Keys.FIRST_TIME_OFFER_ENABLED] ?: true,
            firstTimeDiscountPercent = prefs[Keys.FIRST_TIME_DISCOUNT_PERCENT] ?: 25
        )
    }

    val restaurantProfile: Flow<RestaurantProfile> = context.dataStore.data.map { prefs ->
        val planRaw = prefs[Keys.PROFILE_PLAN_TYPE]
        val planType = planRaw?.let { raw -> PlanType.entries.firstOrNull { it.name == raw } }
        val isSub = prefs[Keys.PROFILE_IS_SUBSCRIBED] ?: false
        RestaurantProfile(
            name = prefs[Keys.PROFILE_NAME] ?: "Sumitfood",
            ownerName = prefs[Keys.PROFILE_OWNER_NAME] ?: "Sumit Kumar Prasad",
            mobile = prefs[Keys.PROFILE_MOBILE] ?: "9572873396",
            email = prefs[Keys.PROFILE_EMAIL] ?: "owner@srgo.in",
            password = prefs[Keys.PROFILE_PASSWORD] ?: "1234",
            upiId = prefs[Keys.PROFILE_UPI_ID] ?: "9572873396-2@axl",
            address = prefs[Keys.PROFILE_ADDRESS] ?: "",
            city = prefs[Keys.PROFILE_CITY] ?: "Patna",
            gstOrFssai = prefs[Keys.PROFILE_GST_FSSAI] ?: "",
            restaurantPhotoPath = prefs[Keys.PROFILE_RESTAURANT_PHOTO_PATH] ?: "",
            isSubscribed = isSub,
            hasEverSubscribed = prefs[Keys.PROFILE_HAS_EVER_SUBSCRIBED] ?: isSub,
            planType = planType,
            subscriptionExpiry = prefs[Keys.PROFILE_EXPIRY],
            isLoggedIn = prefs[Keys.PROFILE_IS_LOGGED_IN] ?: false
        )
    }

    val appTheme: Flow<AppThemePreset> = context.dataStore.data.map { prefs ->
        val raw = prefs[Keys.APP_THEME]
        AppThemePreset.entries.firstOrNull { it.name == raw } ?: AppThemePreset.SAFFRON_LIGHT
    }

    val appLanguage: Flow<AppLanguage> = context.dataStore.data.map { prefs ->
        val raw = prefs[Keys.APP_LANGUAGE]
        AppLanguage.entries.firstOrNull { it.name == raw } ?: AppLanguage.HINDI
    }

    val isMenuSeeded: Flow<Boolean> = context.dataStore.data.map { prefs ->
        prefs[Keys.MENU_SEEDED] ?: false
    }

    suspend fun markMenuSeeded() {
        context.dataStore.edit { prefs ->
            prefs[Keys.MENU_SEEDED] = true
        }
    }

    val isQrCodesSeeded: Flow<Boolean> = context.dataStore.data.map { prefs ->
        prefs[Keys.QR_CODES_SEEDED] ?: false
    }

    suspend fun markQrCodesSeeded() {
        context.dataStore.edit { prefs ->
            prefs[Keys.QR_CODES_SEEDED] = true
        }
    }

    suspend fun saveAppTheme(themePreset: AppThemePreset) {
        context.dataStore.edit { prefs ->
            prefs[Keys.APP_THEME] = themePreset.name
        }
    }

    suspend fun saveAppLanguage(language: AppLanguage) {
        context.dataStore.edit { prefs ->
            prefs[Keys.APP_LANGUAGE] = language.name
        }
    }

    suspend fun savePlanConfig(config: PlanConfig) {
        context.dataStore.edit { prefs ->
            prefs[Keys.MONTHLY_PRICE] = config.monthlyPrice
            prefs[Keys.YEARLY_PRICE] = config.yearlyPrice
            prefs[Keys.RECEIVER_UPI_ID] = config.receiverUpiId
            prefs[Keys.RECEIVER_NAME] = config.receiverName
            prefs[Keys.EVENT_OFFER_ENABLED] = config.eventOfferEnabled
            prefs[Keys.EVENT_OFFER_NAME] = config.eventOfferName
            prefs[Keys.EVENT_DISCOUNT_PERCENT] = config.eventDiscountPercent
            prefs[Keys.FIRST_TIME_OFFER_ENABLED] = config.firstTimeOfferEnabled
            prefs[Keys.FIRST_TIME_DISCOUNT_PERCENT] = config.firstTimeDiscountPercent
        }
    }

    suspend fun saveProfile(profile: RestaurantProfile) {
        context.dataStore.edit { prefs ->
            prefs[Keys.PROFILE_NAME] = profile.name
            prefs[Keys.PROFILE_OWNER_NAME] = profile.ownerName
            prefs[Keys.PROFILE_MOBILE] = profile.mobile
            prefs[Keys.PROFILE_EMAIL] = profile.email
            prefs[Keys.PROFILE_PASSWORD] = profile.password
            prefs[Keys.PROFILE_UPI_ID] = profile.upiId
            prefs[Keys.PROFILE_ADDRESS] = profile.address
            prefs[Keys.PROFILE_CITY] = profile.city
            prefs[Keys.PROFILE_GST_FSSAI] = profile.gstOrFssai
            prefs[Keys.PROFILE_RESTAURANT_PHOTO_PATH] = profile.restaurantPhotoPath
            prefs[Keys.PROFILE_IS_SUBSCRIBED] = profile.isSubscribed
            prefs[Keys.PROFILE_HAS_EVER_SUBSCRIBED] = profile.hasEverSubscribed
            if (profile.planType != null) {
                prefs[Keys.PROFILE_PLAN_TYPE] = profile.planType.name
            } else {
                prefs.remove(Keys.PROFILE_PLAN_TYPE)
            }
            if (profile.subscriptionExpiry != null) {
                prefs[Keys.PROFILE_EXPIRY] = profile.subscriptionExpiry
            } else {
                prefs.remove(Keys.PROFILE_EXPIRY)
            }
            prefs[Keys.PROFILE_IS_LOGGED_IN] = profile.isLoggedIn
        }
    }

    suspend fun saveRestaurantPhotoPath(path: String) {
        context.dataStore.edit { prefs ->
            prefs[Keys.PROFILE_RESTAURANT_PHOTO_PATH] = path
        }
    }

    suspend fun setLoggedIn(loggedIn: Boolean) {
        context.dataStore.edit { prefs ->
            prefs[Keys.PROFILE_IS_LOGGED_IN] = loggedIn
        }
    }
}
