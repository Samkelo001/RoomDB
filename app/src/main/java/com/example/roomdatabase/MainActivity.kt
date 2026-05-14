package com.example.roomdatabase

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.lifecycleScope
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.database.ValueEventListener
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class MainActivity : AppCompatActivity() {
    private lateinit var mUserViewModel: ViewModel

    private lateinit var database: FirebaseDatabase

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_main)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }
        mUserViewModel = ViewModelProvider(this)[ViewModel::class.java]

        database = FirebaseDatabase.getInstance(
            "https://room-database-a3a00-default-rtdb.europe-west1.firebasedatabase.app")

        val btn = findViewById<Button>(R.id.btnAdd)
        btn.setOnClickListener {
            insertDataToDatabase()
        }
        val btn2 = findViewById<Button>(R.id.btnShowUsers)
        btn2.setOnClickListener {
            val intent = Intent(this, UserList::class.java)
            startActivity(intent)
        }

        findViewById<Button>(R.id.btnSearch).setOnClickListener {
            val name = findViewById<EditText>(R.id.etFirstName).text.toString()
            if (name.isNotEmpty()) {
                getUserFromDB(name)
            } else {
                Toast.makeText(this, "Enter a name to search", Toast.LENGTH_SHORT).show()
            }
        }

        val btnShowPref = findViewById<Button>(R.id.btnShowPref)
        val tvJsonDisplay = findViewById<TextView>(R.id.tvJsonDisplay)

        btnShowPref.setOnClickListener {
            val rawJson = JsonUtils().getRawJsonFromPreferences(this)
            if (rawJson != null) {
                tvJsonDisplay.text = rawJson
                Toast.makeText(this, "JSON Loaded", Toast.LENGTH_SHORT).show()
            } else {
                tvJsonDisplay.text = "No user saved in preferences"
                Toast.makeText(this, "No user saved in preferences", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun inputCheck(firstName: String, lastName: String, email: String): Boolean {
        return !(firstName.isEmpty() || lastName.isEmpty() || email.isEmpty())
    }

    private fun insertDataToDatabase() {
        val etFirstName = findViewById<EditText>(R.id.etFirstName)
        val etLastName = findViewById<EditText>(R.id.etLastName)
        val etEmail = findViewById<EditText>(R.id.etEmail)

        val firstName = etFirstName.text.toString()
        val lastName = etLastName.text.toString()
        val email = etEmail.text.toString()

        if(inputCheck(firstName, lastName, email)){
            val user = User(firstName, lastName, email)

            lifecycleScope.launch(Dispatchers.IO) {
                // 1. Insert into Room and get the generated ID
                val newId = mUserViewModel.addUser(user)

                // 2. Create a copy of the user with the actual ID
                val userWithId = user.copy(id = newId.toInt())

                // 3. Insert into Firebase with the REAL ID
                val myRef = database.getReference("users")
                myRef.push().setValue(userWithId)
                    .addOnSuccessListener {
                        Toast.makeText(this@MainActivity, "Successfully added to Firebase!", Toast.LENGTH_SHORT).show()
                    }
                    .addOnFailureListener {
                        Toast.makeText(this@MainActivity, "Firebase Error: ${it.message}", Toast.LENGTH_LONG).show()
                    }

                withContext(Dispatchers.Main) {
                    Toast.makeText(this@MainActivity, "Successfully added!", Toast.LENGTH_LONG).show()
                    etFirstName.text.clear()
                    etLastName.text.clear()
                    etEmail.text.clear()
                }
            }
        }else {
            Toast.makeText(this, "Please fill out all fields.", Toast.LENGTH_LONG).show()
        }

    }

    private fun getUserFromDB(userName: String) {
        // Search in Room
        lifecycleScope.launch(Dispatchers.IO) {
            val userDao = Database.getDatabase(this@MainActivity).Dao()
            val user = userDao.getAllUsers().firstOrNull { it.firstName == userName }

            user?.let {
                val userEntity = UserEntity(it.firstName, it.lastName, it.email)
                JsonUtils().saveUserToPreferences(this@MainActivity, userEntity)

                withContext(Dispatchers.Main) {
                    Toast.makeText(
                        this@MainActivity, "User found in Room: ${it.firstName}",
                        Toast.LENGTH_SHORT
                    ).show()
                }
            }
        }

        // Search in Firebase
        val myRef = database.getReference("users")
        myRef.orderByChild("firstName").equalTo(userName).addListenerForSingleValueEvent(object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                if (snapshot.exists()) {
                    for (userSnapshot in snapshot.children) {
                        val user = userSnapshot.getValue(User::class.java)
                        user?.let {
                            val userEntity = UserEntity(it.firstName, it.lastName, it.email)
                            JsonUtils().saveUserToPreferences(this@MainActivity, userEntity)
                            Toast.makeText(this@MainActivity, "User found in Firebase: ${it.firstName}", Toast.LENGTH_SHORT).show()
                        }
                        break // Just take the first match
                    }
                } else {
                    Toast.makeText(this@MainActivity, "User not found in Firebase", Toast.LENGTH_SHORT).show()
                }
            }

            override fun onCancelled(error: DatabaseError) {
                Toast.makeText(this@MainActivity, "Firebase Search Error: ${error.message}", Toast.LENGTH_SHORT).show()
            }
        })
    }

}
