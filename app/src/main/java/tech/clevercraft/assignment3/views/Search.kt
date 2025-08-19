package tech.clevercraft.assignment3.views

import MainActivityViewModel
import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.recyclerview.widget.LinearLayoutManager
import tech.clevercraft.assignment3.databinding.FragmentSearchBinding
import tech.clevercraft.assignment3.model.MovieFull
import tech.clevercraft.assignment3.utils.MovieClickListener
import tech.clevercraft.assignment3.viewmodels.MovieAdapter

class Search : Fragment(), MovieClickListener {

    private lateinit var binding: FragmentSearchBinding
    private val viewModel: MainActivityViewModel by activityViewModels()
    private lateinit var movieAdapter: MovieAdapter
    private var movies: List<MovieFull> = emptyList()

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        binding = FragmentSearchBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        movieAdapter = MovieAdapter(requireContext(), emptyList())

        binding.moviesList.apply {
            layoutManager = LinearLayoutManager(context)
            adapter = movieAdapter
        }

        movieAdapter.setClickListener(this)

        viewModel.data.observe(viewLifecycleOwner) { movieList ->
            movies = movieList as List<MovieFull>
            movieAdapter.submitList(movieList as ArrayList<MovieFull>)
        }

        binding.searchButton.setOnClickListener {
            val query = binding.searchField.text.toString()
            viewModel.fetchMovies(query)
        }
    }

    override fun onClick(view: View?, adapterPosition: Int) {
        if (adapterPosition >= 0 && adapterPosition < movies.size) {
            val movie = movies[adapterPosition]
            val intent = Intent(requireActivity(), DetailsActivity::class.java).apply {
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