package com.example.cropadvisorysystem

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.google.firebase.FirebaseException
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.PhoneAuthCredential
import com.google.firebase.auth.PhoneAuthOptions
import com.google.firebase.auth.PhoneAuthProvider
import java.util.concurrent.TimeUnit

class MainActivity : AppCompatActivity() {

    // UI components
    private lateinit var etPhone: EditText       // Input field for phone number
    private lateinit var btnLogin: Button        // Login button to send OTP
    private lateinit var tvRegister: TextView    // TextView for "Register" option

    // Firebase Authentication instance
    private lateinit var auth: FirebaseAuth

    // Holds verification ID returned from Firebase after OTP is sent
    private var verificationId: String? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main) // Link this activity to activity_main.xml

        // Connect UI elements from XML to Kotlin variables
        etPhone = findViewById(R.id.etPhone)
        btnLogin = findViewById(R.id.btnLogin)
        tvRegister = findViewById(R.id.tvRegister)

        // Initialize Firebase Auth
        auth = FirebaseAuth.getInstance()

        // Handle Login button click (send OTP)
        btnLogin.setOnClickListener {
            val phone = etPhone.text.toString().trim()

            // Input validation
            if (phone.isEmpty()) {
                etPhone.error = getString(R.string.enter_phone_error)
                return@setOnClickListener
            }

            if (phone.length != 10) {
                etPhone.error = getString(R.string.invalid_phone_error)
                return@setOnClickListener
            }

            // Prepend +91 country code
            val fullPhoneNumber = "+91$phone"

            // Disable button to prevent multiple clicks
            btnLogin.isEnabled = false
            Toast.makeText(this, getString(R.string.sending_otp), Toast.LENGTH_SHORT).show()

            // Send OTP via Firebase
            sendOTP(fullPhoneNumber)
        }

        // Handle Register TextView click
        tvRegister.setOnClickListener {
            // Navigate to RegisterActivity
            val intent = Intent(this, RegisterActivity::class.java)
            startActivity(intent)
        }
    }

    // Function to send OTP using Firebase Phone Authentication
    private fun sendOTP(phone: String) {
        val options = PhoneAuthOptions.newBuilder(auth)
            .setPhoneNumber(phone)                   // Phone number with country code
            .setTimeout(60L, TimeUnit.SECONDS)       // Timeout duration
            .setActivity(this)                       // Current activity
            .setCallbacks(object : PhoneAuthProvider.OnVerificationStateChangedCallbacks() {

                // Called if verification is automatically completed (auto OTP read)
                override fun onVerificationCompleted(credential: PhoneAuthCredential) {
                    btnLogin.isEnabled = true
                    Toast.makeText(this@MainActivity, getString(R.string.verification_completed), Toast.LENGTH_SHORT).show()

                    // Auto-sign in
                    signInWithPhoneAuthCredential(credential)
                }

                // Called when verification fails
                override fun onVerificationFailed(e: FirebaseException) {
                    btnLogin.isEnabled = true
                    Toast.makeText(this@MainActivity, getString(R.string.verification_failed, e.message), Toast.LENGTH_LONG).show()
                }

                // Called when OTP is sent successfully
                override fun onCodeSent(
                    verificationId: String,
                    token: PhoneAuthProvider.ForceResendingToken
                ) {
                    super.onCodeSent(verificationId, token)
                    btnLogin.isEnabled = true
                    this@MainActivity.verificationId = verificationId

                    Toast.makeText(this@MainActivity, getString(R.string.otp_sent), Toast.LENGTH_SHORT).show()

                    // Navigate to VerifyOTPActivity and pass verification ID
                    val intent = Intent(this@MainActivity, VerifyOTPActivity::class.java)
                    intent.putExtra("verificationId", verificationId)
                    intent.putExtra("phoneNumber", phone) // Optional: for display
                    startActivity(intent)
                }
            }).build()

        // Start verification process
        PhoneAuthProvider.verifyPhoneNumber(options)
    }

    // Helper function to sign in with phone credentials
    private fun signInWithPhoneAuthCredential(credential: PhoneAuthCredential) {
        auth.signInWithCredential(credential)
            .addOnCompleteListener(this) { task ->
                if (task.isSuccessful) {
                    // Authentication successful
                    Toast.makeText(this, getString(R.string.auth_success), Toast.LENGTH_SHORT).show()

                    // Optional: Navigate to VerifyOTPActivity even on auto-verification
                    val intent = Intent(this, VerifyOTPActivity::class.java)
                    intent.putExtra("verificationId", verificationId)
                    startActivity(intent)
                } else {
                    // Authentication failed
                    Toast.makeText(this, getString(R.string.auth_failed, task.exception?.message), Toast.LENGTH_LONG).show()
                }
            }
    }
}
