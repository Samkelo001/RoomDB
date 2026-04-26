package com.example.roomdatabase

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.lifecycle.ViewModelProvider
import kotlin.jvm.java

class MainActivity : AppCompatActivity() {
    private lateinit var mUserViewModel: ViewModel

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_main)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }
        mUserViewModel = ViewModelProvider(this).get(ViewModel::class.java)

        val btn = findViewById<Button>(R.id.btnAdd)
        btn.setOnClickListener {
            insertDataToDatabase()
        }
        val btn2 = findViewById<Button>(R.id.btnShowUsers)
        btn2.setOnClickListener {
            val intent = Intent(this, UserList::class.java)
            startActivity(intent)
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
            mUserViewModel.addUser(user)
            Toast.makeText(this, "Successfully added!", Toast.LENGTH_LONG).show()
            etFirstName.text.clear()
            etLastName.text.clear()
            etEmail.text.clear()
        }else {
            Toast.makeText(this, "Please fill out all fields.", Toast.LENGTH_LONG).show()
        }

    }

}
