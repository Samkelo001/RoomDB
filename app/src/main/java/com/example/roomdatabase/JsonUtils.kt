package com.example.roomdatabase

import android.content.Context
import com.google.gson.Gson

class JsonUtils {

    private val gson = Gson()

    fun userToJson(user: UserEntity): String {
        return gson.toJson(user)
    }

    fun jsonToUser(json: String): UserEntity {
        return gson.fromJson(json, UserEntity::class.java)

    }

    fun saveUserToPreferences(context: Context, user: UserEntity) {
        val json = userToJson(user)
        val sharedPreferences = context.getSharedPreferences("UserPreferences", Context.MODE_PRIVATE)
        with(sharedPreferences.edit()) {
            putString("user", json)
            apply()
        }

    }

    fun getUserFromPreferences(context: Context): UserEntity? {
        val sharedPreferences = context.getSharedPreferences("UserPreferences", Context.MODE_PRIVATE)
        val json = sharedPreferences.getString("user", null)
        return json?.let { jsonToUser(it) }
    }

    fun getRawJsonFromPreferences(context: Context): String? {
        val sharedPreferences = context.getSharedPreferences("UserPreferences", Context.MODE_PRIVATE)
        return sharedPreferences.getString("user", null)
    }
}
