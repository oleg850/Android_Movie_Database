package tech.clevercraft.assignment3.viewmodels

import android.view.View
import android.widget.ImageView
import android.widget.TextView
import androidx.constraintlayout.widget.ConstraintLayout
import androidx.recyclerview.widget.RecyclerView
import tech.clevercraft.assignment3.R
import tech.clevercraft.assignment3.utils.MovieClickListener

class MovieViewHolder(itemView: View, clickListener: MovieClickListener?) : RecyclerView.ViewHolder(itemView) {
    lateinit var clickListener: MovieClickListener
    var imageView: ImageView = itemView.findViewById(R.id.banner)
    var title: TextView = itemView.findViewById(R.id.title)
    var year: TextView = itemView.findViewById(R.id.year)
    var studio: TextView = itemView.findViewById(R.id.studio)
    var rating: TextView = itemView.findViewById(R.id.rating)
    var container: ConstraintLayout = itemView.findViewById(R.id.blur)

    init {
        itemView.setOnClickListener {
            if (clickListener != null) {
                this.clickListener = clickListener
            }
            clickListener?.onClick(itemView, getAdapterPosition())
        }
    }
}