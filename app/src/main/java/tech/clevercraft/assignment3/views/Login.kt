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
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.FirebaseAuthException
import tech.clevercraft.assignment3.R
import tech.clevercraft.assignment3.databinding.ActivityLoginBinding

class Login : AppCompatActivity() {
    private lateinit var binding: ActivityLoginBinding
    private lateinit var auth: FirebaseAuth
    private val TAG = "LoginActivity"

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        binding = ActivityLoginBinding.inflate(layoutInflater)
        setContentView(binding.root)

        auth = FirebaseAuth.getInstance()

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        binding.loginButton.setOnClickListener {
            loginUser()
        }

        binding.registerButton.setOnClickListener {
            startActivity(Intent(this, Register::class.java))
        }
    }

    private fun loginUser() {
        val email = binding.username.text.toString().trim()
        val password = binding.editText.text.toString().trim()

        if (!validateForm(email, password)) {
            return
        }

        auth.signInWithEmailAndPassword(email, password)
            .addOnCompleteListener(this) { task ->
                if (task.isSuccessful) {
                    Log.d(TAG, "signInWithEmail:success")
                    val user: FirebaseUser? = auth.currentUser
                    updateUI(user, email, password)
                } else {
                    Log.w(TAG, "signInWithEmail:failure", task.exception)
                    handleLoginFailure(task.exception)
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

        return true
    }

    private fun updateUI(user: FirebaseUser?, emailUsed: String, passwordUsed: String) {
        Toast.makeText(baseContext, "Login successful.",
            Toast.LENGTH_SHORT).show()
        val intent = Intent(this, MainActivity::class.java)
        intent.putExtra("username", emailUsed)
        intent.putExtra("password", passwordUsed)
        startActivity(intent)
        finish()
    }

    private fun handleLoginFailure(exception: Exception?) {
        val errorMessage = when (exception) {
            is FirebaseAuthException -> {
                when (exception.errorCode) {
                    "ERROR_USER_NOT_FOUND" -> "No user found with this email."
                    "ERROR_WRONG_PASSWORD" -> "Incorrect password."
                    "ERROR_INVALID_EMAIL" -> "The email address is invalid."
                    else -> "Login failed: ${exception.message}"
                }
            }
            else -> "Login failed: ${exception?.message}"
        }

        Toast.makeText(baseContext, errorMessage, Toast.LENGTH_SHORT).show()
    }
}