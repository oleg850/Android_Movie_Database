package tech.clevercraft.assignment3.viewmodels

import android.annotation.SuppressLint
import android.content.Context
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import coil.load
import tech.clevercraft.assignment3.R
import tech.clevercraft.assignment3.model.MovieFull
import tech.clevercraft.assignment3.utils.MovieClickListener

class MovieAdapter(context: Context, var movies: List<MovieFull?>) :
    RecyclerView.Adapter<MovieViewHolder>() {

    private var internalClickListener: MovieClickListener? = null
    var context: Context? = context

    fun setClickListener(myListener: MovieClickListener?) {
        this.internalClickListener = myListener
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): MovieViewHolder {
        val itemView: View =
            LayoutInflater.from(parent.context).inflate(R.layout.item_movie, parent, false)
        return MovieViewHolder(itemView, this.internalClickListener)
    }

    override fun getItemCount(): Int {
        return movies.size
    }

    override fun onBindViewHolder(holder: MovieViewHolder, position: Int) {
        val movie = movies[position]

        holder.title.text = movie?.title
        holder.year.text = StringBuilder().append("Year: " + movie?.year)
        holder.rating.text = StringBuilder().append("Rating: " + movie?.imdbRating)
        holder.studio.text = StringBuilder().append("Studio: " + movie?.production) // there is no studio, next best option

        Log.d("MovieAdapter", "Loading image from URL: ${movie?.poster}")
        holder.imageView.load(movie?.poster) {
            crossfade(true)
            placeholder(R.drawable.no_image)
            error(R.drawable.no_image)
            allowHardware(false)
            holder.imageView.load(movie?.poster) {
                crossfade(true)
                placeholder(R.drawable.no_image)
                error(R.drawable.no_image)
                allowHardware(false)

            }
        }
    }

    @SuppressLint("NotifyDataSetChanged")
    fun submitList(itemList: List<MovieFull>) {
        movies = itemList
        notifyDataSetChanged()
    }
}