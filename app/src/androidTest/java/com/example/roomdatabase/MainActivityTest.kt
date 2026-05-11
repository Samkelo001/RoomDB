package com.example.roomdatabase

import androidx.test.espresso.Espresso.onView
import androidx.test.espresso.action.ViewActions.*
import androidx.test.espresso.assertion.ViewAssertions.matches
import androidx.test.espresso.matcher.ViewMatchers.*
import androidx.test.ext.junit.rules.ActivityScenarioRule
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class MainActivityTest {

    @get:Rule
    val activityRule = ActivityScenarioRule(MainActivity::class.java)

    @Test
    fun testAddUserAndNavigate() {
        // Fill in the form
        onView(withId(R.id.etFirstName)).perform(typeText("Jane"), closeSoftKeyboard())
        onView(withId(R.id.etLastName)).perform(typeText("Smith"), closeSoftKeyboard())
        onView(withId(R.id.etEmail)).perform(typeText("jane.smith@example.com"), closeSoftKeyboard())

        // Click Add Button
        onView(withId(R.id.btnAdd)).perform(click())

        // Verify fields are cleared
        onView(withId(R.id.etFirstName)).check(matches(withText("")))

        // Click Show Users Button
        onView(withId(R.id.btnShowUsers)).perform(click())

        // Check if we are on the UserList screen (checking for the RecyclerView)
        onView(withId(R.id.recyclerview)).check(matches(isDisplayed()))
    }
}
