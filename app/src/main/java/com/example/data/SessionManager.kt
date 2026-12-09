package com.example.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.runBlocking
import okhttp3.Cookie
import okhttp3.CookieJar
import okhttp3.HttpUrl
import org.json.JSONArray
import org.json.JSONObject

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "shri_sanatanam_prefs")

class SessionManager(private val context: Context) {

    companion object {
        private val KEY_LANG = stringPreferencesKey("app_lang")
        private val KEY_ONBOARDING_DONE = booleanPreferencesKey("onboarding_done")
        private val KEY_IS_LOGGED_IN = booleanPreferencesKey("is_logged_in")
        private val KEY_COOKIES_JSON = stringPreferencesKey("http_cookies_json")
        private val KEY_LAST_IDENTIFIER = stringPreferencesKey("last_identifier")
        private val KEY_USER_NAME = stringPreferencesKey("user_display_name")
        private val KEY_USER_USERNAME = stringPreferencesKey("user_username")
        private val KEY_USER_PHOTO = stringPreferencesKey("user_photo")
        private val KEY_USER_CAPTION = stringPreferencesKey("user_caption")
    }

    val languageFlow: Flow<String> = context.dataStore.data.map { prefs ->
        prefs[KEY_LANG] ?: "hi"
    }

    val isLoggedInFlow: Flow<Boolean> = context.dataStore.data.map { prefs ->
        prefs[KEY_IS_LOGGED_IN] ?: false
    }

    val onboardingDoneFlow: Flow<Boolean> = context.dataStore.data.map { prefs ->
        prefs[KEY_ONBOARDING_DONE] ?: false
    }

    val headerUserFlow: Flow<HeaderUserSummary> = context.dataStore.data.map { prefs ->
        HeaderUserSummary(
            isLoggedIn = prefs[KEY_IS_LOGGED_IN] ?: false,
            displayName = prefs[KEY_USER_NAME] ?: "सनातन सदस्य",
            username = prefs[KEY_USER_USERNAME] ?: "",
            photoUrl = prefs[KEY_USER_PHOTO] ?: "https://shrisanatanam.com/shri-sanatanam-logo.png",
            caption = prefs[KEY_USER_CAPTION] ?: "सदस्य"
        )
    }

    suspend fun getLanguage(): String = languageFlow.first()

    suspend fun setLanguage(lang: String) {
        context.dataStore.edit { it[KEY_LANG] = lang }
    }

    suspend fun isOnboardingDone(): Boolean = onboardingDoneFlow.first()

    suspend fun setOnboardingDone(done: Boolean) {
        context.dataStore.edit { it[KEY_ONBOARDING_DONE] = done }
    }

    suspend fun isLoggedIn(): Boolean = isLoggedInFlow.first()

    suspend fun setLoggedIn(loggedIn: Boolean, identifier: String = "") {
        context.dataStore.edit { prefs ->
            prefs[KEY_IS_LOGGED_IN] = loggedIn
            if (identifier.isNotBlank()) {
                prefs[KEY_LAST_IDENTIFIER] = identifier
            }
        }
    }

    suspend fun updateHeaderSummary(
        displayName: String,
        username: String,
        photoUrl: String,
        caption: String
    ) {
        context.dataStore.edit { prefs ->
            prefs[KEY_USER_NAME] = displayName
            prefs[KEY_USER_USERNAME] = username
            prefs[KEY_USER_PHOTO] = photoUrl
            prefs[KEY_USER_CAPTION] = caption
        }
    }

    suspend fun clearSession() {
        context.dataStore.edit { prefs ->
            prefs[KEY_IS_LOGGED_IN] = false
            prefs.remove(KEY_COOKIES_JSON)
            prefs.remove(KEY_USER_NAME)
            prefs.remove(KEY_USER_USERNAME)
            prefs.remove(KEY_USER_PHOTO)
            prefs.remove(KEY_USER_CAPTION)
        }
    }

    suspend fun saveCookies(cookies: List<Cookie>) {
        val arr = JSONArray()
        cookies.forEach { c ->
            val obj = JSONObject().apply {
                put("name", c.name)
                put("value", c.value)
                put("expiresAt", c.expiresAt)
                put("domain", c.domain)
                put("path", c.path)
                put("secure", c.secure)
                put("httpOnly", c.httpOnly)
                put("hostOnly", c.hostOnly)
            }
            arr.put(obj)
        }
        context.dataStore.edit { it[KEY_COOKIES_JSON] = arr.toString() }
    }

    fun loadCookiesSync(): MutableList<Cookie> {
        val list = mutableListOf<Cookie>()
        val raw = runBlocking { context.dataStore.data.first()[KEY_COOKIES_JSON] } ?: return list
        try {
            val arr = JSONArray(raw)
            val now = System.currentTimeMillis()
            for (i in 0 until arr.length()) {
                val obj = arr.getJSONObject(i)
                val expiresAt = obj.optLong("expiresAt", Long.MAX_VALUE)
                if (expiresAt < now) continue
                val domain = obj.optString("domain", "shrisanatanam.com")
                val builder = Cookie.Builder()
                    .name(obj.getString("name"))
                    .value(obj.getString("value"))
                    .expiresAt(expiresAt)
                    .path(obj.optString("path", "/"))
                if (obj.optBoolean("hostOnly", false)) {
                    builder.hostOnlyDomain(domain)
                } else {
                    builder.domain(domain)
                }
                if (obj.optBoolean("secure", false)) builder.secure()
                if (obj.optBoolean("httpOnly", false)) builder.httpOnly()
                list.add(builder.build())
            }
        } catch (_: Exception) {
        }
        return list
    }
}

data class HeaderUserSummary(
    val isLoggedIn: Boolean = false,
    val displayName: String = "सनातन सदस्य",
    val username: String = "",
    val photoUrl: String = "https://shrisanatanam.com/shri-sanatanam-logo.png",
    val caption: String = "सदस्य"
)

class PersistentCookieJar(private val sessionManager: SessionManager) : CookieJar {
    private val cache: MutableList<Cookie> = sessionManager.loadCookiesSync()

    @Synchronized
    override fun saveFromResponse(url: HttpUrl, cookies: List<Cookie>) {
        cookies.forEach { incoming ->
            cache.removeAll { it.name == incoming.name && it.domain == incoming.domain && it.path == incoming.path }
            if (incoming.expiresAt > System.currentTimeMillis()) {
                cache.add(incoming)
            }
        }
        val snapshot = cache.toList()
        runBlocking {
            sessionManager.saveCookies(snapshot)
        }
    }

    @Synchronized
    override fun loadForRequest(url: HttpUrl): List<Cookie> {
        val now = System.currentTimeMillis()
        cache.removeAll { it.expiresAt < now }
        return cache.filter { it.matches(url) }
    }

    @Synchronized
    fun clear() {
        cache.clear()
    }
}
