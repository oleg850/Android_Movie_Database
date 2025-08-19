import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.launch
import tech.clevercraft.assignment3.model.FirestoreMovie
import tech.clevercraft.assignment3.model.MovieFull
import tech.clevercraft.assignment3.utils.ApiClient

class DetailsActivityViewModel : ViewModel() {
    private val _data = MutableLiveData<MovieFull?>()

    private val client = ApiClient()

    val data: MutableLiveData<MovieFull?> get() = _data

    fun fetchMovie(id: String) {
        viewModelScope.launch {
            val movie = client.fetchMovieInBackground(id)
            _data.value = movie
        }
    }

    fun addToFavourites(plot: String, imdbID: String) {
        val movie = FirestoreMovie(plot, imdbID)
        client.addToFavourites(movie)
    }

}