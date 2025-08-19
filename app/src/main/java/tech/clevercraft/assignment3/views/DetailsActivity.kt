package tech.clevercraft.assignment3.views

import DetailsActivityViewModel
import android.os.Bundle
import android.util.Log
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import coil.load
import tech.clevercraft.assignment3.R
import tech.clevercraft.assignment3.databinding.ActivityDetailsBinding
import kotlin.getValue

class DetailsActivity : AppCompatActivity() {
    lateinit var binding: ActivityDetailsBinding
    private val viewModel: DetailsActivityViewModel by viewModels()
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_details)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }
        binding = ActivityDetailsBinding.inflate(layoutInflater)
        binding.title.text = intent.getStringExtra("title")!!
        binding.year.text = intent.getStringExtra("year")!!
        binding.movieImage.load(intent.getStringExtra("banner"))

            viewModel.data.observe(this) { movie ->
                Log.d("DetailsActivity", "Received movie: $movie")

                // Update UI elements with the fetched movie details
                binding.title.text = movie?.title
                binding.year.text = "${movie?.year}"
                binding.rating.text = "Rated: ${movie?.rated}"
//                binding.released.text = "Released: ${movie.released}"
                binding.runtime.text = "${movie?.runtime}"
                binding.genre.text = "Genre: ${movie?.genre}"
//                binding.director.text = "Director: ${movie.director}"
//                binding.writer.text = "Writer: ${movie.writer}"
//                binding.actors.text = "Actors: ${movie.actors}"
                binding.plot.text = "Plot: ${movie?.plot}"
//                binding.language.text = "Language: ${movie.language}"
//                binding.country.text = "Country: ${movie.country}"
//                binding.awards.text = "Awards: ${movie.awards}"
//                binding.ratings.text = "Ratings: IMDb ${movie.imdbRating}, Rotten Tomatoes ${movie.ratings.find { it.source == "Rotten Tomatoes" }?.value}, Metacritic ${movie.ratings.find { it.source == "Metacritic" }?.value}"
//                binding.metascore.text = "Metascore: ${movie.metascore}"
//                binding.imdbVotes.text = "IMDb Votes: ${movie.imdbVotes}"
//                binding.boxOffice.text = "Box Office: ${movie.boxOffice}"
//                binding.production.text = "Production: ${movie.production ?: "N/A"}"
//                binding.website.text = "Website: ${movie.website ?: "N/A"}"

                binding.movieImage.load(movie?.poster) {
                    placeholder(R.drawable.no_image)
                    error(R.drawable.no_image)
                }
            }
        viewModel.fetchMovie(intent.getStringExtra("imdbID")!!)

        binding.backButton.setOnClickListener {
            Log.d("DetailsActivity", "Back button clicked")
            finish()
        }
        binding.addToFav.setOnClickListener {
            Log.d("DetailsActivity", "Add to favourites button clicked")
            viewModel.addToFavourites(
                intent.getStringExtra("plot")!!,
                intent.getStringExtra("imdbID")!!,
            )
        }
        setContentView(binding.root)
    }
}