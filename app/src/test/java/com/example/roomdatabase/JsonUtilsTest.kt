package com.example.roomdatabase

import org.junit.Assert.assertEquals
import org.junit.Test

class JsonUtilsTest {

    @Test
    fun testUserConversion() {
        val jsonUtils = JsonUtils()
        val user = UserEntity("Jane", "Doe", "jane@example.com")
        
        val json = jsonUtils.userToJson(user)
        val convertedUser = jsonUtils.jsonToUser(json)
        
        assertEquals(user.firstName, convertedUser.firstName)
        assertEquals(user.email, convertedUser.email)
    }
}
