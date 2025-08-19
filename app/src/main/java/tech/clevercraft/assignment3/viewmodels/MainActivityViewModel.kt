import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.launch
import tech.clevercraft.assignment3.model.MovieFull
import tech.clevercraft.assignment3.utils.ApiClient

class MainActivityViewModel : ViewModel() {
    private val _data = MutableLiveData<List<MovieFull?>?>()
    private val client = ApiClient()
    val data: LiveData<List<MovieFull?>?> get() = _data

    fun fetchMovies(movieName: String) {
        viewModelScope.launch {
            val moviesData = client.fetchMoviesInBackground(movieName)
            val movies = moviesData.map { movie ->
                client.fetchMovieInBackground(movie.imdbID)
            }
            _data.value = movies
        }
    }


}