package tech.clevercraft.assignment3.viewmodels

import android.util.Log
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import com.google.firebase.firestore.FirebaseFirestore
import tech.clevercraft.assignment3.model.Movie

class FavouritesViewModel : ViewModel() {
    private val TAG = "FavouritesViewModel"
    private val db = FirebaseFirestore.getInstance()

    private val _favouriteMovies = MutableLiveData<List<Movie>>()
    val favouriteMovies: LiveData<List<Movie>> = _favouriteMovies

    init {
        fetchFavourites()
    }

    fun fetchFavourites() {
        db.collection("movies")
            .get()
            .addOnSuccessListener { result ->
                val moviesList = mutableListOf<Movie>()
                for (document in result) {
                    try {
                        val movie = document.toObject(Movie::class.java)
                        moviesList.add(movie)
                    } catch (e: Exception) {
                        Log.e(TAG, "Error converting document", e)
                    }
                }
                _favouriteMovies.value = moviesList
            }
            .addOnFailureListener { exception ->
                Log.w(TAG, "Error getting documents from Firestore", exception)
            }
    }
}