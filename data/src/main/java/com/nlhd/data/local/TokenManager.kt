package com.nlhd.data.local

import android.content.Context
import com.nlhd.domain.repository.TokenRepository
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class TokenManager @Inject constructor(
    @ApplicationContext context: Context
) : TokenRepository {
    private val prefs = context.getSharedPreferences("auth_prefs", Context.MODE_PRIVATE)

    override fun saveToken(token: String) {
        prefs.edit().putString("token", token).apply()
    }

    override fun getToken(): String? {
        return prefs.getString("token", null)
    }

    override fun clearToken() {
        prefs.edit().remove("token").apply()
    }
}
