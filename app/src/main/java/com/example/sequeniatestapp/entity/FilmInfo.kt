package com.example.sequeniatestapp.entity

import android.os.Parcelable
import com.google.gson.annotations.SerializedName
import kotlinx.parcelize.Parcelize


data class FilmInfo(
    val films: List<Films>?
)
@Parcelize
data class Films(
    val id: Int,
    val localized_name: String?, // Можно заменить на ? для поддержки nullable типов
    val name: String?,
    val year: Int?,
    val rating: Double?,
    val image_url: String?,
    val description: String?,
    @SerializedName("genres") val genres: List<String>? // Используем SerializedName для точного сопоставления с ключом JSON
) : Parcelable