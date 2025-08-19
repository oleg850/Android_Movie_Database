package tech.clevercraft.assignment3.views

import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseAuthException
import tech.clevercraft.assignment3.R
import tech.clevercraft.assignment3.databinding.ActivityRegisterBinding

class Register : AppCompatActivity() {

    private lateinit var binding: ActivityRegisterBinding
    private lateinit var auth: FirebaseAuth
    private val TAG = "RegisterActivity"

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        binding = ActivityRegisterBinding.inflate(layoutInflater)
        setContentView(binding.root)

        auth = FirebaseAuth.getInstance()

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        binding.registerButton.setOnClickListener {
            registerUser()
        }
        binding.back.setOnClickListener {
            Log.d(TAG, "Back button clicked")
            finish()
        }
    }

    private fun registerUser() {
        val email = binding.username.text.toString().trim()
        val password = binding.editText.text.toString().trim()

        if (!validateForm(email, password)) {
            return
        }

        auth.createUserWithEmailAndPassword(email, password)
            .addOnCompleteListener(this) { task ->
                if (task.isSuccessful) {
                    Log.d(TAG, "createUserWithEmail:success")
                    val user = auth.currentUser
                    updateUI(email, password)
                } else {
                    Log.w(TAG, "createUserWithEmail:failure", task.exception)
                    handleRegistrationFailure(task.exception)
                }
            }
    }

    private fun validateForm(email: String, password: String): Boolean {
        if (email.isEmpty()) {
            binding.username.error = "Email is required"
            return false
        }

        if (password.isEmpty()) {
            binding.editText.error = "Password is required"
            return false
        }

        if (password.length < 6) {
            binding.editText.error = "Password must be at least 6 characters"
            return false
        }

        return true
    }

    private fun updateUI(email: String, passwordUsed: String) {
        Toast.makeText(baseContext, "Registration successful.",
            Toast.LENGTH_SHORT).show()
        val intent = Intent(this, Login::class.java)
        intent.putExtra("username", email)
        intent.putExtra("password", passwordUsed)
        startActivity(intent)
        finish()
    }

    private fun handleRegistrationFailure(exception: Exception?) {
        val errorMessage = when (exception) {
            is FirebaseAuthException -> {
                when (exception.errorCode) {
                    "ERROR_EMAIL_ALREADY_IN_USE" -> "The email address is already in use by another account."
                    "ERROR_INVALID_EMAIL" -> "The email address is invalid."
                    "ERROR_WEAK_PASSWORD" -> "The password is too weak."
                    else -> "Registration failed: ${exception.message}"
                }
            }
            else -> "Registration failed: ${exception?.message}"
        }

        Toast.makeText(baseContext, errorMessage, Toast.LENGTH_SHORT).show()
    }
}