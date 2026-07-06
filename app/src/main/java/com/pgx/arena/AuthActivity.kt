package com.pgx.arena

import android.content.Intent
import android.os.Bundle
import android.widget.*
import androidx.appcompat.app.AppCompatActivity

class AuthActivity : AppCompatActivity() {

    private lateinit var emailInput: EditText
    private lateinit var passwordInput: EditText
    private lateinit var displayNameInput: EditText
    private lateinit var inGameNameInput: EditText
    private lateinit var gameIdInput: EditText
    private lateinit var btnAuth: Button
    private lateinit var btnSwitch: Button
    private lateinit var profileSection: LinearLayout
    private lateinit var btnSkip: Button
    private var isLogin = true

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_auth)

        emailInput = findViewById(R.id.authEmail)
        passwordInput = findViewById(R.id.authPassword)
        displayNameInput = findViewById(R.id.authDisplayName)
        inGameNameInput = findViewById(R.id.authInGameName)
        gameIdInput = findViewById(R.id.authGameId)
        btnAuth = findViewById(R.id.btnAuth)
        btnSwitch = findViewById(R.id.btnSwitchAuth)
        profileSection = findViewById(R.id.profileSection)
        btnSkip = findViewById(R.id.btnSkip)

        if (UserManager.isLoggedIn) {
            showProfileSection()
        }

        btnAuth.setOnClickListener { doAuth() }
        btnSwitch.setOnClickListener {
            isLogin = !isLogin
            btnAuth.text = if (isLogin) "LOGIN" else "REGISTER"
            btnSwitch.text = if (isLogin) "Switch to Register" else "Switch to Login"
        }

        btnSkip.setOnClickListener { saveProfile() }

        findViewById<ImageView>(R.id.btnBack).setOnClickListener { finish() }
    }

    private fun doAuth() {
        val email = emailInput.text.toString().trim()
        val pass = passwordInput.text.toString().trim()
        if (email.isEmpty() || pass.isEmpty()) {
            Toast.makeText(this, "Fill all fields", Toast.LENGTH_SHORT).show()
            return
        }
        btnAuth.isEnabled = false
        if (isLogin) {
            UserManager.login(email, pass) { success, error ->
                runOnUiThread {
                    btnAuth.isEnabled = true
                    if (success) {
                        showProfileSection()
                    } else {
                        Toast.makeText(this, error ?: "Login failed", Toast.LENGTH_SHORT).show()
                    }
                }
            }
        } else {
            UserManager.register(email, pass) { success, error ->
                runOnUiThread {
                    btnAuth.isEnabled = true
                    if (success) {
                        showProfileSection()
                    } else {
                        Toast.makeText(this, error ?: "Registration failed", Toast.LENGTH_SHORT).show()
                    }
                }
            }
        }
    }

    private fun showProfileSection() {
        profileSection.visibility = android.view.View.VISIBLE
        emailInput.visibility = android.view.View.GONE
        passwordInput.visibility = android.view.View.GONE
        btnAuth.visibility = android.view.View.GONE
        btnSwitch.visibility = android.view.View.GONE

        UserManager.getProfile { profile ->
            runOnUiThread {
                if (profile != null) {
                    displayNameInput.setText(profile.displayName)
                    inGameNameInput.setText(profile.inGameName)
                    gameIdInput.setText(profile.gameId)
                }
            }
        }
    }

    private fun saveProfile() {
        val displayName = displayNameInput.text.toString().trim()
        val inGameName = inGameNameInput.text.toString().trim()
        val gameId = gameIdInput.text.toString().trim()
        if (displayName.isEmpty() || inGameName.isEmpty()) {
            Toast.makeText(this, "Display name and In-Game name required", Toast.LENGTH_SHORT).show()
            return
        }
        val profile = UserProfile(
            uid = UserManager.currentUserId ?: "",
            email = UserManager.currentUserEmail ?: "",
            displayName = displayName,
            inGameName = inGameName,
            gameId = gameId
        )
        UserManager.saveProfile(profile) { success ->
            runOnUiThread {
                if (success) {
                    Toast.makeText(this, "Profile saved!", Toast.LENGTH_SHORT).show()
                    setResult(RESULT_OK)
                    finish()
                } else {
                    Toast.makeText(this, "Failed to save", Toast.LENGTH_SHORT).show()
                }
            }
        }
    }
}
