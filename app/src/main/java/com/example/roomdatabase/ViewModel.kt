package com.example.roomdatabase

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.viewModelScope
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

    fun addUser (user:User){
        viewModelScope.launch(Dispatchers.IO) {
            repository.addUser(user)
        }
    }
}
