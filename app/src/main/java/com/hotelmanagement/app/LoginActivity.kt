package com.hotelmanagement.app

import android.content.Context
import android.content.Intent
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.EditText
import android.widget.ProgressBar
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

class LoginActivity : AppCompatActivity() {

    private var isLoginMode = true

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val sharedPref = getSharedPreferences("hotel_pref", Context.MODE_PRIVATE)
        val token = sharedPref.getString("JWT_TOKEN", null)
        if (token != null) {
            navigateToMain()
            return
        }

        setContentView(R.layout.activity_login)

        val etName = findViewById<EditText>(R.id.etName)
        val etEmail = findViewById<EditText>(R.id.etEmail)
        val etPassword = findViewById<EditText>(R.id.etPassword)
        val btnAction = findViewById<Button>(R.id.btnAction)
        val tvSwitchAction = findViewById<TextView>(R.id.tvSwitchAction)
        val progressBar = findViewById<ProgressBar>(R.id.progressBar)
        val tvServerSettings = findViewById<TextView>(R.id.tvServerSettings)

        tvSwitchAction.setOnClickListener {
            isLoginMode = !isLoginMode
            if (isLoginMode) {
                etName.visibility = View.GONE
                btnAction.text = "Login"
                tvSwitchAction.text = "Don't have an account? Register"
            } else {
                etName.visibility = View.VISIBLE
                btnAction.text = "Register"
                tvSwitchAction.text = "Already have an account? Login"
            }
        }

        tvServerSettings.setOnClickListener {
            showServerSettingsDialog()
        }

        btnAction.setOnClickListener {
            val name = etName.text.toString().trim()
            val email = etEmail.text.toString().trim()
            val password = etPassword.text.toString().trim()

            if (email.isEmpty() || password.isEmpty() || (!isLoginMode && name.isEmpty())) {
                Toast.makeText(this, "Please fill in all required fields", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            // --- MOCK LOGIN BYPASS ---
            if (isLoginMode) {
                if (email == "admin@hotel.com" && password == "admin123") {
                    mockLogin("admin", sharedPref)
                    return@setOnClickListener
                } else if (email == "staff@hotel.com" && password == "staff123") {
                    mockLogin("receptionist", sharedPref)
                    return@setOnClickListener
                }
            }
            // -------------------------

            if (!isWifiConnected()) {
                Toast.makeText(this, "WiFi not connected. Use mock accounts for offline testing.", Toast.LENGTH_LONG).show()
                return@setOnClickListener
            }

            val user = User(name = name, email = email, password = password)
            progressBar.visibility = View.VISIBLE
            btnAction.isEnabled = false

            val api = ApiClient.apiService

            if (isLoginMode) {
                api.loginUser(user).enqueue(object : Callback<LoginResponse> {
                    override fun onResponse(call: Call<LoginResponse>, response: Response<LoginResponse>) {
                        progressBar.visibility = View.GONE
                        btnAction.isEnabled = true
                        if (response.isSuccessful && response.body() != null) {
                            val loginResponse = response.body()!!
                            with(sharedPref.edit()) {
                                putString("JWT_TOKEN", loginResponse.token)
                                putString("USER_ROLE", loginResponse.role)
                                apply()
                            }
                            Toast.makeText(this@LoginActivity, "Login Successful", Toast.LENGTH_SHORT).show()
                            navigateToMain()
                        } else {
                            val errorMsg = response.errorBody()?.string() ?: response.message()
                            Toast.makeText(this@LoginActivity, "Login Failed: $errorMsg", Toast.LENGTH_LONG).show()
                        }
                    }

                    override fun onFailure(call: Call<LoginResponse>, t: Throwable) {
                        progressBar.visibility = View.GONE
                        btnAction.isEnabled = true
                        Toast.makeText(this@LoginActivity, "Network Error: ${t.localizedMessage}", Toast.LENGTH_LONG).show()
                    }
                })
            } else {
                api.registerUser(user).enqueue(object : Callback<User> {
                    override fun onResponse(call: Call<User>, response: Response<User>) {
                        progressBar.visibility = View.GONE
                        btnAction.isEnabled = true
                        if (response.isSuccessful) {
                            Toast.makeText(this@LoginActivity, "Registration Successful! Please login.", Toast.LENGTH_LONG).show()
                            tvSwitchAction.performClick()
                        } else {
                            val errorMsg = response.errorBody()?.string() ?: response.message()
                            Toast.makeText(this@LoginActivity, "Registration Failed: $errorMsg", Toast.LENGTH_LONG).show()
                        }
                    }

                    override fun onFailure(call: Call<User>, t: Throwable) {
                        progressBar.visibility = View.GONE
                        btnAction.isEnabled = true
                        Toast.makeText(this@LoginActivity, "Network Error: ${t.localizedMessage}", Toast.LENGTH_LONG).show()
                    }
                })
            }
        }
    }

    private fun mockLogin(role: String, sharedPref: android.content.SharedPreferences) {
        with(sharedPref.edit()) {
            putString("JWT_TOKEN", "mock_token_for_offline_testing")
            putString("USER_ROLE", role)
            apply()
        }
        Toast.makeText(this, "Offline Login Successful ($role)", Toast.LENGTH_SHORT).show()
        navigateToMain()
    }

    private fun isWifiConnected(): Boolean {
        val connectivityManager = getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager
        val network = connectivityManager.activeNetwork ?: return false
        val capabilities = connectivityManager.getNetworkCapabilities(network) ?: return false
        return capabilities.hasTransport(NetworkCapabilities.TRANSPORT_WIFI)
    }

    private fun showServerSettingsDialog() {
        val input = EditText(this)
        val sharedPref = getSharedPreferences("hotel_pref", Context.MODE_PRIVATE)
        val currentUrl = sharedPref.getString("CUSTOM_BASE_URL", "http://10.0.2.2:5001/api/")
        input.setText(currentUrl)
        
        AlertDialog.Builder(this)
            .setTitle("Server Configuration")
            .setMessage("Default Emulator IP: 10.0.2.2\nUsing Port: 5001")
            .setView(input)
            .setPositiveButton("Save") { _, _ ->
                val newUrl = input.text.toString().trim()
                if (newUrl.isNotEmpty()) {
                    ApiClient.updateBaseUrl(newUrl, this)
                    Toast.makeText(this, "Server updated", Toast.LENGTH_SHORT).show()
                }
            }
            .setNegativeButton("Cancel", null)
            .show()
    }

    private fun navigateToMain() {
        val intent = Intent(this, MainActivity::class.java)
        startActivity(intent)
        finish()
    }
}
