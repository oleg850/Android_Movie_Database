package tech.clevercraft.assignment3.views

import MainActivityViewModel
import android.os.Bundle
import android.view.View
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.navigation.NavController
import androidx.navigation.fragment.NavHostFragment
import androidx.navigation.ui.setupWithNavController
import com.google.android.material.bottomnavigation.BottomNavigationView
import com.google.firebase.FirebaseApp
import tech.clevercraft.assignment3.R
import tech.clevercraft.assignment3.databinding.ActivityMainBinding
import tech.clevercraft.assignment3.model.MovieFull
import tech.clevercraft.assignment3.utils.MovieClickListener
import tech.clevercraft.assignment3.viewmodels.MovieAdapter

class MainActivity : AppCompatActivity(), MovieClickListener {
    private lateinit var binding: ActivityMainBinding
    private val viewModel: MainActivityViewModel by viewModels()
    private lateinit var movieAdapter: MovieAdapter

    private lateinit var nav: BottomNavigationView
    private lateinit var navController: NavController

    var movies: List<MovieFull?> = emptyList()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)
        FirebaseApp.initializeApp(this)
        movieAdapter = MovieAdapter(applicationContext, movies)

        val navHostFragment = supportFragmentManager
            .findFragmentById(R.id.fragment_container) as NavHostFragment
        navController = navHostFragment.navController

        val bottomNav = findViewById<BottomNavigationView>(R.id.bottom)
        bottomNav.setupWithNavController(navController)

        viewModel.data.observe(this) { movieList ->
            movieAdapter.submitList(movieList as ArrayList<MovieFull>)
            movies = movieList
        }

        movieAdapter.setClickListener(this)

        viewModel.fetchMovies("")
    }

    override fun onClick(view: View?, adapterPosition: Int) {
        val intent = android.content.Intent(this, tech.clevercraft.assignment3.views.DetailsActivity::class.java)
        intent.putExtra("title", movies[adapterPosition]?.title)
        intent.putExtra("genre", movies[adapterPosition]?.genre)
        intent.putExtra("banner", movies[adapterPosition]?.poster)
        intent.putExtra("year", movies[adapterPosition]?.year)
        intent.putExtra("imdbID", movies[adapterPosition]?.imdbID)
        startActivity(intent)
    }
}