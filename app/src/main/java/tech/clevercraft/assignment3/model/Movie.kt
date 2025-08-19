package tech.clevercraft.assignment3.model

import com.google.gson.annotations.SerializedName

data class Movie(var title: String, var genre: String, var banner: String, var year: String, var imdbID: String)
data class OmdbResponse(
    @SerializedName("Search") val searchResults: List<SearchResult>,
    @SerializedName("totalResults") val totalResults: String,
    @SerializedName("Response") val response: String,
    @SerializedName("Error") val error: String? = null
)

data class SearchResult(
    @SerializedName("Title") val title: String,
    @SerializedName("Year") val year: String,
    @SerializedName("imdbID") val imdbID: String,
    @SerializedName("Type") val type: String,
    @SerializedName("Poster") val poster: String
)