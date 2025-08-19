package tech.clevercraft.assignment3.utils
import android.util.Log
import com.google.firebase.firestore.FirebaseFirestore
import com.google.gson.Gson
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import tech.clevercraft.assignment3.model.FirestoreMovie
import tech.clevercraft.assignment3.model.Movie
import tech.clevercraft.assignment3.model.MovieFull
import tech.clevercraft.assignment3.model.OmdbResponse
import java.io.BufferedReader
import java.io.InputStreamReader
import java.net.HttpURLConnection
import java.net.URL

public class ApiClient {
    private val API_KEY = "2d834bc"
    private val gson = Gson()
    suspend fun sendReq(movieName: String, id: Boolean = false): String? = withContext(Dispatchers.IO) {
        var response: String? = null
        try {
            var url: URL
            val type: String = if (id) "i" else "s"
            var movieName = movieName
            if (movieName == "") movieName = "turban"
            url = URL("https://www.omdbapi.com/?apikey=$API_KEY&$type=$movieName")

            val connection = url.openConnection() as HttpURLConnection
            connection.requestMethod = "GET"

            val reader = BufferedReader(InputStreamReader(connection.inputStream))
            val stringBuilder = StringBuilder()
            var line: String?

            while (reader.readLine().also { line = it } != null) {
                stringBuilder.append(line)
            }

            reader.close()
            response = stringBuilder.toString()
            connection.disconnect()
        } catch (e: Exception) {
            Log.e("ApiClient", "Error sending request", e)
        }
        return@withContext response
    }
    fun addToFavourites(movie: FirestoreMovie) {
        val db = FirebaseFirestore.getInstance()
        db.collection("movies")
            .add(movie)
            .addOnSuccessListener { documentReference ->
                Log.d("ApiClient", "DocumentSnapshot added with ID: ${documentReference.id}")
            }
            .addOnFailureListener { e ->
                Log.w("ApiClient", "Error adding document", e)
            }
    }
    suspend fun fetchMovieInBackground(id: String): MovieFull? {
        val fetchedData: String? = sendReq(id, true)

        if (fetchedData != null) {
            try {
                val omdbResponse: MovieFull =
                    gson.fromJson(fetchedData, MovieFull::class.java)
                println("Fetched data: $omdbResponse")
                return MovieFull(
                    omdbResponse.title,
                    omdbResponse.year,
                    omdbResponse.rated,
                    omdbResponse.released,
                    omdbResponse.runtime,
                    omdbResponse.genre,
                    omdbResponse.director,
                    omdbResponse.writer,
                    omdbResponse.actors,
                    omdbResponse.plot,
                    omdbResponse.language,
                    omdbResponse.country,
                    omdbResponse.awards,
                    omdbResponse.poster,
                    omdbResponse.ratings,
                    omdbResponse.metascore,
                    omdbResponse.imdbRating,
                    omdbResponse.imdbVotes,
                    omdbResponse.imdbID,
                    omdbResponse.type,
                    omdbResponse.boxOffice,
                    omdbResponse.production,
                    omdbResponse.website,
                    omdbResponse.response
                )

            } catch (e: Exception) {
                Log.e("MainActivityViewModel", "Error parsing JSON: ${e.message}")
            }
        } else {
            Log.e("MainActivityViewModel", "Failed to fetch data")
        }
        return null
    }
    suspend fun fetchMoviesInBackground(movieName: String): List<Movie> {
        val fetchedData: String? = sendReq(movieName)

        if (fetchedData != null) {
            try {
                val omdbResponse: OmdbResponse =
                    gson.fromJson(fetchedData, OmdbResponse::class.java)
                if (omdbResponse.response == "True") {
                    return omdbResponse.searchResults.map { searchResult ->
                        Movie(searchResult.title, searchResult.type, searchResult.poster, searchResult.year, searchResult.imdbID)
                    }
                } else {
                    Log.e(
                        "MainActivityViewModel",
                        "Error fetching movies: ${omdbResponse.error}"
                    )
                }
            } catch (e: Exception) {
                Log.e("MainActivityViewModel", "Error parsing JSON: ${e.message}")
            }
        } else {
            Log.e("MainActivityViewModel", "Failed to fetch data")
        }
        return emptyList()
    }
}