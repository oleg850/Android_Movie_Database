package tech.clevercraft.assignment3.utils

import android.view.View

interface MovieClickListener {
    fun onClick(view: View?, adapterPosition: Int)
}