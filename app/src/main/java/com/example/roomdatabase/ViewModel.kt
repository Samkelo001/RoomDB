package com.example.roomdatabase

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class ViewModel(application: Application) : AndroidViewModel(application) {
    val readAllData: LiveData<List<User>>
    private val repository:Repository

    init {
        val Dao = Database.getDatabase(application).Dao()
        repository = Repository(Dao)
        readAllData = repository.readAllData
    }

    suspend fun addUser(user: User): Long {
        return repository.addUser(user)
    }
}
