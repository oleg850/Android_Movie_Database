package tech.clevercraft.assignment3.views

import android.content.Intent
import android.os.Bundle
import android.text.Editable
import android.util.Log
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import coil.load
import com.google.firebase.firestore.FirebaseFirestore
import tech.clevercraft.assignment3.R
import tech.clevercraft.assignment3.databinding.FavouritesDetailsBinding

class FavouritesDetails : AppCompatActivity() {

    private lateinit var binding: FavouritesDetailsBinding
    private val db = FirebaseFirestore.getInstance()
    private val TAG = "FavouritesDetails"
    private var imdbID: String? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        binding = FavouritesDetailsBinding.inflate(layoutInflater)
        setContentView(binding.root)

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        setupBasicInfo()

        imdbID = intent.getStringExtra("imdbID")
        imdbID?.let { fetchPlotFromFirestore(it) }

        binding.backButton.setOnClickListener {
            Log.d(TAG, "Back button clicked")
            finish()
        }

        binding.update.setOnClickListener {

            val newPlot = binding.plot.text.toString()
            if (imdbID != null) {
                db.collection("movies")
                    .whereEqualTo("imdbID", imdbID)
                    .get()
                    .addOnSuccessListener { documents ->
                        if (documents.isEmpty) {
                            Log.d(TAG, "No movie found with ID: $imdbID")
                            return@addOnSuccessListener
                        }

                        for (document in documents) {
                            document.reference.update("description", newPlot)
                                .addOnSuccessListener {
                                    Log.d(TAG, "Movie successfully updated")
                                    Toast.makeText(this, "Movie updated successfully", Toast.LENGTH_SHORT).show()
                                }
                                .addOnFailureListener { e ->
                                    Log.e(TAG, "Error updating movie", e)
                                    Toast.makeText(this, "Error: ${e.message}", Toast.LENGTH_SHORT).show()
                                }
                            break
                        }
                    }
                    .addOnFailureListener { e ->
                        Log.e(TAG, "Error fetching movie", e)
                        Toast.makeText(this, "Error: ${e.message}", Toast.LENGTH_SHORT).show()
                    }
            } else {
                Toast.makeText(this, "Movie ID not available", Toast.LENGTH_SHORT).show()
            }
            finish()
        }

        binding.delete.setOnClickListener {
            imdbID?.let { id ->
                deleteMovieFromFirestore(id)
                startActivity(Intent(this, MainActivity::class.java))
            } ?: run {
                Toast.makeText(this, "Movie ID not available", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun setupBasicInfo() {
        binding.title.text = intent.getStringExtra("title") ?: "No Title"
        binding.year.text = intent.getStringExtra("year") ?: "No Year"
        binding.genre.text = "Genre: ${intent.getStringExtra("genre") ?: "N/A"}"

        val posterUrl = intent.getStringExtra("banner")
        binding.movieImage.load(posterUrl) {
            placeholder(R.drawable.no_image)
            error(R.drawable.no_image)
        }
    }

    private fun fetchPlotFromFirestore(imdbID: String) {
        db.collection("movies")
            .whereEqualTo("imdbID", imdbID)
            .get()
            .addOnSuccessListener { documents ->
                if (documents.isEmpty) {
                    Log.d(TAG, "No movie found with ID: $imdbID")
                    return@addOnSuccessListener
                }

                for (document in documents) {
                    val plot = document.getString("description")
                    if (plot != null) {
                        binding.plot.text = Editable.Factory.getInstance().newEditable("$plot")
                    }
                    Log.d(TAG, "Plot found: $plot")
                    break
                }
            }
            .addOnFailureListener { e ->
                Log.e(TAG, "Error fetching movie", e)
                Toast.makeText(this, "Error loading data from Firestore", Toast.LENGTH_SHORT).show()
            }
    }

    private fun deleteMovieFromFirestore(imdbID: String) {
        db.collection("movies")
            .whereEqualTo("imdbID", imdbID)
            .get()
            .addOnSuccessListener { documents ->
                if (documents.isEmpty) {
                    Toast.makeText(this, "Movie not found in favorites", Toast.LENGTH_SHORT).show()
                    return@addOnSuccessListener
                }

                val batch = db.batch()
                for (document in documents) {
                    batch.delete(document.reference)
                }

                batch.commit().addOnSuccessListener {
                    Log.d(TAG, "Movie successfully removed from favorites")
                    Toast.makeText(this, "Movie removed from favorites", Toast.LENGTH_SHORT).show()
                    finish()
                }.addOnFailureListener { e ->
                    Log.e(TAG, "Error removing movie", e)
                    Toast.makeText(this, "Error: ${e.message}", Toast.LENGTH_SHORT).show()
                }
            }
            .addOnFailureListener { e ->
                Log.e(TAG, "Error finding movie to delete", e)
                Toast.makeText(this, "Error: ${e.message}", Toast.LENGTH_SHORT).show()
            }
    }
}