package com.example.sequeniatestapp.ui


import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.example.sequeniatestapp.databinding.LayoutMovieInformationBinding
import com.example.sequeniatestapp.entity.Films

class AdapterFilms(
    private val onClick: (Films) -> Unit
) : RecyclerView.Adapter<FilmsAdapterViewHolder>() {

    private var currentData = mutableListOf<Films>()
    fun checkFilm(data: List<Films>, genre: String?) {
        val filteredList = data.filter { film ->
            genre == null || film.genres?.contains(genre) ?: false
        }
        currentData = filteredList.toMutableList()
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): FilmsAdapterViewHolder {
        val binding = LayoutMovieInformationBinding.inflate(LayoutInflater.from(parent.context))
        return FilmsAdapterViewHolder(binding)
    }

    override fun getItemCount(): Int = currentData.size

    override fun onBindViewHolder(holder: FilmsAdapterViewHolder, position: Int) {
        val item = currentData[position]
        holder.binding.apply {
            filmPhotoName.text = item.localized_name
            Glide.with(filmPhoto.context)
                .load(item.image_url)
                .into(filmPhoto)
        }
        holder.binding.root.setOnClickListener { onClick(item) }
    }
}

class FilmsAdapterViewHolder(val binding: LayoutMovieInformationBinding) :
    RecyclerView.ViewHolder(binding.root)