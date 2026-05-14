package com.example.roomdatabase

import androidx.lifecycle.LiveData

class Repository(private val Dao: Dao) {

    val readAllData: LiveData<List<User>> = Dao.readAllData()

    suspend fun addUser(user: User): Long {
        return Dao.addUser(user)
    }
}