package tech.clevercraft.assignment3.views

import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.launch
import tech.clevercraft.assignment3.databinding.FragmentFavouritesBinding
import tech.clevercraft.assignment3.model.MovieFull
import tech.clevercraft.assignment3.utils.ApiClient
import tech.clevercraft.assignment3.utils.MovieClickListener
import tech.clevercraft.assignment3.viewmodels.MovieAdapter

class Favourites : Fragment(), MovieClickListener {

    private lateinit var binding: FragmentFavouritesBinding
    private val db = FirebaseFirestore.getInstance()
    private val apiClient = ApiClient()
    private lateinit var movieAdapter: MovieAdapter
    private var favouriteMovies = mutableListOf<MovieFull>()
    private val TAG = "FavouritesFragment"

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        binding = FragmentFavouritesBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        movieAdapter = MovieAdapter(requireContext(), emptyList())
        movieAdapter.setClickListener(this)

        binding.favouritesList.apply {
            layoutManager = LinearLayoutManager(context)
            adapter = movieAdapter
        }

        fetchFavourites()
    }

    private fun fetchFavourites() {
        val currentUser = FirebaseAuth.getInstance().currentUser
        if (currentUser == null) {
            Log.d(TAG, "User not logged in")
            return
        }

        try {
            db.collection("movies")
                .get()
                .addOnSuccessListener { result ->
                    favouriteMovies.clear()

                    if (result.isEmpty) {
                        Log.d(TAG, "No favourite movies found")
                        return@addOnSuccessListener
                    }

                    for (document in result) {
                        val imdbID = document.getString("imdbID")
                        if (imdbID != null) {
                            fetchMovieDetails(imdbID)
                        } else {
                            Log.e(TAG, "Missing imdbID in document ${document.id}")
                        }
                    }
                }
                .addOnFailureListener { exception ->
                    Log.e(TAG, "Error getting favourites", exception)

//                    if (favouriteMovies.isEmpty()) {
//                        fetchMovieDetails("tt0111161")
//                        fetchMovieDetails("tt0068646")
//                    }
                }
        } catch (e: Exception) {
            Log.e(TAG, "Error in fetchFavourites", e)
        }
    }

    private fun fetchMovieDetails(imdbID: String) {
        viewLifecycleOwner.lifecycleScope.launch {
            try {
                val movieFull = apiClient.fetchMovieInBackground(imdbID)
                if (movieFull != null) {
                    favouriteMovies.add(movieFull)
                    Log.d(TAG, "Added movie to favourites: ${movieFull.title}")

                    movieAdapter.submitList(ArrayList(favouriteMovies))
                }
            } catch (e: Exception) {
                Log.e(TAG, "Error fetching movie details for $imdbID", e)
            }
        }
    }

    override fun onClick(view: View?, adapterPosition: Int) {
        if (adapterPosition >= 0 && adapterPosition < favouriteMovies.size) {
            val movie = favouriteMovies[adapterPosition]
            val intent = Intent(activity, FavouritesDetails::class.java).apply {
                putExtra("title", movie.title)
                putExtra("genre", movie.genre)
                putExtra("banner", movie.poster)
                putExtra("year", movie.year)
                putExtra("imdbID", movie.imdbID)
                putExtra("plot", movie.plot)
            }
            startActivity(intent)
        }
    }
}